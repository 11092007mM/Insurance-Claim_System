import { Component, inject, signal, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ClaimDocumentService } from '../../services/claim-document.service';
import { ClaimService } from '../../services/claim.service';
import { Claim, ClaimDocument, DOC_STATUSES, errorText } from '../../models/models';

@Component({
  selector: 'app-claim-document-list',
  imports: [ReactiveFormsModule],
  templateUrl: './claim-document-list.html',
  styleUrl: './claim-document-list.css'
})
export class ClaimDocumentList implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(ClaimDocumentService);
  private claimService = inject(ClaimService);

  documents = signal<ClaimDocument[]>([]);
  claims = signal<Claim[]>([]);
  view = signal<'all' | 'pending'>('all');
  claimFilter = signal<number | null>(null);
  editingId = signal<number | null>(null);
  showForm = signal(false);
  statuses = DOC_STATUSES;
  message = signal('');
  error = signal('');

  form = this.fb.group({
    claimId: [null as number | null, Validators.required],
    documentType: ['', [Validators.required, Validators.maxLength(50)]],
    documentReference: ['', [Validators.required, Validators.maxLength(100)]],
    receivedDate: [new Date().toISOString().substring(0, 10)],
    verificationStatus: ['PENDING', Validators.required],
    remarks: ['', Validators.maxLength(255)]
  });

  ngOnInit() {
    this.claimService.getAll().subscribe({
      next: d => this.claims.set(d),
      error: e => this.error.set(errorText(e))
    });
    this.load();
  }

  load() {
    const request = this.view() === 'pending'
      ? this.service.getPending()
      : this.service.getAll(this.claimFilter() ?? undefined);
    request.subscribe({
      next: d => { this.documents.set(d); this.error.set(''); },
      error: e => this.error.set(errorText(e))
    });
  }

  setView(v: 'all' | 'pending') { this.view.set(v); this.load(); }

  setClaimFilter(value: string) {
    this.claimFilter.set(value ? Number(value) : null);
    this.load();
  }

  invalid(name: string): boolean {
    const c = this.form.get(name)!;
    return c.invalid && (c.touched || c.dirty);
  }

  openNew() {
    this.editingId.set(null);
    this.form.reset({
      claimId: this.claimFilter(),
      documentType: '',
      documentReference: '',
      receivedDate: new Date().toISOString().substring(0, 10),
      verificationStatus: 'PENDING',
      remarks: ''
    });
    this.error.set('');
    this.showForm.set(true);
  }

  edit(d: ClaimDocument) {
    this.editingId.set(d.documentId!);
    this.form.patchValue({
      claimId: d.claim.claimId,
      documentType: d.documentType,
      documentReference: d.documentReference,
      receivedDate: d.receivedDate ?? '',
      verificationStatus: d.verificationStatus,
      remarks: d.remarks ?? ''
    });
    this.error.set('');
    this.showForm.set(true);
  }

  cancelForm() { this.showForm.set(false); this.editingId.set(null); }

  save() {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const v = this.form.getRawValue();
    const body: ClaimDocument = {
      claim: { claimId: v.claimId! } as Claim,
      documentType: v.documentType!.trim(),
      documentReference: v.documentReference!.trim(),
      receivedDate: v.receivedDate || null,
      verificationStatus: v.verificationStatus!,
      remarks: v.remarks || undefined
    };
    const id = this.editingId();
    const request = id ? this.service.update(id, body) : this.service.create(body);
    request.subscribe({
      next: () => {
        this.message.set(id ? 'Document updated.' : 'Document added.');
        this.error.set('');
        this.showForm.set(false);
        this.editingId.set(null);
        this.load();
      },
      error: err => this.error.set(errorText(err))
    });
  }

  setStatus(d: ClaimDocument, status: string) {
    if (status === d.verificationStatus) return;
    this.service.update(d.documentId!, { ...d, verificationStatus: status }).subscribe({
      next: () => { this.message.set(`Document marked ${status}.`); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); this.load(); }
    });
  }

  remove(d: ClaimDocument) {
    if (!confirm(`Delete document ${d.documentReference}?`)) return;
    this.service.delete(d.documentId!).subscribe({
      next: () => { this.message.set('Document deleted.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }

  badge(status: string): string {
    return status === 'VERIFIED' ? 'bg-success' : status === 'REJECTED' ? 'bg-danger' : 'bg-warning text-dark';
  }
}