package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class SortOrder {
	String property;
	boolean descending;
}