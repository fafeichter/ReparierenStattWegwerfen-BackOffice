package at.reparierenstattwegwerfen.backoffice;

import at.reparierenstattwegwerfen.backoffice.promptengine.AbstractPrompt;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmPrompt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.core.type.filter.AssignableTypeFilter;
import org.springframework.util.ClassUtils;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
class LlmPromptAnnotationTests {

	private static final String BASE_PACKAGE = "at.reparierenstattwegwerfen.backoffice";

	private static List<Class<?>> scan(org.springframework.core.type.filter.TypeFilter filter) {
		ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
		scanner.addIncludeFilter(filter);

		return scanner.findCandidateComponents(BASE_PACKAGE).stream()
			.map(BeanDefinition::getBeanClassName)
			.<Class<?>>map(name -> ClassUtils.resolveClassName(Objects.requireNonNull(name), LlmPromptAnnotationTests.class.getClassLoader()))
			.toList();
	}

	@Test
	void everyPromptClassIsAnnotatedWithLlmPrompt() {
		List<Class<?>> promptClasses = scan(new AssignableTypeFilter(AbstractPrompt.class));

		List<String> missing = promptClasses.stream()
			.filter(type -> AnnotatedElementUtils.findMergedAnnotation(type, LlmPrompt.class) == null)
			.map(Class::getName)
			.toList();

		assertThat(missing)
			.as("AbstractPrompt subclasses missing @LlmPrompt")
			.isEmpty();
	}

	@Test
	void everyAnnotatedClassExtendsAbstractPrompt() {
		List<String> notPrompts = scan(new AnnotationTypeFilter(LlmPrompt.class)).stream()
			.filter(type -> !AbstractPrompt.class.isAssignableFrom(type))
			.map(Class::getName)
			.toList();

		assertThat(notPrompts)
			.as("@LlmPrompt classes that do not extend AbstractPrompt (the annotation would have no effect)")
			.isEmpty();
	}

	@Test
	void everyPromptLocationExists() {
		DefaultResourceLoader resourceLoader = new DefaultResourceLoader();

		List<String> broken = scan(new AnnotationTypeFilter(LlmPrompt.class)).stream()
			.map(type -> new Declaration(type, Objects.requireNonNull(AnnotatedElementUtils.findMergedAnnotation(type, LlmPrompt.class))))
			.filter(declaration -> !resourceLoader.getResource(declaration.annotation().promptLocation()).exists())
			.map(declaration -> declaration.type().getName() + " -> " + declaration.annotation().promptLocation())
			.toList();

		assertThat(broken)
			.as("@LlmPrompt classes whose prompt resource does not exist")
			.isEmpty();
	}

	private record Declaration(Class<?> type, LlmPrompt annotation) {
	}
}