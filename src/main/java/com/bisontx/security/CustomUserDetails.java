package com.bisontx.security;

import com.bisontx.usuario.model.entity.RolUsuario;
import com.bisontx.usuario.model.entity.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

	private final Long id;
	private final String nombre;
	private final String nombreCompleto;
	private final String email;
	private final String passwordHash;
	private final RolUsuario rol;
	private final boolean activo;
	private final boolean debeCambiarPassword;
	private final long tokenVersion;
	private final List<GrantedAuthority> authorities;

	public CustomUserDetails(Usuario usuario) {
		this.id = usuario.getId();
		this.nombre = usuario.getNombre();
		this.nombreCompleto = usuario.getNombreCompleto();
		this.email = usuario.getEmail();
		this.passwordHash = usuario.getPasswordHash();
		this.rol = usuario.getRol();
		this.activo = usuario.isActivo();
		this.debeCambiarPassword = usuario.isDebeCambiarPassword();
		this.tokenVersion = usuario.getTokenVersion();
		this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getNombreCompleto() {
		return nombreCompleto;
	}

	public String getEmail() {
		return email;
	}

	public RolUsuario getRol() {
		return rol;
	}

	public boolean isDebeCambiarPassword() {
		return debeCambiarPassword;
	}

	public long getTokenVersion() {
		return tokenVersion;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return activo;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return activo;
	}

}
