package com.bisontx.turno.repository;

import com.bisontx.turno.model.entity.EstadoTurno;
import com.bisontx.turno.model.entity.Turno;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TurnoRepository extends JpaRepository<Turno, Long> {

	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.cliente cl
		JOIN FETCH t.deporte d
		JOIN FETCH t.cancha c
		WHERE t.cancha.id = :canchaId
		  AND t.fechaOperativa BETWEEN :desde AND :hasta
		  AND t.estado <> :estadoExcluido
		ORDER BY t.inicio ASC
		""")
	List<Turno> findActivosEnRangoParaAgenda(
		@Param("canchaId") Long canchaId,
		@Param("desde") LocalDate desde,
		@Param("hasta") LocalDate hasta,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.cliente cl
		JOIN FETCH t.deporte d
		JOIN FETCH t.cancha c
		WHERE t.id = :id
		""")
	Optional<Turno> findByIdConDetalle(@Param("id") Long id);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.cliente cl
		JOIN FETCH t.deporte d
		JOIN FETCH t.cancha c
		WHERE t.id = :id
		""")
	Optional<Turno> findByIdForUpdateConDetalle(@Param("id") Long id);

	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.deporte d
		WHERE t.cancha.id = :canchaId
		  AND t.estado <> :estadoExcluido
		  AND t.fin > :ahora
		ORDER BY t.inicio ASC
		""")
	List<Turno> findVigentesOFuturosPorCancha(
		@Param("canchaId") Long canchaId,
		@Param("ahora") LocalDateTime ahora,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.cliente cl
		JOIN FETCH t.deporte d
		WHERE t.cancha.id = :canchaId
		  AND t.estado <> :estadoExcluido
		  AND t.inicio < :fin
		  AND t.fin > :inicio
		ORDER BY t.inicio ASC
		""")
	List<Turno> findSolapamientos(
		@Param("canchaId") Long canchaId,
		@Param("inicio") LocalDateTime inicio,
		@Param("fin") LocalDateTime fin,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	@Query("""
		SELECT t
		FROM Turno t
		JOIN FETCH t.cliente cl
		JOIN FETCH t.deporte d
		WHERE t.cancha.id = :canchaId
		  AND t.estado <> :estadoExcluido
		  AND t.id NOT IN :excluirIds
		  AND t.inicio < :fin
		  AND t.fin > :inicio
		ORDER BY t.inicio ASC
		""")
	List<Turno> findSolapamientosExcluyendo(
		@Param("canchaId") Long canchaId,
		@Param("inicio") LocalDateTime inicio,
		@Param("fin") LocalDateTime fin,
		@Param("excluirIds") Collection<Long> excluirIds,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	@Query("""
		SELECT t.serieId, MAX(t.ordenSerie), COUNT(t)
		FROM Turno t
		WHERE t.serieId IN :serieIds
		  AND t.estado <> :estadoExcluido
		GROUP BY t.serieId
		""")
	List<Object[]> findResumenActivoPorSeries(
		@Param("serieIds") Collection<String> serieIds,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	List<Turno> findBySerieIdOrderByOrdenSerieAsc(String serieId);

	@Query("""
		SELECT t
		FROM Turno t
		WHERE t.serieId = :serieId
		  AND t.estado <> :estadoExcluido
		  AND t.ordenSerie >= :desdeOrden
		ORDER BY t.ordenSerie ASC
		""")
	List<Turno> findFuturosActivosDeSerie(
		@Param("serieId") String serieId,
		@Param("desdeOrden") int desdeOrden,
		@Param("estadoExcluido") EstadoTurno estadoExcluido
	);

	long countByFechaOperativaAndEstadoNot(LocalDate fechaOperativa, EstadoTurno estadoExcluido);

	Page<Turno> findByCanchaIdAndEstadoNotOrderByInicioDesc(
		Long canchaId,
		EstadoTurno estadoExcluido,
		Pageable pageable
	);

}
