import { Component, inject, signal, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { CustomerService } from '../../services/customer.service';
import { Customer, errorText } from '../../models/models';

@Component({
  selector: 'app-customer-list',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './customer-list.html',
  styleUrl: './customer-list.css'
})
export class CustomerList implements OnInit {
  private service = inject(CustomerService);

  customers = signal<Customer[]>([]);
  message = signal('');
  error = signal('');
  search = new FormControl('');

  ngOnInit() { this.load(); }

  load() {
    this.service.getAll(this.search.value?.trim() || undefined).subscribe({
      next: data => { this.customers.set(data); this.error.set(''); },
      error: err => this.error.set(errorText(err))
    });
  }

  clear() { this.search.setValue(''); this.load(); }

  remove(c: Customer) {
    if (!confirm(`Delete customer ${c.fullName}?`)) return;
    this.service.delete(c.customerId!).subscribe({
      next: () => { this.message.set('Customer deleted.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }
}