import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent implements OnInit {
  firstName: string = '';
  lastName: string = '';
  email: string = '';
  password: string = '';
  phone: string = '';
  role: string = 'JOB_SEEKER';
  loading: boolean = false;
  submitted: boolean = false;
  error: string = '';
  success: string = '';

  roles = ['JOB_SEEKER', 'RECRUITER'];

  constructor(private authService: AuthService) {}

  ngOnInit() {}

  onSubmit() {
    this.submitted = true;
    this.loading = true;
    this.error = '';
    this.success = '';

    this.authService.register(this.email, this.password, this.firstName, this.lastName, this.phone, this.role)
      .then(() => {
        this.success = 'Registration successful! Redirecting to dashboard...';
        setTimeout(() => {
          window.location.href = '/dashboard';
        }, 2000);
      })
      .catch(error => {
        this.error = error.response?.data?.message || 'Registration failed';
        this.loading = false;
      });
  }
}
