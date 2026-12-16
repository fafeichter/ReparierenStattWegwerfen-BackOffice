package at.reparierenstattwegwerfen.backoffice.springsupport;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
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
public class ReferenceDataCacheConfig {

	@Bean(ReferenceDataCache.KEY_GENERATOR)
	public KeyGenerator referenceDataKeyGenerator() {
		return (target, method, params) -> method.getName() + Arrays.deepToString(params);
	}
}