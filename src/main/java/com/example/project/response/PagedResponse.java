package com.example.project.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> {

	private List<T> content;
	private int page;
	private int size;
	private long totalElements;
	private int totalPages;

	/** Maps a Spring Data {@link Page} of entities into a paged response of DTOs. */
	public static <E, T> PagedResponse<T> from(Page<E> page, Function<E, T> mapper) {
		return PagedResponse.<T>builder()
				.content(page.getContent().stream().map(mapper).toList())
				.page(page.getNumber())
				.size(page.getSize())
				.totalElements(page.getTotalElements())
				.totalPages(page.getTotalPages())
				.build();
	}
}
