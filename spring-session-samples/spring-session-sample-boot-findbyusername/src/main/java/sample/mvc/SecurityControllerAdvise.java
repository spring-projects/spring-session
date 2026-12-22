/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.mvc;

import java.security.Principal;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * {@link ControllerAdvice} to expose security related attributes.
 *
 * @author Rob Winch
 */
@ControllerAdvice
public class SecurityControllerAdvise {

	@ModelAttribute("currentUserName")
	String currentUser(Principal principal) {
		return (principal != null) ? principal.getName() : null;
	}

	@ModelAttribute("httpSessionId")
	String sessionId(HttpSession httpSession) {
		return httpSession.getId();
	}

}
