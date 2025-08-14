/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.signaturecheck;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import org.bouncycastle.cms.CMSException;
import org.bouncycastle.cms.CMSProcessableFile;
import org.bouncycastle.cms.CMSSignedData;
import org.bouncycastle.cms.SignerInformationVerifier;
import org.bouncycastle.cms.jcajce.JcaSimpleSignerInfoVerifierBuilder;
import org.bouncycastle.operator.OperatorCreationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableMap;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class SignatureCheckService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SignatureCheckService.class);

	private final WorkingStorageRepository workingStorageRepository;
	private final PhaseService phaseService;
	private final CertificateFactory certificateFactory;

	public SignatureCheckService(final WorkingStorageRepository workingStorageRepository, final PhaseService phaseService,
			final CertificateFactory certificateFactory) {
		this.workingStorageRepository = workingStorageRepository;
		this.phaseService = phaseService;
		this.certificateFactory = certificateFactory;
	}

	public ImmutableMap<String, Boolean> checkSignature() {
		checkState(Phase.SIGNATURE_CHECK.equals(phaseService.getSessionPhase()));

		final X509Certificate certificate = getCertificate();
		final ImmutableMap<String, Boolean> signatures = workingStorageRepository.getDecryptedPDFsPathList().stream()
				.collect(ImmutableMap.toImmutableMap(
						decryptedPDFAndP7Path -> decryptedPDFAndP7Path.pdf().getFileName().toString(),
						decryptedPDFAndP7Path -> checkSignature(decryptedPDFAndP7Path.pdf(), decryptedPDFAndP7Path.p7(), certificate)
				));

		LOGGER.info("Signature of the encrypted PDFs checked.");

		return signatures;
	}

	private X509Certificate getCertificate() {
		try {
			final InputStream is = new ByteArrayInputStream(workingStorageRepository.loadCertificate().elements());
			return (X509Certificate) certificateFactory.generateCertificate(is);
		} catch (final CertificateException e) {
			throw new SignatureCheckServiceException(e);
		}
	}

	private boolean checkSignature(final Path data, final Path signature, final X509Certificate certificate) {
		checkNotNull(data);
		checkNotNull(signature);
		checkNotNull(certificate);
		try (final InputStream signatureInputStream = Files.newInputStream(signature)) {

			final SignerInformationVerifier verifier = new JcaSimpleSignerInfoVerifierBuilder().build(certificate);
			final CMSSignedData cmsSignedData = new CMSSignedData(new CMSProcessableFile(data.toFile()) {}, signatureInputStream);

			return cmsSignedData.getSignerInfos().getSigners().stream()
					.allMatch(signerInformation -> {
						try {
							final boolean verify = signerInformation.verify(verifier);
							LOGGER.info("Signature of PDF checked. [filename: {}, signatureCheck: {}]", data.getFileName(), verify);
							return verify;
						} catch (final CMSException e) {
							return false;
						}
					});

		} catch (final IOException | OperatorCreationException | CMSException e) {
			throw new SignatureCheckServiceException(e);
		}
	}

	public static class SignatureCheckServiceException extends RuntimeException {
		public SignatureCheckServiceException(final Throwable cause) {
			super(cause);
		}
	}
}
