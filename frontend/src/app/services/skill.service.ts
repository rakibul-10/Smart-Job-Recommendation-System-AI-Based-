import { Injectable } from '@angular/core';
import axios, { AxiosInstance } from 'axios';
import { Skill, ApiResponse } from '../models/models';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class SkillService {
  private api: AxiosInstance;

  constructor(private authService: AuthService) {
    this.api = this.authService.getApiClient();
  }

  getAllSkills() {
    return this.api.get<ApiResponse<Skill[]>>('/skills');
  }

  getSkillById(id: number) {
    return this.api.get<ApiResponse<Skill>>(`/skills/${id}`);
  }

  createSkill(skill: Skill) {
    return this.api.post<ApiResponse<Skill>>('/skills', skill);
  }

  searchSkills(keyword: string) {
    return this.api.get<ApiResponse<Skill[]>>('/skills/search', {
      params: { keyword }
    });
  }

  deleteSkill(id: number) {
    return this.api.delete<ApiResponse<void>>(`/skills/${id}`);
  }
}
