import { Injectable } from '@angular/core';
import axios, { AxiosInstance } from 'axios';
import { ApiResponse } from '../models/models';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class ResumeService {
  private api: AxiosInstance;

  constructor(private authService: AuthService) {
    this.api = this.authService.getApiClient();
  }

  uploadResume(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return this.api.post<ApiResponse<any>>('/resume/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }

  deleteResume(resumeId: number) {
    return this.api.delete<ApiResponse<void>>(`/resume/${resumeId}`);
  }
}
