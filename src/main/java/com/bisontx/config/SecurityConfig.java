package com.bisontx.config;

import com.bisontx.security.CsrfCookieFilter;
import com.bisontx.security.JwtAuthenticationFilter;
import com.bisontx.security.JwtProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.multipart.support.MultipartFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, SeedProperties.class})
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final JwtProperties jwtProperties;

	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, JwtProperties jwtProperties) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.jwtProperties = jwtProperties;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
		csrfRepository.setCookieCustomizer(cookie -> cookie
			.sameSite("Strict")
			.secure(jwtProperties.cookieSecure())
			.path("/")
		);

		http
			.csrf(csrf -> csrf
				.csrfTokenRepository(csrfRepository)
				.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
				.sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy())
			)
			.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/restablecer-password/**", "/css/**", "/images/**", "/uploads/**", "/js/**", "/favicon.ico", "/error").permitAll()
				.anyRequest().authenticated()
			)
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint((request, response, authException) -> {
					if (esPeticionHtmx(request)) {
						response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
						response.setHeader("HX-Redirect", "/login?expirada");
						return;
					}
					response.sendRedirect("/login?expirada");
				})
				.accessDeniedHandler((request, response, accessDeniedException) -> {
					if (esPeticionHtmx(request)) {
						response.setStatus(HttpServletResponse.SC_FORBIDDEN);
						response.setHeader("HX-Redirect", "/inicio?denegado");
						return;
					}
					response.sendRedirect("/inicio?denegado");
				})
			)
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterAfter(new CsrfCookieFilter(), CsrfFilter.class);

		return http.build();
	}

	@Bean
	public FilterRegistrationBean<MultipartFilter> multipartFilterRegistration() {
		MultipartFilter multipartFilter = new MultipartFilter();
		multipartFilter.setMultipartResolverBeanName("multipartResolver");

		FilterRegistrationBean<MultipartFilter> registration = new FilterRegistrationBean<>(multipartFilter);
		registration.addUrlPatterns("/*");
		registration.setOrder(SecurityFilterProperties.DEFAULT_FILTER_ORDER - 1);
		return registration;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	private boolean esPeticionHtmx(HttpServletRequest request) {
		return "true".equalsIgnoreCase(request.getHeader("HX-Request"));
	}

}
