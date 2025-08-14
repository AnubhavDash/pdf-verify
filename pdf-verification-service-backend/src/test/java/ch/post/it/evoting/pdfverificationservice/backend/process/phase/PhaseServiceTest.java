/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.phase;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;

class PhaseServiceTest {

	private WorkingStorageRepository workingStorageRepository;
	private PhaseService phaseService;

	@BeforeEach
	void setUp() {
		workingStorageRepository = mock(WorkingStorageRepository.class);
		phaseService = new PhaseService(workingStorageRepository);
	}

	@Test
	@DisplayName("get session phase returns CERTIFICATE_SELECTION by default.")
	void getSessionPhaseDefault() {
		when(workingStorageRepository.getGlobalStorageKey(anyString())).thenReturn(null);

		final Phase phase = assertDoesNotThrow(() -> phaseService.getSessionPhase());
		assertEquals(Phase.CERTIFICATE_SELECTION, phase);
	}

	@ParameterizedTest
	@DisplayName("get session phase returns expected phase.")
	@EnumSource(Phase.class)
	void getSessionPhaseHappyPath(final Phase expected) {
		when(workingStorageRepository.getGlobalStorageKey(anyString())).thenReturn(expected.name());

		final Phase actual = assertDoesNotThrow(() -> phaseService.getSessionPhase());
		assertEquals(expected, actual);
	}

	@Test
	@DisplayName("set null phase throws NullPointerException.")
	void setPhaseNullPhaseThrows() {
		assertThrows(NullPointerException.class, () -> phaseService.setPhase(null));
	}

	@ParameterizedTest
	@DisplayName("set valid phase does not throw.")
	@EnumSource(Phase.class)
	void setPhaseHappyPath(final Phase phase) {
		assertDoesNotThrow(() -> phaseService.setPhase(phase));
		verify(workingStorageRepository, times(1)).putGlobalStorageKey(anyString(), eq(phase.name()));
	}

	@Test
	@DisplayName("delete session does not throw.")
	void deleteSessionHappyPath() {
		assertDoesNotThrow(() -> phaseService.deleteSession());
		verify(workingStorageRepository, times(1)).deleteStorage();
	}
}