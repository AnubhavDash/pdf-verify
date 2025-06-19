/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ComponentFixture, TestBed} from '@angular/core/testing';

import {SignatureCheckComponent} from './signature-check.component';

describe('SignatureCheckComponent', () => {
  let component: SignatureCheckComponent;
  let fixture: ComponentFixture<SignatureCheckComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SignatureCheckComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(SignatureCheckComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
