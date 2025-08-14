/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.phase;

import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/phase")
public class PhaseController {

	private final PhaseService phaseService;
	private final WorkingStorageRepository workingStorageRepository;

	public PhaseController(final PhaseService phaseService, final WorkingStorageRepository workingStorageRepository) {
		this.phaseService = phaseService;
		this.workingStorageRepository = workingStorageRepository;
	}

	@GetMapping(produces = "application/json")
	public Phase sessionPhase() {
		return phaseService.getSessionPhase();
	}

	@DeleteMapping()
	public void deleteSession() {
		phaseService.deleteSession();
	}

	@GetMapping(value = "key/{key}", produces = "application/json")
	public String getSessionKeyValue(
			@PathVariable
			final String key) {
		checkNotNull(key);
		return workingStorageRepository.getGlobalStorageKey(key);
	}
}
