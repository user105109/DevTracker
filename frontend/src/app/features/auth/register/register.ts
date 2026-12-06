import {Component, inject, signal} from '@angular/core';
import {FormBuilder, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router, RouterLink} from '@angular/router';
import {AuthService} from '../../../core/auth/auth.service';
import {firstValueFrom} from 'rxjs';
import {MatError, MatFormField, MatInput, MatLabel} from '@angular/material/input';
import {MatButton} from '@angular/material/button';

@Component({
  imports: [
    MatFormField,
    ReactiveFormsModule,
    MatLabel,
    MatInput,
    MatError,
    MatButton,
    RouterLink
  ],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register {
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private authService = inject(AuthService);

  isLoading = signal(false);
  errorMessage = signal<string | null>(null);

  registerForm = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(5), Validators.maxLength(30)]],
    email: ['', [Validators.email, Validators.required]],
    password: ['', [Validators.required, Validators.minLength(8)]]
  })

  async onSubmit() {
    if (this.registerForm.invalid || this.isLoading()) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.isLoading.set(true);
    this.errorMessage.set(null);

    try {
      await firstValueFrom(this.authService.register(this.registerForm.getRawValue()));
      await this.router.navigateByUrl('/my-competencies');
    } catch (err: any) {
      const fieldErrors = err?.error?.errors;
      const firstFieldError = fieldErrors && typeof fieldErrors === 'object'
        ? Object.values(fieldErrors)[0]
        : null;
      this.errorMessage.set(
        (firstFieldError as string) ||
        err?.error?.message ||
        'Registration failed. Email may already be in use.'
      );
    } finally {
      this.isLoading.set(false);
    }
  }
}
