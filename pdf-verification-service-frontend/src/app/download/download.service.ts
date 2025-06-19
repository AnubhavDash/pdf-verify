/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {API_BASE_PATH} from "../app.module";
import {Observable} from "rxjs";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class DownloadService {

  constructor(private http: HttpClient) {
  }

  downloadDecryptedPdfs(): Observable<PdfsDownloadDto> {
    return this.http.get<PdfsDownloadDto>(`${API_BASE_PATH}/download`, {responseType: "json"});
  }
}

interface PdfsDownloadDto {
  filename: string;
  content: string;
}

