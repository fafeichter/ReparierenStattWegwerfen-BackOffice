package at.reparierenstattwegwerfen.backoffice;

import jakarta.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 06.12.2026
 */
public class JpaFetchTypeConventionTests {
	private static final String BASE_PACKAGE = "at.reparierenstattwegwerfen.backoffice";

	private static FetchType fetchTypeOf(AnnotatedElement element) {
		if (element.isAnnotationPresent(ManyToOne.class)) return element.getAnnotation(ManyToOne.class).fetch();
		if (element.isAnnotationPresent(OneToOne.class)) return element.getAnnotation(OneToOne.class).fetch();
		if (element.isAnnotationPresent(OneToMany.class)) return element.getAnnotation(OneToMany.class).fetch();
		if (element.isAnnotationPresent(ManyToMany.class)) return element.getAnnotation(ManyToMany.class).fetch();
		if (element.isAnnotationPresent(ElementCollection.class))
			return element.getAnnotation(ElementCollection.class).fetch();
		return null;
	}

	private static String nameOf(AnnotatedElement element) {
		return element instanceof Field field ? field.getName() : ((Method) element).getName();
	}

	@Test
	void noAssociationUsesEagerFetching() throws ClassNotFoundException {
		var scanner = new ClassPathScanningCandidateComponentProvider(false) {
			@Override
			protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
				// default skips abstract classes, but @MappedSuperclass is often abstract
				return beanDefinition.getMetadata().isIndependent();
			}
		};
		scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
		scanner.addIncludeFilter(new AnnotationTypeFilter(MappedSuperclass.class));
		scanner.addIncludeFilter(new AnnotationTypeFilter(Embeddable.class));

		List<String> violations = new ArrayList<>();
		ClassLoader classLoader = getClass().getClassLoader();

		for (BeanDefinition beanDefinition : scanner.findCandidateComponents(BASE_PACKAGE)) {
			String beanClassName = Objects.requireNonNull(beanDefinition.getBeanClassName());
			Class<?> type = ClassUtils.forName(beanClassName, classLoader);

			Stream.concat(Stream.of(type.getDeclaredFields()), Stream.of(type.getDeclaredMethods()))
				.filter(element -> fetchTypeOf(element) == FetchType.EAGER)
				.forEach(element -> violations.add(type.getName() + "#" + nameOf(element)));
		}

		assertThat(violations)
			.as("Associations using EAGER fetching (set fetch = FetchType.LAZY explicitly)")
			.isEmpty();
	}
}