/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.signaturecheck;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.security.cert.CertificateFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@DisplayName("check signature with")
class SignatureCheckServiceTest {

	private PhaseService phaseService;
	private SignatureCheckService signatureCheckService;

	@BeforeEach
	void setUp() {
		final CertificateFactory factory = mock(CertificateFactory.class);
		final WorkingStorageRepository workingStorageRepository = mock(WorkingStorageRepository.class);
		phaseService = mock(PhaseService.class);
		signatureCheckService = new SignatureCheckService(workingStorageRepository, phaseService, factory);

		when(phaseService.getSessionPhase()).thenReturn(Phase.SIGNATURE_CHECK);
	}

	@ParameterizedTest
	@DisplayName("invalid phase throws IllegalStateException.")
	@EnumSource(value = Phase.class, names = { "SIGNATURE_CHECK" }, mode = EnumSource.Mode.EXCLUDE)
	void checkSignatureInvalidPhaseThrows(final Phase phase) {
		when(phaseService.getSessionPhase()).thenReturn(phase);
		assertThrows(IllegalStateException.class, () -> signatureCheckService.checkSignature());
	}
}