package at.reparierenstattwegwerfen.backoffice.sharedapi;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Value;

import java.io.Serializable;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Value
public class NamedIdRef implements Serializable {
	Integer id;
	String name;

	public static NamedIdRef from(NamedId namedId) {
		if (namedId == null) {
			return null;
		}

		return new NamedIdRef(namedId.getId(), namedId.getName());
	}
}