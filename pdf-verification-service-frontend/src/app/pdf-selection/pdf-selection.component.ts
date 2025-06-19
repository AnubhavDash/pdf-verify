/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {API_BASE_PATH, ErrorType, getErrorTypeFromString} from "../app.module";
import {NgIf} from "@angular/common";
import {ErrorWidgetComponent} from "../error-widget/error-widget.component";

@Component({
  selector: 'app-pdfs-upload',
  imports: [
    ReactiveFormsModule,
    NgIf,
    ErrorWidgetComponent
  ],
  templateUrl: './pdf-selection.component.html',
  standalone: true,
})
export class PdfSelectionComponent {

  importPdfForm: FormGroup;
  importInProgress: boolean = false;
  errorType: ErrorType | undefined = undefined;
  fileName: string | undefined = undefined;
  selectedFiles: FileList | undefined;

  constructor(private fb: FormBuilder, public phase: PhaseService, private http: HttpClient) {
    this.importPdfForm = this.fb.group({
      // eslint-disable-next-line @typescript-eslint/unbound-method
      pdfsLocation: ['', [Validators.required]]
    });
  }

  selectFiles(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.selectedFiles = target.files as FileList;
  }

  importPdfs() {
    if (this.selectedFiles) {
      this.errorType = undefined;
      this.fileName = undefined;
      this.importInProgress = true;
      const formData: FormData = new FormData();
      for (let i = 0; i < this.selectedFiles.length; i++) {
        const file: File = this.selectedFiles[i];
        formData.append(file.name, file);
      }
      this.http.post(`${API_BASE_PATH}/pdf`, formData).subscribe({
        next: () => {
          this.importInProgress = false;
          this.phase.update()
        },
        error: (response) => {
          this.importInProgress = false;
          this.errorType = getErrorTypeFromString(response.error.type);
          this.fileName = response.error.fileName;
        }
      });
    }
  }

  protected readonly ErrorType = ErrorType;
}
