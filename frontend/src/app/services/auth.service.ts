import { Injectable } from '@angular/core';
import axios, { AxiosInstance } from 'axios';
import { AuthResponse, ApiResponse } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private api: AxiosInstance;
  private token: string | null = null;
  private currentUser: AuthResponse | null = null;

  constructor() {
    this.api = axios.create({
      baseURL: 'http://localhost:8080/api'
    });

    // Load token from local storage on initialization
    this.token = localStorage.getItem('token');
    this.currentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
  }

  register(email: string, password: string, firstName: string, lastName: string, phone: string, role: string) {
    return this.api.post<ApiResponse<AuthResponse>>('/auth/register', {
      email,
      password,
      firstName,
      lastName,
      phone,
      role
    });
  }

  login(email: string, password: string) {
    return this.api.post<ApiResponse<AuthResponse>>('/auth/login', {
      email,
      password
    }).then(response => {
      if (response.data.data) {
        this.token = response.data.data.token;
        this.currentUser = response.data.data;
        localStorage.setItem('token', this.token!);
        localStorage.setItem('currentUser', JSON.stringify(this.currentUser));
        this.updateAuthHeader();
      }
      return response;
    });
  }

  logout() {
    this.token = null;
    this.currentUser = null;
    localStorage.removeItem('token');
    localStorage.removeItem('currentUser');
    this.updateAuthHeader();
  }

  getToken() {
    return this.token;
  }

  getCurrentUser() {
    return this.currentUser;
  }

  isAuthenticated() {
    return !!this.token;
  }

  updateAuthHeader() {
    if (this.token) {
      this.api.defaults.headers.common['Authorization'] = `Bearer ${this.token}`;
    } else {
      delete this.api.defaults.headers.common['Authorization'];
    }
  }

  getApiClient() {
    return this.api;
  }
}
