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

	private static FetchType fetchTypeOf(AnnotatedElement e) {
		if (e.isAnnotationPresent(ManyToOne.class)) return e.getAnnotation(ManyToOne.class).fetch();
		if (e.isAnnotationPresent(OneToOne.class)) return e.getAnnotation(OneToOne.class).fetch();
		if (e.isAnnotationPresent(OneToMany.class)) return e.getAnnotation(OneToMany.class).fetch();
		if (e.isAnnotationPresent(ManyToMany.class)) return e.getAnnotation(ManyToMany.class).fetch();
		if (e.isAnnotationPresent(ElementCollection.class)) return e.getAnnotation(ElementCollection.class).fetch();
		return null;
	}

	private static String nameOf(AnnotatedElement e) {
		return e instanceof Field f ? f.getName() : ((Method) e).getName();
	}

	@Test
	void noAssociationUsesEagerFetching() throws ClassNotFoundException {
		var scanner = new ClassPathScanningCandidateComponentProvider(false) {
			@Override
			protected boolean isCandidateComponent(AnnotatedBeanDefinition bd) {
				// default skips abstract classes, but @MappedSuperclass is often abstract
				return bd.getMetadata().isIndependent();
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