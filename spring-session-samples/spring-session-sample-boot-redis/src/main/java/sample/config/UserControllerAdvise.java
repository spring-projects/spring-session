/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.config;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * {@link ControllerAdvice} to expose user related attributes.
 *
 * @author Rob Winch
 */
@ControllerAdvice
public class UserControllerAdvise {

	@ModelAttribute("currentUserName")
	String currentUser(Principal principal) {
		return (principal != null) ? principal.getName() : null;
	}

}
