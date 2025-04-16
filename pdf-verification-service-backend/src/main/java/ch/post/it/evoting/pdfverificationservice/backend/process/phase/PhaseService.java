/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.phase;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.decryption.DecryptionService;

@Service
public class PhaseService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PhaseService.class);
	private static final String SESSION_PHASE_KEY = "phase";

	private final WorkingStorageRepository workingStorageRepository;

	public PhaseService(final WorkingStorageRepository workingStorageRepository) {
		this.workingStorageRepository = workingStorageRepository;
	}

	public Phase getSessionPhase() {
		return Optional.ofNullable(workingStorageRepository.getGlobalStorageKey(SESSION_PHASE_KEY))
				.map(Phase::valueOf)
				.orElse(Phase.CERTIFICATE_SELECTION);
	}

	public void setPhase(final Phase phase) {
		LOGGER.info("Changin current phase. [phase: {}]", phase);
		workingStorageRepository.putGlobalStorageKey(SESSION_PHASE_KEY, phase.name());
	}

	public void deleteSession() {
		workingStorageRepository.deleteStorage();
	}

}
