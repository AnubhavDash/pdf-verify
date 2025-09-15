/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.UNEXPECTED_FILENAME;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileNameValidation {
	private static final Logger LOGGER = LoggerFactory.getLogger(FileNameValidation.class);

	public static final int MAX_FILENAME_LENGTH = 255;

	// Allows unicode letters, unicode digits, spaces, dots, underscores, hyphens and parentheses
	private static final String ALLOWED_CHARS_REGEX = "^[\\p{L}\\p{N} ._\\-()]+$";

	private static final String PARENT_DIR_CHARS = "..";

	private FileNameValidation() {
		// Intentionally left blank.
	}

	/**
	 * Validates a file name by checking that the file name does not exceed the maximum length of {@value MAX_FILENAME_LENGTH} characters and contains
	 * only allowed characters.
	 *
	 * @param input the file name to be validated.
	 * @return the validated file name.
	 * @throws NullPointerException     if the file name is null.
	 * @throws IllegalArgumentException if the file name is blank.
	 * @throws PDFException             if the file name is too long or contains unexpected characters.
	 */
	public static String validate(final String input) {
		checkNotNull(input);
		checkArgument(!input.isBlank());

		if (input.length() > MAX_FILENAME_LENGTH) {
			LOGGER.error("File name too long. [input: {}]", input);
			throw new PDFException(UNEXPECTED_FILENAME, input);
		}
		if (!input.matches(ALLOWED_CHARS_REGEX)) {
			LOGGER.error("File name contains illegal characters. [input: {}]", input);
			throw new PDFException(UNEXPECTED_FILENAME, input);
		}
		if (input.contains(PARENT_DIR_CHARS)) {
			LOGGER.error("File name contains illegal parent directory characters. [input: {}]", input);
			throw new PDFException(UNEXPECTED_FILENAME, input);
		}

		return input;
	}
}
