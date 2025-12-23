import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  email: string = '';
  password: string = '';
  loading: boolean = false;
  submitted: boolean = false;
  error: string = '';

  constructor(private authService: AuthService) {}

  ngOnInit() {}

  onSubmit() {
    this.submitted = true;
    this.loading = true;
    this.error = '';

    this.authService.login(this.email, this.password)
      .then(() => {
        window.location.href = '/dashboard';
      })
      .catch(error => {
        this.error = error.response?.data?.message || 'Invalid email or password';
        this.loading = false;
      });
  }
}
