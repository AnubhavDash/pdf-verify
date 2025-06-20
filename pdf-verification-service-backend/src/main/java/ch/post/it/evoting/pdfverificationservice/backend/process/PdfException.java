/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

public class PdfException extends RuntimeException {

	public enum errorType {
		INVALID_CERTIFICATE,
		NO_VALID_FILE_SELECTED,
		INVALID_PASSWORD,
		ARCHIVE_IS_NOT_A_ZIP,
		ARCHIVE_CONTAINS_DIRECTORY,
		ARCHIVE_CONTAINS_TOO_MANY_FILES,
		ARCHIVE_WITH_SAME_NAME,
		MISSING_PDF,
		MISSING_P7;
	}

	private final String fileName;
	private final errorType type;

	public PdfException(final errorType type, final String fileName, final Throwable cause) {
		super(cause);
		this.fileName = fileName;
		this.type = type;
	}

	public PdfException(final errorType type, final String fileName) {
		this.fileName = fileName;
		this.type = type;
	}

	public PdfException(final errorType type) {
		this.fileName = null;
		this.type = type;
	}

	public String getFileName() {
		return fileName;
	}

	public errorType getType() {
		return type;
	}
}
