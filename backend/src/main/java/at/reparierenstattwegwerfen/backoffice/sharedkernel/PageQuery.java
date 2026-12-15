package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.Value;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class PageQuery {
	int page;
	int size;
	List<SortOrder> sort;

	public long getOffset() {
		return (long) page * size;
	}
}