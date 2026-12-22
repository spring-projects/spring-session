/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample;

import org.springframework.test.context.TestPropertySource;

/**
 * Test that special characters in usernames work.
 *
 * @author Rob Winch
 */
@TestPropertySource(properties = "spring.security.user.name=rÃ¼diger")
class JdbcJsonSpecialCharsAttributeTests extends JdbcJsonAttributeTests {

}
