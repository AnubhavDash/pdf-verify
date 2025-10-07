/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

import static ch.post.it.evoting.pdfverificationservice.backend.process.FileNameValidation.MAX_FILENAME_LENGTH;
import static ch.post.it.evoting.pdfverificationservice.backend.process.FileNameValidation.validate;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("FileNameValidation validating a file name with")
class FileNameValidationTest {

	@Test
	@DisplayName("a null input should throw a NullPointerException")
	void validateNullThrows() {
		final String input = null;
		assertThrows(NullPointerException.class, () -> validate(input));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "   " })
	@DisplayName("a blank input should throw an IllegalArgumentException")
	void validateBlankThrows(final String input) {
		assertThrows(IllegalArgumentException.class, () -> validate(input));
	}

	@Test
	@DisplayName("a too long input should throw a PDFException")
	void validateTooLongThrows() {
		final String input = "a".repeat(MAX_FILENAME_LENGTH + 1);

		final PDFException exception = assertThrows(PDFException.class, () -> validate(input));
		assertEquals(PDFException.ErrorType.UNEXPECTED_FILENAME, exception.getType());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"C:\\folder\\subfolder\\file.pdf",
			"folder\\subfolder\\file.pdf",
			"..\\relative\\path\\file.pdf",
			"file\\with\\backslash.pdf",
			"file*with?illegal|chars<>.pdf",
			"file\"with:colon.pdf",
			"file/with/slash_and_illegal?.pdf",
			"file..with..parent..dir.pdf",
			"file_with..parent..dir.pdf",
			"..filewithparentdir.pdf",
			"filewithparentdir..pdf",
			"folder/document.pdf",
			"folder/subfolder/image_2025.png",
			"C:/users/test/file.txt",
			"/tmp/test/notes.md",
			"../folder/file.txt",
			".\\."
	})
	@DisplayName("an input containing illegal characters should throw a PDFException")
	void validateIllegalCharacterThrows(final String input) {
		final PDFException exception = assertThrows(PDFException.class, () -> validate(input));
		assertEquals(PDFException.ErrorType.UNEXPECTED_FILENAME, exception.getType());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"valid.pdf",
			"another_valid-file.name123.pdf",
			"archive-01.zip",
			"résumé.pdf",
			"data123.csv",
			"backup_2025-06-01.tar.gz",
			"notes (1).md"
	})
	@DisplayName("a valid input should validate successfully")
	void validateHappyPath(final String input) {
		assertDoesNotThrow(() -> validate(input));
	}

}
