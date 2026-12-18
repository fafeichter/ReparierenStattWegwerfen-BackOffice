package at.reparierenstattwegwerfen.backoffice.springsupport.internal;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.InMemoryDataCache;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Configuration
@EnableCaching
public class InMemoryCacheConfig {

	@Bean(InMemoryDataCache.KEY_GENERATOR)
	public KeyGenerator inMemoryCacheKeyGenerator() {
		return (_, method, params) -> method.getName() + Arrays.deepToString(params);
	}
}