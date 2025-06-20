/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {NgIf} from "@angular/common";
import {API_BASE_PATH, CertificateInfo, ErrorType} from "../app.module";
import {ErrorWidgetComponent} from "../error-widget/error-widget.component";

@Component({
  selector: 'app-certificate-upload',
  imports: [
    ReactiveFormsModule,
    NgIf,
    FormsModule,
    ErrorWidgetComponent
  ],
  templateUrl: './certificate-selection.component.html',
  standalone: true,
})
export class CertificateSelectionComponent {

  importCertificateForm: FormGroup;
  inProgress: boolean = false;
  errorType: ErrorType | undefined = undefined;
  certificateInfo: CertificateInfo | undefined;
  confirmValidity: boolean = false;


  constructor(private fb: FormBuilder, public phase: PhaseService, private http: HttpClient) {
    this.importCertificateForm = this.fb.group({
      // eslint-disable-next-line @typescript-eslint/unbound-method
      certificate: ['', [Validators.required]]
    });
  }

  selectFile(event: Event): void {
    const target = event.target as HTMLInputElement;
    const selectedFile = target.files?.[0] as File || undefined;
    const formData: FormData = new FormData();
    formData.append('certificate', selectedFile);
    this.inProgress = true;
    this.errorType = undefined;
    this.http.post(`${API_BASE_PATH}/certificate`, formData)
      .subscribe({
        next: certificateInfo => {
          this.certificateInfo = certificateInfo as CertificateInfo;
          this.inProgress = false;
        },

        error: () => {
          this.certificateInfo = undefined;
          this.inProgress = false;
          this.errorType = ErrorType.INVALID_CERTIFICATE;
        }
      });
  }

  validateCertificate() {
    this.http.get(`${API_BASE_PATH}/certificate/validate`).subscribe(() => this.phase.update())
  }

}
