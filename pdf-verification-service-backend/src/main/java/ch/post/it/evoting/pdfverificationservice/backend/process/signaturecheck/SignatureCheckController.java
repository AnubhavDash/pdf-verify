/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.signaturecheck;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.RouteConstants;

@RestController
@RequestMapping(RouteConstants.BASE_PATH + "/signature-check")
public class SignatureCheckController {

	private final SignatureCheckService signatureCheckService;

	public SignatureCheckController(final SignatureCheckService signatureCheckService) {
		this.signatureCheckService = signatureCheckService;
	}

	@GetMapping(produces = "application/json")
	public ImmutableMap<String, Boolean> importCertificate() {
		return signatureCheckService.checkSignature();
	}
}
