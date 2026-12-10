package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.config;

import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.lang.annotation.*;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Async("businessPartnerActivityExecutor")
@Transactional(propagation = Propagation.REQUIRES_NEW)
@TransactionalEventListener
public @interface BusinessPartnerActivityListener {
}