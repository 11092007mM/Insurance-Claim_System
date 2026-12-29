import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ClaimService } from '../../services/claim.service';
import { Claim, CLAIM_STATUSES, errorText } from '../../models/models';

@Component({
  selector: 'app-claim-list',
  imports: [RouterLink],
  templateUrl: './claim-list.html',
  styleUrl: './claim-list.css'
})
export class ClaimList implements OnInit {
  private service = inject(ClaimService);

  claims = signal<Claim[]>([]);
  statuses = CLAIM_STATUSES;
  filter = signal('');
  message = signal('');
  error = signal('');

  ngOnInit() { this.load(); }

  load() {
    this.service.getAll(this.filter() || undefined).subscribe({
      next: data => { this.claims.set(data); this.error.set(''); },
      error: err => this.error.set(errorText(err))
    });
  }

  setFilter(value: string) { this.filter.set(value); this.load(); }

  changeStatus(c: Claim, status: string) {
    if (status === c.claimStatus) return;
    this.service.update(c.claimId!, { ...c, claimStatus: status }).subscribe({
      next: () => { this.message.set(`Claim ${c.claimNumber} moved to ${status}.`); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); this.load(); }
    });
  }

  remove(c: Claim) {
    if (!confirm(`Delete claim ${c.claimNumber}?`)) return;
    this.service.delete(c.claimId!).subscribe({
      next: () => { this.message.set('Claim deleted.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }

  badge(status: string): string {
    switch (status) {
      case 'APPROVED': case 'SETTLED': return 'bg-success';
      case 'REJECTED': return 'bg-danger';
      case 'UNDER_REVIEW': return 'bg-warning text-dark';
      default: return 'bg-primary';
    }
  }
}