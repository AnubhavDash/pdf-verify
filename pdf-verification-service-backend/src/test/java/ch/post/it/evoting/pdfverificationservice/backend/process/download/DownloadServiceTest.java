/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.download;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@DisplayName("download with")
class DownloadServiceTest {

	private WorkingStorageRepository workingStorageRepository;
	private PhaseService phaseService;
	private DownloadService downloadService;

	@BeforeEach
	void setUp() {
		workingStorageRepository = mock(WorkingStorageRepository.class);
		phaseService = mock(PhaseService.class);
		downloadService = new DownloadService(workingStorageRepository, phaseService);

		when(phaseService.getSessionPhase()).thenReturn(Phase.SIGNATURE_CHECK);
	}

	@ParameterizedTest
	@DisplayName("invalid phase throws IllegalStateException.")
	@EnumSource(value = Phase.class, names = { "SIGNATURE_CHECK" }, mode = EnumSource.Mode.EXCLUDE)
	void downloadInvalidPhaseThrows(final Phase phase) {
		when(phaseService.getSessionPhase()).thenReturn(phase);
		assertThrows(IllegalStateException.class, () -> downloadService.download());
	}

	@Test
	@DisplayName("valid phase does not throw.")
	void downloadHappyPath() {
		when(workingStorageRepository.getDecryptedPDFsPathList()).thenReturn(ImmutableList.emptyList());
		assertDoesNotThrow(() -> downloadService.download());
	}
}