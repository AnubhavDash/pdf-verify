/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
package ch.post.it.evoting.pdfverificationservice.backend.process.certificateselection;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

public record CertificateInformationDto(String subject, String issuer, String validFrom, String validTo, String fingerprint) {
    public CertificateInformationDto {
        checkNotNull(subject);
        checkNotNull(issuer);
        checkNotNull(validFrom);
        checkNotNull(validTo);
        checkNotNull(fingerprint);
        checkArgument(!subject.isBlank());
        checkArgument(!issuer.isBlank());
        checkArgument(!validFrom.isBlank());
        checkArgument(!validTo.isBlank());
        checkArgument(!fingerprint.isBlank());
    }
}
