/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.pdfselection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@DisplayName("save PDFs with")
class PDFSelectionServiceTest {

	private WorkingStorageRepository workingStorageRepository;
	private PhaseService phaseService;
	private PDFSelectionService pdfSelectionService;
	private ImmutableMap<String, byte[]> encryptedPDFs;

	@BeforeEach
	void setUp() {
		workingStorageRepository = mock(WorkingStorageRepository.class);
		phaseService = mock(PhaseService.class);
		pdfSelectionService = new PDFSelectionService(workingStorageRepository, phaseService);

		when(phaseService.getSessionPhase()).thenReturn(Phase.PDF_SELECTION);

		encryptedPDFs = ImmutableMap.of(
				"test-file-1.pdf.aes", new byte[] { 0x01, 0x02, 0x03 },
				"test-file-2.pdf.aes", new byte[] { 0x01, 0x02, 0x03 }
		);
	}

	@ParameterizedTest
	@DisplayName("invalid phase throws IllegalStateException.")
	@EnumSource(value = Phase.class, names = { "PDF_SELECTION" }, mode = EnumSource.Mode.EXCLUDE)
	void savePDFsInvalidPhaseThrows(final Phase phase) {
		when(phaseService.getSessionPhase()).thenReturn(phase);
		assertThrows(IllegalStateException.class, () -> pdfSelectionService.savePDFs(encryptedPDFs));
	}

	@Test
	@DisplayName("null encrypted PDFs throws NullPointerException.")
	void savePDFsNullEncryptedPDFsThrows() {
		assertThrows(NullPointerException.class, () -> pdfSelectionService.savePDFs(null));
	}

	@Test
	@DisplayName("empty encrypted PDFs throws IllegalArgumentException.")
	void savePDFsEmptyEncryptedPDFsThrows() {
		final ImmutableMap<String, byte[]> emptyEncryptedPDFs = ImmutableMap.emptyMap();
		final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> pdfSelectionService.savePDFs(emptyEncryptedPDFs));

		final String expected = "No valid AES PDF file provided.";
		assertEquals(expected, exception.getMessage());
	}

	@Test
	@DisplayName("valid encrypted PDFs and phase does not throw.")
	void savePDFsHappyPath() {
		assertDoesNotThrow(() -> pdfSelectionService.savePDFs(encryptedPDFs));

		verify(workingStorageRepository, times(encryptedPDFs.size())).saveEncryptedPDF(any(), any());
		verify(phaseService, times(1)).setPhase(Phase.DECRYPTION);
	}
}