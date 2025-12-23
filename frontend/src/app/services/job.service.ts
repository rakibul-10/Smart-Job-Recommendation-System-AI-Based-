import { Injectable } from '@angular/core';
import axios, { AxiosInstance } from 'axios';
import { Job, JobRecommendation, ApiResponse } from '../models/models';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class JobService {
  private api: AxiosInstance;

  constructor(private authService: AuthService) {
    this.api = this.authService.getApiClient();
  }

  getAllJobs() {
    return this.api.get<ApiResponse<Job[]>>('/jobs');
  }

  getJobById(id: number) {
    return this.api.get<ApiResponse<Job>>(`/jobs/${id}`);
  }

  createJob(job: Job) {
    return this.api.post<ApiResponse<Job>>('/jobs', job);
  }

  updateJob(id: number, job: Job) {
    return this.api.put<ApiResponse<Job>>(`/jobs/${id}`, job);
  }

  deleteJob(id: number) {
    return this.api.delete<ApiResponse<void>>(`/jobs/${id}`);
  }

  searchJobs(keyword: string) {
    return this.api.get<ApiResponse<Job[]>>('/jobs/search', {
      params: { keyword }
    });
  }

  getRecommendations() {
    return this.api.get<ApiResponse<JobRecommendation[]>>('/recommendations');
  }

  getRecommendationsBySkills() {
    return this.api.get<ApiResponse<JobRecommendation[]>>('/recommendations/by-skills');
  }
}
