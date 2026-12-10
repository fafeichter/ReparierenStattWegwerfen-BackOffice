package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Configuration
public class BusinessPartnerActivityConfig {

	@Bean
	TaskExecutor businessPartnerActivityExecutor() {
		ThreadPoolTaskExecutor threadPoolExecutor = new ThreadPoolTaskExecutor();
		threadPoolExecutor.setCorePoolSize(1);
		threadPoolExecutor.setMaxPoolSize(1);
		threadPoolExecutor.setQueueCapacity(1000);
		threadPoolExecutor.setWaitForTasksToCompleteOnShutdown(true);
		threadPoolExecutor.setAwaitTerminationSeconds(60);
		threadPoolExecutor.setVirtualThreads(true);

		return threadPoolExecutor;
	}
}