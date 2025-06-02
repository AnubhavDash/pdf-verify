/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component} from '@angular/core';
import {FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {PhaseService} from "../phase/phase.service";
import {HttpClient} from "@angular/common/http";
import {API_BASE_PATH} from "../app.module";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-pdfs-decryption',
  imports: [
    FormsModule,
    ReactiveFormsModule,
    NgIf
  ],
  templateUrl: './decryption.component.html',
  standalone: true,
})
export class DecryptionComponent {

  importForm: FormGroup;
  decryptionInProgress: boolean = false;
  error: boolean = false;

  constructor(private fb: FormBuilder, public phase: PhaseService, private http: HttpClient) {
    this.importForm = this.fb.group({
      // eslint-disable-next-line @typescript-eslint/unbound-method
      password: ['', [Validators.required]]
    });
  }

  submitPassword() {
    this.decryptionInProgress = true;
    this.error = false;
    this.http.post(`${API_BASE_PATH}/decryption`, this.importForm.value.password).subscribe({
      error: () => {
        this.decryptionInProgress = false;
        this.error = true;
        this.importForm.reset();
        this.phase.update();
      },
      next: () => {
        this.decryptionInProgress = false;
        this.phase.update();
      }
    });
  }
}
