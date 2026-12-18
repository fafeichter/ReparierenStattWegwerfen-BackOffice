package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.config;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.context.annotation.Configuration;

/**
 * @author Fabian Feichter
 * @since 02.12.2026
 */
@Configuration
@RegisterReflectionForBinding(AbstractDeviceActivityEvent.class)
public class GraalVMConfig {
}