import { Component, OnInit } from '@angular/core';
import { JobService } from '../../services/job.service';
import { Job } from '../../models/models';

@Component({
  selector: 'app-job-list',
  templateUrl: './job-list.component.html',
  styleUrls: ['./job-list.component.css']
})
export class JobListComponent implements OnInit {
  jobs: Job[] = [];
  loading: boolean = true;
  error: string = '';
  searchKeyword: string = '';

  constructor(private jobService: JobService) {}

  ngOnInit() {
    this.loadJobs();
  }

  loadJobs() {
    this.loading = true;
    this.jobService.getAllJobs()
      .then(response => {
        this.jobs = response.data.data || [];
        this.loading = false;
      })
      .catch(error => {
        this.error = 'Failed to load jobs';
        this.loading = false;
      });
  }

  searchJobs() {
    if (!this.searchKeyword.trim()) {
      this.loadJobs();
      return;
    }

    this.loading = true;
    this.jobService.searchJobs(this.searchKeyword)
      .then(response => {
        this.jobs = response.data.data || [];
        this.loading = false;
      })
      .catch(error => {
        this.error = 'Search failed';
        this.loading = false;
      });
  }
}
