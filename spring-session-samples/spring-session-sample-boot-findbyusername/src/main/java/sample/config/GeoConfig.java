/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package sample.config;

import java.io.InputStream;

import com.maxmind.geoip2.DatabaseReader;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Rob Winch
 *
 */
@Configuration
public class GeoConfig {

	@Bean
	public DatabaseReader geoDatabaseReader(@Value("classpath:GeoLite2-City.mmdb") InputStream geoInputStream)
			throws Exception {
		return new DatabaseReader.Builder(geoInputStream).build();
	}

}
