package com.bisontx.config;

import com.bisontx.security.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class CambioPasswordObligatorioInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails
			&& userDetails.isDebeCambiarPassword()) {
			if ("true".equalsIgnoreCase(request.getHeader("HX-Request"))) {
				response.setStatus(HttpServletResponse.SC_FORBIDDEN);
				response.setHeader("HX-Redirect", "/cambiar-password");
				return false;
			}
			response.sendRedirect("/cambiar-password");
			return false;
		}
		return true;
	}

}
