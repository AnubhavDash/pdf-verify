/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, OnInit} from '@angular/core';
import {PhaseService} from "./phase/phase.service";
import {Phase} from "./app.module";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  standalone: false
})
export class AppComponent implements OnInit {

  protected readonly Phase = Phase;

  constructor(protected phase: PhaseService) {
  }

  ngOnInit(): void {
  }

  get certificateSelectionState() {
    return this.phase.currentPhase === Phase.CERTIFICATE_SELECTION ? ActivationState.selected : ActivationState.disabled;
  }

  get pdfsSelectionState() {
    return this.phase.currentPhase === Phase.PDF_SELECTION ? ActivationState.selected : ActivationState.disabled;
  }

  get decryptionState() {
    return this.phase.currentPhase && [
      Phase.DECRYPTION,
      Phase.SIGNATURE_CHECK
    ].includes(this.phase.currentPhase) ? ActivationState.selected : ActivationState.disabled;
  }

  resetData() {
    if (confirm("Are you sure that you want to reset the data? All data will be lost.")) {
      this.phase.reset();
    }
  }
}


enum ActivationState {
  selected = 'active',
  disabled = 'disabled'
}
