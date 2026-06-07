package com.example.project.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Assigns a correlation/trace id to every request (honouring an inbound
 * {@code X-Request-Id} if present), exposes it via MDC for structured logging,
 * echoes it back on the response, and logs a one-line request summary with timing.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

	public static final String TRACE_ID = "traceId";
	private static final String HEADER = "X-Request-Id";
	private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String traceId = request.getHeader(HEADER);
		if (!StringUtils.hasText(traceId)) {
			traceId = UUID.randomUUID().toString();
		}
		MDC.put(TRACE_ID, traceId);
		response.setHeader(HEADER, traceId);
		long start = System.currentTimeMillis();
		try {
			chain.doFilter(request, response);
		} finally {
			long durationMs = System.currentTimeMillis() - start;
			log.info("{} {} -> {} ({} ms)",
					request.getMethod(), request.getRequestURI(), response.getStatus(), durationMs);
			MDC.remove(TRACE_ID);
		}
	}
}
