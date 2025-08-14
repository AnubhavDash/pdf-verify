/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
export interface CertificateInformationDto {
  subject: string;
  issuer: string;
  validFrom: string;
  validTo: string;
  fingerprint: string;
}
