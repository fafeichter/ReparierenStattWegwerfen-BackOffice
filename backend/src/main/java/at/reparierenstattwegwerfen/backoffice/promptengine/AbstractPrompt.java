package at.reparierenstattwegwerfen.backoffice.promptengine;

import at.reparierenstattwegwerfen.backoffice.promptengine.internal.PromptEngine;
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
	private PromptEngine engine;

	protected O execute(I input) {
		return engine.execute(ClassUtils.getUserClass(getClass()), input, outputType);
	}

	@Autowired
	protected void setEngine(PromptEngine engine) {
		this.engine = engine;
	}
}
