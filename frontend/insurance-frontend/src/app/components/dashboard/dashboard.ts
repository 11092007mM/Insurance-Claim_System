import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardService } from '../../services/dashboard.service';
import { PolicyService } from '../../services/policy.service';
import { CLAIM_STATUSES, DashboardResponse, POLICY_STATUSES, Policy, errorText } from '../../models/models';

interface Slice {
  label: string;
  value: number;
  color: string;
  percent: number;
}

interface Bar {
  label: string;
  value: number;
  color: string;
  height: number;
}

const POLICY_COLORS: Record<string, string> = {
  ACTIVE: '#198754',
  EXPIRED: '#ffc107',
  CANCELLED: '#6c757d'
};

const CLAIM_COLORS: Record<string, string> = {
  SUBMITTED: '#0d6efd',
  UNDER_REVIEW: '#fd7e14',
  APPROVED: '#198754',
  REJECTED: '#dc3545',
  SETTLED: '#6f42c1'
};

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  private dashboardService = inject(DashboardService);
  private policyService = inject(PolicyService);

  data = signal<DashboardResponse | null>(null);
  expiring = signal<Policy[]>([]);
  error = signal('');

  // Pie chart: policies by status
  policySlices = computed<Slice[]>(() => {
    const d = this.data();
    if (!d) return [];
    const total = POLICY_STATUSES.reduce((sum, s) => sum + (d.policiesByStatus[s] ?? 0), 0);
    return POLICY_STATUSES.map(s => {
      const value = d.policiesByStatus[s] ?? 0;
      return {
        label: s,
        value,
        color: POLICY_COLORS[s] ?? '#adb5bd',
        percent: total ? Math.round((value / total) * 100) : 0
      };
    });
  });

  pieGradient = computed(() => {
    const slices = this.policySlices();
    const total = slices.reduce((sum, s) => sum + s.value, 0);
    if (!total) return '#e9ecef';
    let start = 0;
    const parts = slices
      .filter(s => s.value > 0)
      .map(s => {
        const end = start + (s.value / total) * 100;
        const part = `${s.color} ${start}% ${end}%`;
        start = end;
        return part;
      });
    return `conic-gradient(${parts.join(', ')})`;
  });

  // Bar chart: claims by status
  claimBars = computed<Bar[]>(() => {
    const d = this.data();
    if (!d) return [];
    const max = Math.max(1, ...CLAIM_STATUSES.map(s => d.claimsByStatus[s] ?? 0));
    return CLAIM_STATUSES.map(s => {
      const value = d.claimsByStatus[s] ?? 0;
      return {
        label: s,
        value,
        color: CLAIM_COLORS[s] ?? '#adb5bd',
        height: value === 0 ? 0 : Math.max(4, (value / max) * 85)
      };
    });
  });

  ngOnInit() { this.load(); }

  load() {
    this.dashboardService.get().subscribe({
      next: d => { this.data.set(d); this.error.set(''); },
      error: e => this.error.set(errorText(e))
    });
    this.policyService.getExpiring(30).subscribe({
      next: p => this.expiring.set(p),
      error: () => this.expiring.set([])
    });
  }
}