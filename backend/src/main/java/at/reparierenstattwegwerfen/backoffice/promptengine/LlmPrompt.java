package at.reparierenstattwegwerfen.backoffice.promptengine;

import java.lang.annotation.*;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LlmPrompt {

	String promptLocation();

	Class<? extends PromptDataProvider<?>> dataProvider() default NoOpPromptDataProvider.class;

	LlmModel model() default LlmModel.OPENAI;
}