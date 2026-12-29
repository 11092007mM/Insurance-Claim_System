import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { PolicyService } from '../../services/policy.service';
import { CustomerService } from '../../services/customer.service';
import { ProductService } from '../../services/product.service';
import { Customer, InsuranceProduct, Policy, POLICY_STATUSES, errorText } from '../../models/models';

function dateOrder(g: AbstractControl): ValidationErrors | null {
  const s = g.get('startDate')?.value;
  const e = g.get('endDate')?.value;
  return s && e && e <= s ? { dateOrder: true } : null;
}

@Component({
  selector: 'app-policy-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './policy-form.html',
  styleUrl: './policy-form.css'
})
export class PolicyForm implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(PolicyService);
  private customerService = inject(CustomerService);
  private productService = inject(ProductService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  id: number | null = null;
  error = signal('');
  customers = signal<Customer[]>([]);
  products = signal<InsuranceProduct[]>([]);
  statuses = POLICY_STATUSES;

  form = this.fb.group({
    policyNumber: ['', [Validators.required, Validators.maxLength(30)]],
    customerId: [null as number | null, Validators.required],
    productId: [null as number | null, Validators.required],
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
    premiumAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    sumInsured: [null as number | null, [Validators.required, Validators.min(0.01)]],
    policyStatus: ['ACTIVE', Validators.required]
  }, { validators: dateOrder });

  ngOnInit() {
    this.customerService.getAll().subscribe({ next: d => this.customers.set(d), error: e => this.error.set(errorText(e)) });
    this.productService.getAll().subscribe({ next: d => this.products.set(d), error: e => this.error.set(errorText(e)) });

    // New policy: suggest the product's base premium
    this.form.get('productId')!.valueChanges.subscribe(pid => {
      if (this.id) return;
      const p = this.products().find(x => x.productId === pid);
      if (p) this.form.patchValue({ premiumAmount: p.basePremium });
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.service.getById(this.id).subscribe({
        next: p => this.form.patchValue({
          policyNumber: p.policyNumber,
          customerId: p.customer.customerId,
          productId: p.product.productId,
          startDate: p.startDate,
          endDate: p.endDate,
          premiumAmount: p.premiumAmount,
          sumInsured: p.sumInsured,
          policyStatus: p.policyStatus
        }),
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
    const body: Policy = {
      policyNumber: v.policyNumber!.trim(),
      customer: { customerId: v.customerId! } as Customer,
      product: { productId: v.productId! } as InsuranceProduct,
      startDate: v.startDate!,
      endDate: v.endDate!,
      premiumAmount: Number(v.premiumAmount),
      sumInsured: Number(v.sumInsured),
      policyStatus: v.policyStatus!
    };
    const request = this.id ? this.service.update(this.id, body) : this.service.create(body);
    request.subscribe({
      next: () => this.router.navigate(['/policies']),
      error: err => this.error.set(errorText(err))
    });
  }
}