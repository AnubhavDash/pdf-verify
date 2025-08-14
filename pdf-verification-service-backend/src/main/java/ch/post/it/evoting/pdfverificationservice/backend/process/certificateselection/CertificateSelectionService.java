/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.certificateselection;

import static ch.post.it.evoting.pdfverificationservice.backend.process.PDFException.ErrorType.INVALID_CERTIFICATE;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.util.HexFormat;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableByteArray;
import ch.post.it.evoting.evotinglibraries.domain.LocalDateTimeUtils;
import ch.post.it.evoting.pdfverificationservice.backend.process.PDFException;
import ch.post.it.evoting.pdfverificationservice.backend.process.PemConverterService;
import ch.post.it.evoting.pdfverificationservice.backend.process.WorkingStorageRepository;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.Phase;
import ch.post.it.evoting.pdfverificationservice.backend.process.phase.PhaseService;

@Service
public class CertificateSelectionService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CertificateSelectionService.class);

	private final WorkingStorageRepository workingStorageRepository;
	private final PemConverterService pemConverterService;
	private final PhaseService phaseService;

	public CertificateSelectionService(final WorkingStorageRepository workingStorageRepository, final PemConverterService pemConverterService,
			final PhaseService phaseService) {
		this.workingStorageRepository = workingStorageRepository;
		this.pemConverterService = pemConverterService;
		this.phaseService = phaseService;
	}

	public CertificateInformationDto importCertificate(final MultipartFile certificateFile) {
		checkState(Phase.CERTIFICATE_SELECTION.equals(phaseService.getSessionPhase()));
		checkNotNull(certificateFile);
		checkArgument(!certificateFile.isEmpty());

		LOGGER.info("Receive certificate from the user. [filename: {}]", certificateFile.getOriginalFilename());

		try {
			final X509Certificate certificate = pemConverterService.fromPem(new String(certificateFile.getBytes(), StandardCharsets.UTF_8));
			final CertificateInformationDto certificateInformationDto = new CertificateInformationDto(
					certificate.getSubjectX500Principal().getName(),
					certificate.getIssuerX500Principal().getName(),
					LocalDateTimeUtils.format(certificate.getNotBefore().toInstant()),
					LocalDateTimeUtils.format(certificate.getNotAfter().toInstant()),
					extractFingerprint(certificate)
			);
			LOGGER.info("Successfully parsed the certificate. [certificateInfo: {}]", certificateInformationDto);
			workingStorageRepository.createNewStorage();
			LOGGER.info("Successfully created the new storage.");
			workingStorageRepository.saveCertificate(ImmutableByteArray.of(certificateFile.getBytes()));
			LOGGER.info("Certificate saved.");
			return certificateInformationDto;

		} catch (final PemConverterService.PemConverterException e) {
			LOGGER.error("The certificate is invalid. [filename: {}]", certificateFile.getOriginalFilename());
			throw new PDFException(INVALID_CERTIFICATE);
		} catch (final IOException e) {
			LOGGER.error("An unexpected IO error occurred. [filename: {}]", certificateFile.getOriginalFilename());
			throw new UncheckedIOException(e);
		}
	}

	public void validateCertificate() {
		checkState(Phase.CERTIFICATE_SELECTION.equals(phaseService.getSessionPhase()));
		LOGGER.info("The user has validated the certificate.");
		phaseService.setPhase(Phase.PDF_SELECTION);
	}

	private String extractFingerprint(final X509Certificate certificate) {
		final byte[] encodedCertificate;
		try {
			encodedCertificate = certificate.getEncoded();
		} catch (final CertificateEncodingException e) {
			throw new IllegalStateException("Failed to get encoded certificate.", e);
		}

		final MessageDigest messageDigest;
		try {
			messageDigest = MessageDigest.getInstance("SHA-256");
		} catch (final NoSuchAlgorithmException e) {
			throw new IllegalStateException("Failed to get message digest instance.", e);
		}

		final byte[] digest = messageDigest.digest(encodedCertificate);
		final String sha256Fingerprint = HexFormat.ofDelimiter(":").formatHex(digest).toUpperCase(Locale.ENGLISH);

		LOGGER.info("Certificate fingerprint calculated. [certificate: {}, fingerprint: {}]", certificate.getSubjectX500Principal().getName(),
				sha256Fingerprint);

		return sha256Fingerprint;
	}
}
