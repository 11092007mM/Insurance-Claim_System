import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ClaimService } from '../../services/claim.service';
import { PolicyService } from '../../services/policy.service';
import { Claim, CLAIM_STATUSES, Policy, errorText } from '../../models/models';

@Component({
  selector: 'app-claim-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './claim-form.html',
  styleUrl: './claim-form.css'
})
export class ClaimForm implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(ClaimService);
  private policyService = inject(PolicyService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  id: number | null = null;
  error = signal('');
  policies = signal<Policy[]>([]);
  selectedPolicy = signal<Policy | null>(null);
  statuses = CLAIM_STATUSES;

  // Business rule: incident date must fall inside the policy period
  private periodRule = (g: AbstractControl): ValidationErrors | null => {
    const p = this.selectedPolicy();
    const d = g.get('incidentDate')?.value;
    if (!p || !d) return null;
    return d >= p.startDate && d <= p.endDate ? null : { outsidePeriod: true };
  };

  // Claim date cannot be before the incident date
  private dateOrder = (g: AbstractControl): ValidationErrors | null => {
    const i = g.get('incidentDate')?.value;
    const c = g.get('claimDate')?.value;
    return i && c && c < i ? { claimBeforeIncident: true } : null;
  };

  form = this.fb.group({
    claimNumber: ['', [Validators.required, Validators.maxLength(30)]],
    policyId: [null as number | null, Validators.required],
    incidentDate: ['', Validators.required],
    claimDate: [new Date().toISOString().substring(0, 10), Validators.required],
    claimedAmount: [null as number | null, [Validators.required, Validators.min(0.01)]],
    approvedAmount: [null as number | null, Validators.min(0)],
    claimStatus: ['SUBMITTED', Validators.required],
    remarks: ['', Validators.maxLength(255)]
  }, { validators: [this.periodRule, this.dateOrder] });

  ngOnInit() {
    this.form.get('policyId')!.valueChanges.subscribe(() => this.refreshPolicy());

    this.policyService.getAll().subscribe({
      next: d => { this.policies.set(d); this.refreshPolicy(); },
      error: e => this.error.set(errorText(e))
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.id = Number(idParam);
      this.service.getById(this.id).subscribe({
        next: c => {
          this.form.patchValue({
            claimNumber: c.claimNumber,
            policyId: c.policy.policyId,
            incidentDate: c.incidentDate,
            claimDate: c.claimDate,
            claimedAmount: c.claimedAmount,
            approvedAmount: c.approvedAmount ?? null,
            claimStatus: c.claimStatus,
            remarks: c.remarks ?? ''
          });
          this.refreshPolicy();
        },
        error: err => this.error.set(errorText(err))
      });
    }
  }

  private refreshPolicy() {
    const pid = this.form.get('policyId')!.value;
    this.selectedPolicy.set(this.policies().find(p => p.policyId === pid) ?? null);
    this.form.updateValueAndValidity();
  }

  invalid(name: string): boolean {
    const c = this.form.get(name)!;
    return c.invalid && (c.touched || c.dirty);
  }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const body: Claim = {
      claimNumber: v.claimNumber!.trim(),
      policy: { policyId: v.policyId! } as Policy,
      incidentDate: v.incidentDate!,
      claimDate: v.claimDate!,
      claimedAmount: Number(v.claimedAmount),
      approvedAmount: v.approvedAmount === null || v.approvedAmount === undefined ? null : Number(v.approvedAmount),
      claimStatus: v.claimStatus!,
      remarks: v.remarks || undefined
    };
    const request = this.id ? this.service.update(this.id, body) : this.service.create(body);
    request.subscribe({
      next: () => this.router.navigate(['/claims']),
      error: err => this.error.set(errorText(err))
    });
  }
}