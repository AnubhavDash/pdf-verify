/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {API_BASE_PATH} from "../app.module";
import {ErrorWidgetComponent} from "../error-widget/error-widget.component";
import {CertificateInformationDto} from "./certificate-information-dto";
import {ErrorType} from "../error-widget/error-type";

@Component({
  selector: 'app-certificate-upload',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    ErrorWidgetComponent
  ],
  templateUrl: './certificate-selection.component.html',
  standalone: true,
})
export class CertificateSelectionComponent {

  importCertificateForm: FormGroup;
  inProgress: boolean = false;
  errorType: ErrorType | undefined = undefined;
  certificateInformationDto: CertificateInformationDto | undefined;
  confirmValidity: boolean = false;


  constructor(private readonly fb: FormBuilder, public phase: PhaseService, private readonly http: HttpClient) {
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
        next: certificateInformationDto => {
          this.certificateInformationDto = certificateInformationDto as CertificateInformationDto;
          this.inProgress = false;
        },

        error: () => {
          this.certificateInformationDto = undefined;
          this.inProgress = false;
          this.errorType = ErrorType.INVALID_CERTIFICATE;
        }
      });
  }

  validateCertificate() {
    this.http.get(`${API_BASE_PATH}/certificate/validate`).subscribe(() => this.phase.update())
  }

}
