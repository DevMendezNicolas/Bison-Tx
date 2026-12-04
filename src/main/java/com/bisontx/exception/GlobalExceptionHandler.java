package com.bisontx.exception;

import com.bisontx.security.CustomUserDetails;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ModelAttribute("usuarioActual")
	@Nullable
	public CustomUserDetails usuarioActual(@AuthenticationPrincipal @Nullable CustomUserDetails usuarioActual) {
		return usuarioActual;
	}

}
