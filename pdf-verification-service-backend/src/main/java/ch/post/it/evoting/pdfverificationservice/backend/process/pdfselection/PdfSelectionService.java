/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.pdfselection;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static java.lang.String.format;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class PdfSelectionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PdfSelectionService.class);
	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;

	public PdfSelectionService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
	}

	public void savePdfs(final ImmutableMap<String, byte[]> encryptedPdfs) {
		checkState(Phase.PDF_SELECTION.equals(phaseService.getSessionPhase()),
				format("Not in the right phase for this action. [currentPhase: %s, neededPhase: %s]", phaseService.getSessionPhase(),
						Phase.PDF_SELECTION));
		checkNotNull(encryptedPdfs, "The list of AES pdf files must not be null");
		checkArgument(!encryptedPdfs.isEmpty(), "No valid AES pdf file provided.");

		encryptedPdfs.forEach((fileName, fileContent) -> {
			workingStorageRepository.saveEncryptedPdf(fileName, new ImmutableByteArray(fileContent));
			LOGGER.info("Encrypted pdf saved. [filename: {}]", fileName);
		});

		LOGGER.info("All the pdf have been processed");
		phaseService.setPhase(Phase.DECRYPTION);
	}
}
