package at.reparierenstattwegwerfen.backoffice.promptengine;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.util.ClassUtils;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@RequiredArgsConstructor
public abstract class AbstractPrompt<I, O> {

	@SuppressWarnings("unchecked")
	private final Class<O> outputType = (Class<O>) ResolvableType
		.forClass(ClassUtils.getUserClass(getClass()))
		.as(AbstractPrompt.class)
		.getGeneric(1)
		.resolve();
	private PromptExecutor executor;

	protected O execute(I input) {
		return executor.execute(ClassUtils.getUserClass(getClass()), input, outputType);
	}

	@Autowired
	protected void setExecutor(PromptExecutor executor) {
		this.executor = executor;
	}
}