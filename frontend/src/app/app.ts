import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  ApiService,
  Balance,
  Customer,
  Dashboard,
  Invoice,
} from './api.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  readonly api = inject(ApiService);

  readonly dashboard = signal<Dashboard | null>(null);
  readonly customers = signal<Customer[]>([]);
  readonly invoices = signal<Invoice[]>([]);
  readonly balances = signal<Record<number, Balance>>({});
  readonly message = signal('');
  readonly error = signal('');
  readonly busy = signal(false);

  loginForm = {
    email: 'owner@cafe-limmat.example',
    password: 'limmat-demo-2026',
  };

  customerForm = {
    name: '',
    street: '',
    buildingNumber: '',
    postalCode: '',
    city: 'Zurich',
    country: 'CH',
    email: '',
  };

  invoiceForm = {
    customerId: 0,
    description: 'Kaffeeservice',
    quantity: 30,
    unitPriceNet: 4.5,
    vatRate: 'STANDARD',
  };

  paymentAmounts: Record<number, number> = {};

  async ngOnInit(): Promise<void> {
    if (this.api.auth()) {
      await this.refresh();
    }
  }

  async login(): Promise<void> {
    await this.run(async () => {
      await this.api.login(this.loginForm.email, this.loginForm.password);
      await this.refresh();
      this.message.set('Welcome back.');
    });
  }

  logout(): void {
    this.api.logout();
    this.dashboard.set(null);
    this.customers.set([]);
    this.invoices.set([]);
  }

  async refresh(): Promise<void> {
    const [dashboard, customers, invoices] = await Promise.all([
      this.api.dashboard(),
      this.api.customers(),
      this.api.invoices(),
    ]);
    this.dashboard.set(dashboard);
    this.customers.set(customers);
    this.invoices.set(invoices);
    if (!this.invoiceForm.customerId && customers.length) {
      this.invoiceForm.customerId = customers[0].id;
    }
    const balances: Record<number, Balance> = {};
    for (const invoice of invoices) {
      balances[invoice.id] = await this.api.balance(invoice.id);
    }
    this.balances.set(balances);
  }

  async createCustomer(): Promise<void> {
    await this.run(async () => {
      await this.api.createCustomer(this.customerForm);
      this.customerForm = {
        name: '', street: '', buildingNumber: '', postalCode: '',
        city: 'Zurich', country: 'CH', email: '',
      };
      await this.refresh();
      this.message.set('Customer created.');
    });
  }

  async createInvoice(): Promise<void> {
    await this.run(async () => {
      await this.api.createInvoice({
        customerId: Number(this.invoiceForm.customerId),
        lines: [{
          description: this.invoiceForm.description,
          quantity: Number(this.invoiceForm.quantity),
          unitPriceNet: Number(this.invoiceForm.unitPriceNet),
          discountPercent: 0,
          vatRate: this.invoiceForm.vatRate,
        }],
      });
      await this.refresh();
      this.message.set('Draft invoice created.');
    });
  }

  async invoiceAction(invoice: Invoice, action: 'send' | 'pay' | 'cancel'): Promise<void> {
    await this.run(async () => {
      await this.api.invoiceAction(invoice.id, action);
      await this.refresh();
      this.message.set(`Invoice ${action} completed.`);
    });
  }

  async addPayment(invoice: Invoice): Promise<void> {
    const amount = Number(this.paymentAmounts[invoice.id]);
    if (!amount || amount <= 0) {
      this.error.set('Enter a payment amount first.');
      return;
    }
    await this.run(async () => {
      await this.api.addPayment(invoice.id, amount);
      this.paymentAmounts[invoice.id] = 0;
      await this.refresh();
      this.message.set('Payment recorded.');
    });
  }

  async reminder(invoice: Invoice): Promise<void> {
    await this.run(async () => {
      await this.api.createReminder(invoice.id);
      this.message.set('Mahnung created.');
    });
  }

  async pdf(invoice: Invoice): Promise<void> {
    await this.run(async () => {
      await this.api.downloadPdf(invoice);
      this.message.set('PDF downloaded.');
    });
  }

  async overdueCheck(): Promise<void> {
    await this.run(async () => {
      const result = await this.api.overdueCheck();
      await this.refresh();
      this.message.set(`${result.markedOverdue} invoice(s) marked overdue.`);
    });
  }

  async importCamt(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    await this.run(async () => {
      const result = await this.api.importCamt054(file) as {
        matched: number; unmatched: number; duplicates: number;
      };
      await this.refresh();
      this.message.set(
        `camt.054 imported: ${result.matched} matched, ` +
        `${result.unmatched} unmatched, ${result.duplicates} duplicates.`);
    });
    input.value = '';
  }

  money(value: number | undefined): string {
    return `CHF ${(value ?? 0).toFixed(2)}`;
  }

  private async run(action: () => Promise<void>): Promise<void> {
    this.busy.set(true);
    this.error.set('');
    this.message.set('');
    try {
      await action();
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Something went wrong.');
    } finally {
      this.busy.set(false);
    }
  }
}
