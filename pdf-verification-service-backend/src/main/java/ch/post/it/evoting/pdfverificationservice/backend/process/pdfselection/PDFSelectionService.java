/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.pdfselection;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class PDFSelectionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PDFSelectionService.class);

	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;

	public PDFSelectionService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
	}

	public void savePDFs(final ImmutableMap<String, byte[]> encryptedPDFs) {
		checkState(Phase.PDF_SELECTION.equals(phaseService.getSessionPhase()));
		checkNotNull(encryptedPDFs);
		checkArgument(!encryptedPDFs.isEmpty(), "No valid AES PDF file provided.");

		encryptedPDFs.forEach((filename, fileContent) -> {
			workingStorageRepository.saveEncryptedPDF(filename, new ImmutableByteArray(fileContent));
			LOGGER.info("Encrypted PDF saved. [filename: {}]", filename);
		});

		LOGGER.info("All PDFs have been processed. [size: {}]", encryptedPDFs.size());
		phaseService.setPhase(Phase.DECRYPTION);
	}
}
