/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.data;

import org.springframework.data.repository.CrudRepository;

/**
 * Allows managing {@link User} instances.
 *
 * @author Rob Winch
 *
 */
public interface UserRepository extends CrudRepository<User, Long> {

	User findByEmail(String email);

}
