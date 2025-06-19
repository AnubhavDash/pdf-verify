/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component, Input} from '@angular/core';
import {ErrorType} from "../app.module";
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-error-widget',
  imports: [
    NgIf
  ],
  templateUrl: './error-widget.component.html',
  standalone: true
})
export class ErrorWidgetComponent {
  @Input() errorType: ErrorType | undefined = undefined;
  @Input() fileName: string | undefined = undefined;

  protected readonly ErrorType = ErrorType;
}
