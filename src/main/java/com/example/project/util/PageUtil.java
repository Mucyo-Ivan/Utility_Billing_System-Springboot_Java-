package com.example.project.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

// Helper that builds a Spring Data Pageable from request parameters.
public final class PageUtil {

	private PageUtil() {
	}

	public static Pageable of(int page, int size, String sortBy, String direction) {
		Sort sort = "asc".equalsIgnoreCase(direction)
				? Sort.by(sortBy).ascending()
				: Sort.by(sortBy).descending();
		return PageRequest.of(Math.max(page, 0), size < 1 ? 10 : size, sort);
	}
}
