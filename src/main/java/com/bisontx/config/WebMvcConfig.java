package com.bisontx.config;

import com.bisontx.common.service.AlmacenamientoImagenService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

	private final CambioPasswordObligatorioInterceptor cambioPasswordInterceptor;
	private final AlmacenamientoImagenService almacenamientoImagenService;

	public WebMvcConfig(
		CambioPasswordObligatorioInterceptor cambioPasswordInterceptor,
		AlmacenamientoImagenService almacenamientoImagenService
	) {
		this.cambioPasswordInterceptor = cambioPasswordInterceptor;
		this.almacenamientoImagenService = almacenamientoImagenService;
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/uploads/**")
			.addResourceLocations(almacenamientoImagenService.resolverRutaPublicaRoot());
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
				"/uploads/**",
				"/js/**",
				"/favicon.ico",
				"/error"
			);
	}

}
