package com.example.project.validation;

/**
 * Central, reusable validation regexes. Declared as compile-time constants so they
 * can be referenced directly from {@code @Pattern(regexp = ...)} annotations on DTOs.
 */
public final class ValidationPatterns {

	private ValidationPatterns() {
	}

	/** Letters (any language), spaces, dots, apostrophes, hyphens — must start with a letter. No digits. */
	public static final String NAME = "^[\\p{L}][\\p{L} .'-]*$";
	public static final String NAME_MESSAGE = "must contain only letters (no numbers or special symbols)";

	/** Exactly 10 digits — not more, not less. */
	public static final String PHONE = "^\\d{10}$";
	public static final String PHONE_MESSAGE = "must be exactly 10 digits";

	/** Standard email shape requiring a real TLD. */
	public static final String EMAIL = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
	public static final String EMAIL_MESSAGE = "must be a valid email address";

	/** Rwandan National ID — 16 digits. */
	public static final String NATIONAL_ID = "^\\d{16}$";
	public static final String NATIONAL_ID_MESSAGE = "must be exactly 16 digits";

	/** Meter number — alphanumeric, dashes allowed, 4-30 chars. */
	public static final String METER_NUMBER = "^[A-Za-z0-9-]{4,30}$";
	public static final String METER_NUMBER_MESSAGE = "must be 4-30 alphanumeric characters";
}
