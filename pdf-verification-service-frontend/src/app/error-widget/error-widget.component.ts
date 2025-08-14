/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component, Input} from '@angular/core';
import {ErrorType} from "./error-type";

@Component({
  selector: 'app-error-widget',
  templateUrl: './error-widget.component.html',
  standalone: true
})
export class ErrorWidgetComponent {
  @Input() errorType: ErrorType | undefined = undefined;
  @Input() fileName: string | undefined = undefined;

  protected readonly ErrorType = ErrorType;
}
