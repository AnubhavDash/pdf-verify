/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {API_BASE_PATH} from "../app.module";
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";
import {PDFsDownloadDto} from "./pdfs-download-dto";

@Injectable({
  providedIn: 'root'
})
export class DownloadService {

  constructor(private readonly http: HttpClient) {
  }

  downloadDecryptedPDFs(): Observable<PDFsDownloadDto> {
    return this.http.get<PDFsDownloadDto>(`${API_BASE_PATH}/download`, {responseType: "json"});
  }
}

