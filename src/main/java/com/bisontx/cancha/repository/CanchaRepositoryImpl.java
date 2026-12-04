package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.model.entity.Cancha;
import com.bisontx.cancha.model.entity.CanchaDeporte;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CanchaRepositoryImpl implements CanchaRepositoryCustom {

	private static final int MAX_PAGE_SIZE = 50;

	private final EntityManager entityManager;

	public CanchaRepositoryImpl(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	public Page<Cancha> buscarPaginado(CanchaFiltro filtro, Pageable pageable) {
		int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		int pageNumber = Math.max(pageable.getPageNumber(), 0);
		Pageable pageableSeguro = PageRequest.of(pageNumber, size, pageable.getSort());

		CriteriaBuilder cb = entityManager.getCriteriaBuilder();

		CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
		Root<Cancha> countRoot = countQuery.from(Cancha.class);
		List<Predicate> countPredicates = construirPredicados(cb, countQuery, countRoot, filtro);
		countQuery.select(cb.count(countRoot));
		if (!countPredicates.isEmpty()) {
			countQuery.where(countPredicates.toArray(Predicate[]::new));
		}
		long total = entityManager.createQuery(countQuery).getSingleResult();
		if (total == 0L) {
			return new PageImpl<>(List.of(), pageableSeguro, 0L);
		}

		CriteriaQuery<Cancha> dataQuery = cb.createQuery(Cancha.class);
		Root<Cancha> dataRoot = dataQuery.from(Cancha.class);
		List<Predicate> dataPredicates = construirPredicados(cb, dataQuery, dataRoot, filtro);
		dataQuery.select(dataRoot);
		if (!dataPredicates.isEmpty()) {
			dataQuery.where(dataPredicates.toArray(Predicate[]::new));
		}
		dataQuery.orderBy(
			cb.desc(dataRoot.get("activo")),
			cb.asc(dataRoot.get("nombre"))
		);

		TypedQuery<Cancha> typedQuery = entityManager.createQuery(dataQuery);
		typedQuery.setFirstResult((int) pageableSeguro.getOffset());
		typedQuery.setMaxResults(pageableSeguro.getPageSize());

		List<Cancha> resultados = typedQuery.getResultList();
		return new PageImpl<>(resultados, pageableSeguro, total);
	}

	private List<Predicate> construirPredicados(
		CriteriaBuilder cb,
		AbstractQuery<?> query,
		Root<Cancha> root,
		CanchaFiltro filtro
	) {
		List<Predicate> predicates = new ArrayList<>();

		if (filtro.texto() != null && !filtro.texto().isBlank()) {
			String patron = "%" + filtro.texto().trim().toLowerCase(Locale.ROOT) + "%";
			Predicate porNombre = cb.like(cb.lower(root.<String>get("nombre")), patron);
			Predicate porObservaciones = cb.like(cb.lower(cb.coalesce(root.<String>get("observaciones"), "")), patron);
			predicates.add(cb.or(porNombre, porObservaciones));
		}

		if (filtro.deporteId() != null) {
			Subquery<Long> sub = query.subquery(Long.class);
			Root<CanchaDeporte> cdRoot = sub.from(CanchaDeporte.class);
			sub.select(cb.literal(1L))
				.where(
					cb.equal(cdRoot.get("cancha"), root),
					cb.equal(cdRoot.get("deporte").get("id"), filtro.deporteId()),
					cb.isTrue(cdRoot.<Boolean>get("activo")),
					cb.isTrue(cdRoot.get("deporte").<Boolean>get("activo"))
				);
			predicates.add(cb.exists(sub));
		}

		if (filtro.soloActivas() != null) {
			if (filtro.soloActivas()) {
				predicates.add(cb.isTrue(root.<Boolean>get("activo")));
			} else {
				predicates.add(cb.isFalse(root.<Boolean>get("activo")));
			}
		}

		return predicates;
	}

}
