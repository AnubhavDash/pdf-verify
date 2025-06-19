/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */

import {Component, OnInit} from '@angular/core';
import {NgForOf, NgIf} from "@angular/common";
import {HttpClient} from '@angular/common/http';
import {API_BASE_PATH} from "../app.module";
import {DownloadService} from "../download/download.service";

@Component({
  selector: 'app-signature-check',
  imports: [
    NgForOf,
    NgIf
  ],
  templateUrl: './signature-check.component.html',
  standalone: true
})
export class SignatureCheckComponent implements OnInit {

  isSignatureValid: boolean = true;
  signatures: [string, boolean][] | undefined;

  constructor(private http: HttpClient, private downloadService: DownloadService) {
  }

  ngOnInit() {
    this.http.get(`${API_BASE_PATH}/signature-check`).subscribe(signatures => {
      this.signatures = Object.entries(signatures) as [string, boolean][];
      this.isSignatureValid = this.signatures.every(([_, value]) => value);
    });
  }

  downloadDecryptedPdfs() {
    this.downloadService.downloadDecryptedPdfs().subscribe(archive => {
      const src = `data:text/csv;base64,${archive.content}`;
      const link = document.createElement("a");
      link.href = src;
      link.download = archive.filename;
      link.click();
      link.remove();
    });
  }
}
