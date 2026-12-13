import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { finalize } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { safeReturnUrl } from '../../core/auth.models';
import { apiError } from '../../core/api-error';

@Component({
  selector: 'app-auth', imports: [ReactiveFormsModule, RouterLink, MatButtonModule],
  templateUrl: './auth.component.html', styleUrl: './account.scss',
})
export class AuthComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly register = this.route.snapshot.data['register'] === true;
  protected readonly retour = safeReturnUrl(this.route.snapshot.queryParamMap.get('retour'));
  protected readonly expired = this.route.snapshot.queryParamMap.get('expiree') === 'true';
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly form = inject(FormBuilder).nonNullable.group({
    prenom: ['', this.register ? [Validators.required, Validators.maxLength(255), Validators.pattern(/\S/)] : []],
    nom: ['', this.register ? [Validators.required, Validators.maxLength(255), Validators.pattern(/\S/)] : []],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    telephone: ['', Validators.maxLength(255)],
    password: ['', [Validators.required, Validators.maxLength(128), ...(this.register ? [Validators.minLength(12)] : [])]],
    confirmation: [''],
  }, { validators: (form) => this.register && form.get('password')?.value !== form.get('confirmation')?.value
    ? { mismatch: true } : null });

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid || this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    const value = this.form.getRawValue();
    const action = this.register ? this.auth.register({ nom: value.nom.trim(), prenom: value.prenom.trim(),
      email: value.email.trim(), telephone: value.telephone.trim() || null }, value.password)
      : this.auth.login(value.email.trim(), value.password);
    action.pipe(takeUntilDestroyed(this.destroyRef), finalize(() => this.busy.set(false))).subscribe({
      next: () => { this.form.reset(); void this.router.navigateByUrl(this.retour); },
      error: (error: unknown) => this.error.set(error instanceof HttpErrorResponse && error.status === 401
        ? 'L’email ou le mot de passe est incorrect.' : apiError(error)),
    });
  }
}
