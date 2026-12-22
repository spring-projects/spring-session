/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.session;

import com.maxmind.geoip2.DatabaseReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import sample.config.GeoConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Rob Winch
 *
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = GeoConfig.class)
class SessionDetailsFilterTests {

	@Autowired
	DatabaseReader reader;

	private SessionDetailsFilter filter;

	@BeforeEach
	void setup() {
		this.filter = new SessionDetailsFilter(this.reader);
	}

	@Test
	void getGeoLocationHandlesInvalidIp() {
		assertThat(this.filter.getGeoLocation("a")).isEqualTo(SessionDetailsFilter.UNKNOWN);
	}

	@Test
	void getGeoLocationNullCity() {
		assertThat(this.filter.getGeoLocation("22.231.113.64")).isEqualTo("United States");
	}

	@Test
	void getGeoLocationBoth() {
		assertThat(this.filter.getGeoLocation("184.154.83.119")).isEqualTo("Chicago, United States");
	}

}
