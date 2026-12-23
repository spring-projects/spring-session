/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * An index controller.
 *
 * @author Rob Winch
 */
@Controller
public class IndexController {

	@GetMapping("/")
	String index() {
		return "index";
	}

	@GetMapping("/string")
	@ResponseBody
	String string(HttpSession session) {
		session.setAttribute("sample", "value");
		return "ok";
	}

}
