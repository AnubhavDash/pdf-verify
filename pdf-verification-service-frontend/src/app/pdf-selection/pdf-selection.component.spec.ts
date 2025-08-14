/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ComponentFixture, TestBed} from '@angular/core/testing';

import {PDFSelectionComponent} from './pdf-selection.component';

describe('PdfsUploadComponent', () => {
  let component: PDFSelectionComponent;
  let fixture: ComponentFixture<PDFSelectionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PDFSelectionComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(PDFSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
