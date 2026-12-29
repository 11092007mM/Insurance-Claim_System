import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { PolicyService } from '../../services/policy.service';
import { Policy, POLICY_STATUSES, errorText } from '../../models/models';

@Component({
  selector: 'app-policy-list',
  imports: [RouterLink],
  templateUrl: './policy-list.html',
  styleUrl: './policy-list.css'
})
export class PolicyList implements OnInit {
  private service = inject(PolicyService);

  policies = signal<Policy[]>([]);
  term = signal('');
  status = signal('');
  statuses = POLICY_STATUSES;
  message = signal('');
  error = signal('');

  filtered = computed(() => {
    const t = this.term().toLowerCase().trim();
    const s = this.status();
    return this.policies().filter(p =>
      (!s || p.policyStatus === s) &&
      (!t ||
        p.policyNumber.toLowerCase().includes(t) ||
        p.customer.fullName.toLowerCase().includes(t) ||
        p.product.productName.toLowerCase().includes(t)));
  });

  ngOnInit() { this.load(); }

  load() {
    this.service.getAll().subscribe({
      next: data => { this.policies.set(data); this.error.set(''); },
      error: err => this.error.set(errorText(err))
    });
  }

  cancel(p: Policy) {
    if (!confirm(`Cancel policy ${p.policyNumber}? The record is kept with status CANCELLED.`)) return;
    this.service.update(p.policyId!, { ...p, policyStatus: 'CANCELLED' }).subscribe({
      next: () => { this.message.set('Policy cancelled.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }

  remove(p: Policy) {
    if (!confirm(`Delete policy ${p.policyNumber}?`)) return;
    this.service.delete(p.policyId!).subscribe({
      next: () => { this.message.set('Policy deleted.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }

  badge(status: string): string {
    return status === 'ACTIVE' ? 'bg-success' : status === 'EXPIRED' ? 'bg-warning text-dark' : 'bg-secondary';
  }
}