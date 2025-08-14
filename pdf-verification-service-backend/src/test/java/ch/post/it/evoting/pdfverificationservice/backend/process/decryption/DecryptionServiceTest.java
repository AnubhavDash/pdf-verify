/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.decryption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.evotinglibraries.domain.common.SafePasswordHolder;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@DisplayName("decrypt with")
class DecryptionServiceTest {

	private PhaseService phaseService;
	private DecryptionService decryptionService;

	@BeforeEach
	void setUp() {
		final WorkingStorageRepository workingStorageRepository = mock(WorkingStorageRepository.class);
		phaseService = mock(PhaseService.class);
		decryptionService = new DecryptionService(workingStorageRepository, phaseService);

		when(phaseService.getSessionPhase()).thenReturn(Phase.DECRYPTION);
	}

	@ParameterizedTest
	@DisplayName("invalid phase throws IllegalStateException.")
	@EnumSource(value = Phase.class, names = { "DECRYPTION" }, mode = EnumSource.Mode.EXCLUDE)
	void decryptInvalidPhaseThrows(final Phase invalidPhase) {
		when(phaseService.getSessionPhase()).thenReturn(invalidPhase);

		try (final SafePasswordHolder testPassword = new SafePasswordHolder("testPassword".toCharArray())) {
			assertThrows(IllegalStateException.class, () -> decryptionService.decrypt(testPassword));
		}
	}

	@Test
	@DisplayName("null password throws NullPointerException.")
	void decryptNullPasswordThrows() {
		assertThrows(NullPointerException.class, () -> decryptionService.decrypt(null));
	}

	@Test
	@DisplayName("empty password throws IllegalArgumentException.")
	void decryptEmptyPasswordThrows() {
		try (final SafePasswordHolder emptyPassword = new SafePasswordHolder(new char[0])) {
			final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> decryptionService.decrypt(emptyPassword));

			final String expected = "Password must not be empty.";
			assertEquals(expected, exception.getMessage());
		}
	}
}