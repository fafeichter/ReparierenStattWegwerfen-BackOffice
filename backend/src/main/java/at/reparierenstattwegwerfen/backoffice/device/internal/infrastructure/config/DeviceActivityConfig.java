package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Configuration
public class DeviceActivityConfig {

	private static final int MAX_POOL_SIZE = 10;
	private static final int QUEUE_CAPACITY = 1000;
	private static final int AWAIT_TERMINATION_SECONDS = 60;

	@Bean
	TaskExecutor deviceActivityExecutor() {
		ThreadPoolTaskExecutor threadPoolExecutor = new ThreadPoolTaskExecutor();
		threadPoolExecutor.setCorePoolSize(1);
		threadPoolExecutor.setMaxPoolSize(MAX_POOL_SIZE);
		threadPoolExecutor.setQueueCapacity(QUEUE_CAPACITY);
		threadPoolExecutor.setWaitForTasksToCompleteOnShutdown(true);
		threadPoolExecutor.setAwaitTerminationSeconds(AWAIT_TERMINATION_SECONDS);
		threadPoolExecutor.setVirtualThreads(true);

		return threadPoolExecutor;
	}
}