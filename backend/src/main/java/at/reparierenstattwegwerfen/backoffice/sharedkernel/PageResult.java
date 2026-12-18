package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.Value;

import java.util.List;
import java.util.function.Function;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class PageResult<T> {
	List<T> content;
	PageQuery query;
	long totalElements;

	public <R> PageResult<R> map(Function<? super T, ? extends R> mapper) {
		return new PageResult<>(content.stream().<R>map(mapper).toList(), query, totalElements);
	}
}