/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.certificateselection;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.pdfverificationservice.backend.process.PemConverterService;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

class CertificateSelectionServiceTest {

	private PhaseService phaseService;
	private CertificateSelectionService certificateSelectionService;

	@BeforeEach
	void setUp() {
		final WorkingStorageRepository workingStorageRepository = mock(WorkingStorageRepository.class);
		final PemConverterService pemConverterService = mock(PemConverterService.class);
		phaseService = mock(PhaseService.class);
		certificateSelectionService = new CertificateSelectionService(workingStorageRepository, pemConverterService, phaseService);

		when(phaseService.getSessionPhase()).thenReturn(Phase.CERTIFICATE_SELECTION);
	}

	@Nested
	@DisplayName("import certificate with")
	class ImportCertificateTests {

		private static final MultipartFile CERTIFICATE_FILE = mock(MultipartFile.class);

		@ParameterizedTest
		@DisplayName("invalid phase throws IllegalStateException.")
		@EnumSource(value = Phase.class, names = { "CERTIFICATE_SELECTION" }, mode = EnumSource.Mode.EXCLUDE)
		void importCertificateInvalidPhaseThrows(final Phase invalidPhase) {
			when(phaseService.getSessionPhase()).thenReturn(invalidPhase);
			assertThrows(IllegalStateException.class, () -> certificateSelectionService.importCertificate(CERTIFICATE_FILE));
		}

		@Test
		@DisplayName("null certificate file throws NullPointerException.")
		void importCertificateNullCertificateFileThrows() {
			assertThrows(NullPointerException.class, () -> certificateSelectionService.importCertificate(null));
		}

		@Test
		@DisplayName("empty certificate file throws IllegalArgumentException.")
		void importCertificateEmptyCertificateFileThrows() {
			when(CERTIFICATE_FILE.isEmpty()).thenReturn(true);
			assertThrows(IllegalArgumentException.class, () -> certificateSelectionService.importCertificate(CERTIFICATE_FILE));
		}
	}

	@Nested
	@DisplayName("validate certificate with")
	class ValidateCertificateTests {

		@ParameterizedTest
		@DisplayName("invalid phase throws IllegalStateException.")
		@EnumSource(value = Phase.class, names = { "CERTIFICATE_SELECTION" }, mode = EnumSource.Mode.EXCLUDE)
		void validateCertificateInvalidPhaseThrows(final Phase phase) {
			when(phaseService.getSessionPhase()).thenReturn(phase);
			assertThrows(IllegalStateException.class, () -> certificateSelectionService.validateCertificate());
		}

		@Test
		@DisplayName("valid phase does not throw.")
		void validateCertificateHappyPath() {
			assertDoesNotThrow(() -> certificateSelectionService.validateCertificate());
			verify(phaseService, times(1)).setPhase(Phase.PDF_SELECTION);
		}
	}
}