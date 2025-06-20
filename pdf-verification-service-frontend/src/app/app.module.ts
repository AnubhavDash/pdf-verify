/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';

import {AppComponent} from './app.component';
import {HttpClientModule} from "@angular/common/http";
import {FormsModule} from "@angular/forms";
import {CertificateSelectionComponent} from "./certificate-selection/certificate-selection.component";
import {DecryptionComponent} from "./decryption/decryption.component";
import {PdfSelectionComponent} from "./pdf-selection/pdf-selection.component";
import {SignatureCheckComponent} from "./signature-check/signature-check.component";

@NgModule({
  declarations: [
    AppComponent
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    CertificateSelectionComponent,
    SignatureCheckComponent,
    DecryptionComponent,
    PdfSelectionComponent
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule {
}

export const API_BASE_PATH = 'http://localhost:8080/api'

export enum Phase {
  CERTIFICATE_SELECTION,
  PDF_SELECTION,
  DECRYPTION,
  SIGNATURE_CHECK
}


export interface CertificateInfo {
  subject: string;
  issuer: string;
  validFrom: string;
  validTo: string;
  fingerprint: string;
}

export enum ErrorType {
  INVALID_CERTIFICATE = "INVALID_CERTIFICATE",
  ARCHIVE_IS_NOT_A_ZIP = "ARCHIVE_IS_NOT_A_ZIP",
  NO_VALID_FILE_SELECTED = "NO_VALID_FILE_SELECTED",
  INVALID_PASSWORD = "INVALID_PASSWORD",
  ARCHIVE_CONTAINS_DIRECTORY = "ARCHIVE_CONTAINS_DIRECTORY",
  ARCHIVE_CONTAINS_TOO_MANY_FILES = "ARCHIVE_CONTAINS_TOO_MANY_FILES",
  ARCHIVE_WITH_SAME_NAME = "ARCHIVE_WITH_SAME_NAME",
  MISSING_PDF = "MISSING_PDF",
  MISSING_P7 = "MISSING_P7",
  UNEXPECTED = "UNEXPECTED",
}

export function getErrorTypeFromString(errorString: string): ErrorType {
  if (Object.values(ErrorType).includes(errorString as ErrorType)) {
    return errorString as ErrorType;
  } else {
    return ErrorType.UNEXPECTED;
  }
}
