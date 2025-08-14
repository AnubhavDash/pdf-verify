/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {API_BASE_PATH} from "../app.module";
import {ErrorWidgetComponent} from "../error-widget/error-widget.component";
import {ErrorType, getErrorTypeFromString} from "../error-widget/error-type";

@Component({
  selector: 'app-pdfs-upload',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    ErrorWidgetComponent
  ],
  templateUrl: './pdf-selection.component.html',
  standalone: true,
})
export class PDFSelectionComponent {

  importPDFForm: FormGroup;
  importInProgress: boolean = false;
  errorType: ErrorType | undefined = undefined;
  fileName: string | undefined = undefined;
  selectedFiles: FileList | undefined;

  constructor(private readonly fb: FormBuilder, public phase: PhaseService, private readonly http: HttpClient) {
    this.importPDFForm = this.fb.group({
      // eslint-disable-next-line @typescript-eslint/unbound-method
      pdfsLocation: ['', [Validators.required]]
    });
  }

  selectFiles(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.selectedFiles = target.files as FileList;
  }

  importPDFs() {
    if (this.selectedFiles) {
      this.errorType = undefined;
      this.fileName = undefined;
      this.importInProgress = true;
      const formData: FormData = new FormData();
      for (const file of this.selectedFiles) {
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
}
