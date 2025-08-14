/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {API_BASE_PATH} from '../app.module';
import {retry} from 'rxjs';
import {Phase} from "./phase";

@Injectable({
  providedIn: 'root'
})
export class PhaseService {

  private phase: Phase | null;

  constructor(private readonly http: HttpClient) {
    this.phase = null;
    this.update();
  }

  get currentPhase() {
    return this.phase;
  }

  public update() {
    this.http.get(`${API_BASE_PATH}/phase`).pipe(retry({delay: 1000})).subscribe(phase => {
        this.phase = Phase[phase as keyof typeof Phase];
      }
    );
  }

  reset() {
    this.http.delete(`${API_BASE_PATH}/phase`).subscribe(() => {
      this.phase = null;
      this.update();
    });
  }
}
