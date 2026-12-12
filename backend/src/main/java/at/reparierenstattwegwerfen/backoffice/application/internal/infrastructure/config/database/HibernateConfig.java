package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.database;

import org.hibernate.persister.entity.JoinedSubclassEntityPersister;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.annotation.Configuration;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Configuration
@RegisterReflectionForBinding(JoinedSubclassEntityPersister.class)
public class HibernateConfig {
}