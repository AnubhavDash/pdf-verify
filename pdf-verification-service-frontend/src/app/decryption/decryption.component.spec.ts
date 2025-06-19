/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {ComponentFixture, TestBed} from '@angular/core/testing';

import {DecryptionComponent} from './decryption.component';

describe('PdfsDecryptionComponent', () => {
  let component: DecryptionComponent;
  let fixture: ComponentFixture<DecryptionComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DecryptionComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(DecryptionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
