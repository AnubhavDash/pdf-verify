/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

public class PDFException extends RuntimeException {

	public enum ErrorType {
		INVALID_CERTIFICATE,
		NO_VALID_FILE_SELECTED,
		INVALID_PASSWORD,
		ARCHIVE_IS_NOT_A_ZIP,
		ARCHIVE_CONTAINS_DIRECTORY,
		ARCHIVE_CONTAINS_TOO_MANY_FILES,
		ARCHIVE_WITH_SAME_NAME,
		MISSING_PDF,
		MISSING_P7,
		UNEXPECTED_FILENAME
	}

	private final String fileName;
	private final ErrorType type;

	public PDFException(final ErrorType type, final String fileName, final Throwable cause) {
		super(cause);
		this.fileName = fileName;
		this.type = type;
	}

	public PDFException(final ErrorType type, final String fileName) {
		this.fileName = fileName;
		this.type = type;
	}

	public PDFException(final ErrorType type) {
		this.fileName = null;
		this.type = type;
	}

	public String getFileName() {
		return fileName;
	}

	public ErrorType getType() {
		return type;
	}
}
