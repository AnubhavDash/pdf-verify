/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;
import ch.post.it.evoting.pdfverificationservice.backend.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/decryption")
public class DecryptionController {

	private final DecryptionService decryptionService;
	private static final Logger LOGGER = LoggerFactory.getLogger(DecryptionService.class);

	public DecryptionController(final DecryptionService decryptionService) {
		this.decryptionService = decryptionService;
	}

	@PostMapping(consumes = "text/plain")
	public void decrypt(
			@RequestBody
			final String password) {
		checkNotNull(password);

		try (final SafePasswordHolder safePasswordHolder = new SafePasswordHolder(password.toCharArray())) {
			final DecryptionService.Progress progress = decryptionService.decrypt(safePasswordHolder);
			if (!progress.isFinished()) {
				throw new DecryptionInProgressException(progress.getProgress());
			}
		}
	}

	public static class DecryptionInProgressException extends RuntimeException {
		private final int progress;

		public DecryptionInProgressException(int progress) {
			this.progress = progress;
		}

		public int getProgress() {
			return progress;
		}
	}
}
