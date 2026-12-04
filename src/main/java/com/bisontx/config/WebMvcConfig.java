package com.bisontx.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

	private final CambioPasswordObligatorioInterceptor cambioPasswordInterceptor;

	public WebMvcConfig(CambioPasswordObligatorioInterceptor cambioPasswordInterceptor) {
		this.cambioPasswordInterceptor = cambioPasswordInterceptor;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(cambioPasswordInterceptor)
			.addPathPatterns("/**")
			.excludePathPatterns(
				"/",
				"/login",
				"/cerrar-sesion",
				"/cambiar-password",
				"/cambiar-password/**",
				"/restablecer-password",
				"/restablecer-password/**",
				"/css/**",
				"/images/**",
				"/js/**",
				"/favicon.ico",
				"/error"
			);
	}

}
