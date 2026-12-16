package at.reparierenstattwegwerfen.backoffice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * @author Fabian Feichter
 * @since 20.05.2026
 */
@TestConfiguration(proxyBeanMethods = false)
@PropertySource("file:../.env")
public class TestcontainersConfiguration {

	@Bean
	@ServiceConnection
	MySQLContainer mysqlContainer(@Value("${MYSQL_VERSION}") String mysqlVersion) {
		return new MySQLContainer(DockerImageName.parse("mysql:" + mysqlVersion))
			.withCommand("--log-bin-trust-function-creators=1");
	}
}