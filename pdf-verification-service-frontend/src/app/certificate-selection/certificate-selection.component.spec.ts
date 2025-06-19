/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ComponentFixture, TestBed} from '@angular/core/testing';

import {CertificateSelectionComponent} from './certificate-selection.component';

describe('CertificateUploadComponent', () => {
  let component: CertificateSelectionComponent;
  let fixture: ComponentFixture<CertificateSelectionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CertificateSelectionComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(CertificateSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
