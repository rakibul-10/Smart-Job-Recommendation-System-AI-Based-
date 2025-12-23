export interface User {
  id?: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string;
  role: string;
  active?: boolean;
  createdAt?: string;
}

export interface AuthResponse {
  token: string;
  type: string;
  userId: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}

export interface Skill {
  id?: number;
  name: string;
  description?: string;
  category?: string;
}

export interface Job {
  id?: number;
  title: string;
  description: string;
  requirements: string;
  experienceRequired: number;
  location: string;
  salaryMin: number;
  salaryMax: number;
  jobType: string;
  active: boolean;
  createdAt?: string;
  updatedAt?: string;
  recruiter?: User;
}

export interface JobRecommendation {
  job: Job;
  matchingScore: number;
  matchingPercentage: number;
  matchedSkills: string[];
  missingSkills: string[];
  relevanceReason: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  timestamp?: string;
}
