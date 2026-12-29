import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { CustomerService } from '../../services/customer.service';
import { Customer, errorText } from '../../models/models';

function pastDate(control: AbstractControl): ValidationErrors | null {
  if (!control.value) return null;
  return new Date(control.value) < new Date() ? null : { future: true };
}

@Component({
  selector: 'app-customer-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './customer-form.html',
  styleUrl: './customer-form.css'
})
export class CustomerForm implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(CustomerService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  id: number | null = null;
  error = signal('');

  form = this.fb.group({
    customerCode: ['', [Validators.required, Validators.maxLength(20)]],
    fullName: ['', [Validators.required, Validators.maxLength(100)]],
    dateOfBirth: ['', [Validators.required, pastDate]],
    phone: ['', [Validators.pattern(/^[0-9]{10}$/)]],
    email: ['', [Validators.email, Validators.maxLength(100)]],
    address: ['', [Validators.maxLength(255)]]
  });

  ngOnInit() {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.service.getById(this.id).subscribe({
        next: c => this.form.patchValue(c),
        error: err => this.error.set(errorText(err))
      });
    }
  }

  invalid(name: string): boolean {
    const c = this.form.get(name)!;
    return c.invalid && (c.touched || c.dirty);
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const body: Customer = {
      customerCode: v.customerCode!.trim(),
      fullName: v.fullName!.trim(),
      dateOfBirth: v.dateOfBirth!,
      phone: v.phone || undefined,
      email: v.email || undefined,
      address: v.address || undefined
    };
    const request = this.id ? this.service.update(this.id, body) : this.service.create(body);
    request.subscribe({
      next: () => this.router.navigate(['/customers']),
      error: err => this.error.set(errorText(err))
    });
  }
}