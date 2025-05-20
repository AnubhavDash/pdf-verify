/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {API_BASE_PATH, ErrorType, getErrorTypeFromString} from "../app.module";
import {NgIf} from "@angular/common";
import {interval, retry, switchMap, takeWhile, tap, timer} from "rxjs";
import {ErrorWidgetComponent} from "../error-widget/error-widget.component";

@Component({
  selector: 'app-pdfs-decryption',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf,
    ErrorWidgetComponent
  ],
  templateUrl: './decryption.component.html',
  standalone: true,
})
export class DecryptionComponent {

  importForm: FormGroup;
  decryptionInProgress: boolean = false;
  errorType: ErrorType | undefined = undefined;
  fileName: string | undefined = undefined;
  showPassword: boolean = false;
  decryptionProgress: number = 0;

  constructor(private fb: FormBuilder, public phase: PhaseService, private http: HttpClient) {
    this.importForm = this.fb.group({
      // eslint-disable-next-line @typescript-eslint/unbound-method
      password: ['', [Validators.required]]
    });
  }

  submitPassword() {
    this.decryptionInProgress = true;
    this.errorType = undefined;
    this.http.post(`${API_BASE_PATH}/decryption`, this.importForm.value.password).pipe(
      retry({
        delay: (response) => {
          if (response.status === 409) {
            this.decryptionProgress = response.error.progress;
            return timer(1500);
          }
          throw response;
        }
      })
    ).subscribe({
      error: (response) => {
        this.decryptionInProgress = false;
        this.errorType = getErrorTypeFromString(response.error.type);
        this.fileName = response.error.file;
        this.phase.update();
      },
      next: () => {
        this.decryptionInProgress = false;
        this.phase.update();
      }
    });
  }

  pollProgress() {
    interval(1000).pipe(
      switchMap(() => this.http.get<number>(`${API_BASE_PATH}/decryption/progress`)),
      tap(progress => this.decryptionProgress = progress),
      takeWhile(progress => progress < 100, true)
    ).subscribe();
  }
}
