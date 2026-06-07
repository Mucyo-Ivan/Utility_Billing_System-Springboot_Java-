package com.example.project.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight in-memory fixed-window rate limiter for sensitive, unauthenticated
 * endpoints (auth + otp). Keeps the template dependency-free; for multi-instance
 * deployments swap the backing map for Redis/Bucket4j.
 */
@Component
@Order(1)
public class RateLimitFilter extends OncePerRequestFilter {

	private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

	@Value("${app.rate-limit.enabled:true}")
	private boolean enabled;

	@Value("${app.rate-limit.max-requests:20}")
	private int maxRequests;

	@Value("${app.rate-limit.window-seconds:60}")
	private long windowSeconds;

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getRequestURI();
		// Only throttle the sensitive, public endpoints.
		return !enabled || !(path.startsWith("/api/auth/") || path.startsWith("/api/otp/"));
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String key = clientKey(request) + ":" + request.getRequestURI();
		long now = System.currentTimeMillis();
		long windowMs = windowSeconds * 1000L;

		Window window = windows.compute(key, (k, existing) -> {
			if (existing == null || now - existing.start >= windowMs) {
				return new Window(now);
			}
			return existing;
		});
		int count = window.count.incrementAndGet();

		if (count > maxRequests) {
			long retryAfter = Math.max(1, (window.start + windowMs - now) / 1000);
			response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
			response.setHeader("Retry-After", String.valueOf(retryAfter));
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			response.setCharacterEncoding("UTF-8");
			response.getWriter().write(
					"{\"success\":false,\"message\":\"Too many requests. Please try again in "
							+ retryAfter + " seconds.\"}");
			return;
		}
		chain.doFilter(request, response);
	}

	private String clientKey(HttpServletRequest request) {
		String forwarded = request.getHeader("X-Forwarded-For");
		if (StringUtils.hasText(forwarded)) {
			return forwarded.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	private static final class Window {
		private final long start;
		private final AtomicInteger count = new AtomicInteger(0);

		private Window(long start) {
			this.start = start;
		}
	}
}
