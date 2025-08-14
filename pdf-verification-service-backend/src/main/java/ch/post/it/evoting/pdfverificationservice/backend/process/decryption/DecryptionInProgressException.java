/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

public class DecryptionInProgressException extends RuntimeException {

	private final int progress;

	public DecryptionInProgressException(int progress) {
		this.progress = progress;
	}

	public int getProgress() {
		return progress;
	}
}