/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.certificateselection;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/certificate")
public class CertificateSelectionController {

	private final CertificateSelectionService certificateSelectionService;

	public CertificateSelectionController(final CertificateSelectionService certificateSelectionService) {
		this.certificateSelectionService = certificateSelectionService;
	}

	@PostMapping(consumes = "multipart/form-data", produces = "application/json")
	public CertificateInformationDto importCertificate(
			@RequestParam("certificate")
			final MultipartFile certificate) {
		checkNotNull(certificate);
		checkArgument(!certificate.isEmpty());

		return certificateSelectionService.importCertificate(certificate);
	}

	@GetMapping("validate")
	public void validateCertificate() {
		certificateSelectionService.validateCertificate();
	}
}
