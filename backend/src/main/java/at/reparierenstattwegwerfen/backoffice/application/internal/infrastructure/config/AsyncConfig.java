package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Configuration
public class AsyncConfig {

	@Bean
	public TaskExecutor taskExecutor() {
		SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor();
		executor.setVirtualThreads(true);

		return executor;
	}
}