package at.reparierenstattwegwerfen.backoffice.springsupport;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SortOrder;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PageMapper {

	public static PageQuery toQuery(Pageable pageable) {
		List<SortOrder> sort = pageable.getSort()
			.stream()
			.map(order -> new SortOrder(order.getProperty(), order.isDescending()))
			.toList();
		return new PageQuery(pageable.getPageNumber(), pageable.getPageSize(), sort);
	}

	public static Pageable toPageable(PageQuery query) {
		List<Sort.Order> orders = query.getSort()
			.stream()
			.map(order -> new Sort.Order(order.isDescending() ? Sort.Direction.DESC : Sort.Direction.ASC, order.getProperty()))
			.toList();
		return PageRequest.of(query.getPage(), query.getSize(), Sort.by(orders));
	}

	public static <T> PageResult<T> toResult(Page<T> page, PageQuery query) {
		return new PageResult<>(page.getContent(), query, page.getTotalElements());
	}

	public static <T> Page<T> toPage(PageResult<T> result) {
		return new PageImpl<>(result.getContent(), toPageable(result.getQuery()), result.getTotalElements());
	}
}