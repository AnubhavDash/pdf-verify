/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class PemConverterService {

	static final String CERTIFICATE_HEADER = "-----BEGIN CERTIFICATE-----";
	static final String CERTIFICATE_FOOTER = "-----END CERTIFICATE-----";
	private final CertificateFactory certFactory;

	public PemConverterService(final CertificateFactory certFactory) {
		this.certFactory = certFactory;
	}

	public X509Certificate fromPem(final String certificateAsPem) {
		checkNotNull(certificateAsPem);
		return Optional.of(certificateAsPem)
				.map(s -> s.replace(CERTIFICATE_HEADER, ""))
				.map(s -> s.replace(CERTIFICATE_FOOTER, ""))
				.map(s -> s.replaceAll("\\s", ""))
				.map(s -> {
					try {
						return Base64.getDecoder().decode(s);
					} catch (IllegalArgumentException e) {
						throw new PemConverterException(e);
					}
				})
				.map(bytes -> {
					try (final ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
						return (X509Certificate) certFactory.generateCertificate(inputStream);
					} catch (final CertificateException | IOException e) {
						throw new PemConverterException(e);
					}
				}).orElseThrow();
	}

	public static class PemConverterException extends RuntimeException {
		public PemConverterException(final Throwable cause) {
			super(cause);
		}
	}
}
