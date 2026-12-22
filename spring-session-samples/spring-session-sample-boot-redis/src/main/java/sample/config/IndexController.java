/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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

}
