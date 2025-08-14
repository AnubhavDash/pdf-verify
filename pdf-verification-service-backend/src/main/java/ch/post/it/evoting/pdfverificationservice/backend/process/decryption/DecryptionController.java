/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;
import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/decryption")
public class DecryptionController {

	private final DecryptionService decryptionService;

	public DecryptionController(final DecryptionService decryptionService) {
		this.decryptionService = decryptionService;
	}

	@PostMapping(consumes = "text/plain")
	public void decrypt(
			@RequestBody
			final String password) {
		checkNotNull(password);

		try (final SafePasswordHolder safePasswordHolder = new SafePasswordHolder(password.toCharArray())) {
			final DecryptionProgress progress = decryptionService.decrypt(safePasswordHolder);
			if (!progress.isFinished()) {
				throw new DecryptionInProgressException(progress.getProgress());
			}
		}
	}
}
