/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend;

import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.post.it.evoting.evotinglibraries.domain.mapper.DomainObjectMapper;

@SpringBootApplication
public class PdfVerificationServiceBackendApplication {

	public static void main(final String[] args) {
		SpringApplication.run(PdfVerificationServiceBackendApplication.class, args);
	}

	@Bean
	public ObjectMapper objectMapper() {
		return DomainObjectMapper.getNewInstance();
	}

	@Bean
	public CertificateFactory certificateFactory() throws CertificateException {
		return CertificateFactory.getInstance("X.509");
	}
}
