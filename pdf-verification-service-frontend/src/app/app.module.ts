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
