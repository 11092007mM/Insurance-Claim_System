import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { InsuranceProduct, errorText } from '../../models/models';

@Component({
  selector: 'app-product-list',
  imports: [RouterLink],
  templateUrl: './product-list.html',
  styleUrl: './product-list.css'
})
export class ProductList implements OnInit {
  private service = inject(ProductService);

  products = signal<InsuranceProduct[]>([]);
  term = signal('');
  message = signal('');
  error = signal('');

  filtered = computed(() => {
    const t = this.term().toLowerCase().trim();
    if (!t) return this.products();
    return this.products().filter(p =>
      p.productName.toLowerCase().includes(t) ||
      p.productCode.toLowerCase().includes(t) ||
      p.insuranceType.toLowerCase().includes(t));
  });

  ngOnInit() { this.load(); }

  load() {
    this.service.getAll().subscribe({
      next: data => { this.products.set(data); this.error.set(''); },
      error: err => this.error.set(errorText(err))
    });
  }

  toggleActive(p: InsuranceProduct) {
    this.service.update(p.productId!, { ...p, active: !p.active }).subscribe({
      next: () => {
        this.message.set(`Product ${p.active ? 'deactivated' : 'activated'}.`);
        this.error.set('');
        this.load();
      },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }

  remove(p: InsuranceProduct) {
    if (!confirm(`Delete product ${p.productName}?`)) return;
    this.service.delete(p.productId!).subscribe({
      next: () => { this.message.set('Product deleted.'); this.error.set(''); this.load(); },
      error: err => { this.message.set(''); this.error.set(errorText(err)); }
    });
  }
}