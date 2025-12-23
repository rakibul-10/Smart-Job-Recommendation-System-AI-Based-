import { Component, OnInit } from '@angular/core';
import { JobService } from '../../services/job.service';
import { ResumeService } from '../../services/resume.service';
import { JobRecommendation } from '../../models/models';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  recommendations: JobRecommendation[] = [];
  loading: boolean = true;
  error: string = '';
  selectedFile: File | null = null;
  uploadingResume: boolean = false;

  constructor(
    private jobService: JobService,
    private resumeService: ResumeService
  ) {}

  ngOnInit() {
    this.loadRecommendations();
  }

  loadRecommendations() {
    this.loading = true;
    this.jobService.getRecommendations()
      .then(response => {
        this.recommendations = response.data.data || [];
        this.loading = false;
      })
      .catch(error => {
        this.error = 'Failed to load recommendations';
        this.loading = false;
      });
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') {
      this.selectedFile = file;
    } else {
      this.error = 'Please select a PDF file';
    }
  }

  uploadResume() {
    if (!this.selectedFile) {
      this.error = 'Please select a file first';
      return;
    }

    this.uploadingResume = true;
    this.error = '';

    this.resumeService.uploadResume(this.selectedFile)
      .then(response => {
        this.uploadingResume = false;
        this.selectedFile = null;
        alert('Resume uploaded successfully!');
        this.loadRecommendations();
      })
      .catch(error => {
        this.error = error.response?.data?.message || 'Failed to upload resume';
        this.uploadingResume = false;
      });
  }

  applyJob(jobId: number) {
    alert('You have applied for this job!');
  }
}
