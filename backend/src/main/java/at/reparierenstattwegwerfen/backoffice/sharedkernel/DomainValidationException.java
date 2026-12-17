package at.reparierenstattwegwerfen.backoffice.sharedkernel;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public class DomainValidationException extends IllegalArgumentException {

	public DomainValidationException(String message) {
		super(message);
	}
}