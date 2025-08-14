/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ch.post.it.evoting.pdfverificationservice.backend.process.decryption.DecryptionInProgressException;

@RestControllerAdvice
public class PDFExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(PDFExceptionHandler.class);

	@ExceptionHandler(PDFException.class)
	public ResponseEntity<Map<String, Object>> handleProcessException(final PDFException ex) {
		LOGGER.error("User error", ex);

		final Map<String, Object> body = new HashMap<>();
		body.put("type", ex.getType().name());
		body.put("file", ex.getFileName());

		return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(body);
	}

	@ExceptionHandler(DecryptionInProgressException.class)
	public ResponseEntity<Map<String, Object>> handleProcessException(final DecryptionInProgressException ex) {
		final Map<String, Object> body = new HashMap<>();
		body.put("progress", ex.getProgress());

		return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
	}
}
