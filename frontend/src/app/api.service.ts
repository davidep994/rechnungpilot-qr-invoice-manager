import { Injectable, signal } from '@angular/core';

export interface AuthResponse {
  token: string;
  userId: number;
  companyId: number;
  companyName: string;
  email: string;
  role: string;
  qrIban: boolean;
}

export interface Dashboard {
  draftCount: number;
  sentCount: number;
  overdueCount: number;
  paidCount: number;
  openAmount: number;
  overdueAmount: number;
  paidThisMonth: number;
  paidThisYear: number;
}

export interface Customer {
  id: number;
  name: string;
  street: string;
  buildingNumber: string;
  postalCode: string;
  city: string;
  country: string;
  email: string;
}

export interface InvoiceLine {
  description: string;
  quantity: number;
  unitPriceNet: number;
  discountPercent: number;
  vatRate: number;
  lineNet: number;
}

export interface Invoice {
  id: number;
  number: string | null;
  status: string;
  currency: string;
  customerId: number;
  customerName: string;
  issueDate: string;
  dueDate: string;
  subtotalNet: number;
  vatTotal: number;
  totalGross: number;
  lines: InvoiceLine[];
}

export interface Balance {
  invoiceId: number;
  totalGross: number;
  paidAmount: number;
  remainingAmount: number;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  readonly auth = signal<AuthResponse | null>(
    JSON.parse(localStorage.getItem('rechnungpilot-auth') ?? 'null'),
  );

  private readonly baseUrl =
    location.hostname === 'localhost' || location.hostname === '127.0.0.1'
      ? 'http://localhost:8082/api'
      : '/api';

  async login(email: string, password: string): Promise<void> {
    const auth = await this.request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
    this.auth.set(auth);
    localStorage.setItem('rechnungpilot-auth', JSON.stringify(auth));
  }

  logout(): void {
    this.auth.set(null);
    localStorage.removeItem('rechnungpilot-auth');
  }

  dashboard(): Promise<Dashboard> {
    return this.request('/dashboard');
  }

  customers(): Promise<Customer[]> {
    return this.request('/customers');
  }

  createCustomer(customer: Omit<Customer, 'id'>): Promise<Customer> {
    return this.request('/customers', {
      method: 'POST',
      body: JSON.stringify({
        name: customer.name,
        address: {
          street: customer.street,
          buildingNumber: customer.buildingNumber,
          postalCode: customer.postalCode,
          city: customer.city,
          country: customer.country,
        },
        email: customer.email,
      }),
    });
  }

  invoices(): Promise<Invoice[]> {
    return this.request('/invoices');
  }

  createInvoice(invoice: unknown): Promise<Invoice> {
    return this.request('/invoices', {
      method: 'POST',
      body: JSON.stringify(invoice),
    });
  }

  invoiceAction(id: number, action: 'send' | 'pay' | 'cancel'): Promise<Invoice> {
    return this.request(`/invoices/${id}/${action}`, { method: 'POST' });
  }

  balance(id: number): Promise<Balance> {
    return this.request(`/invoices/${id}/balance`);
  }

  addPayment(id: number, amount: number): Promise<Balance> {
    return this.request(`/invoices/${id}/payments`, {
      method: 'POST',
      body: JSON.stringify({ amount }),
    });
  }

  createReminder(id: number): Promise<unknown> {
    return this.request(`/invoices/${id}/reminders`, { method: 'POST' });
  }

  overdueCheck(): Promise<{ markedOverdue: number }> {
    return this.request('/dashboard/overdue-check', { method: 'POST' });
  }

  async importCamt054(file: File): Promise<unknown> {
    const form = new FormData();
    form.append('file', file);
    return this.request('/payments/camt054', { method: 'POST', body: form });
  }

  async downloadPdf(invoice: Invoice): Promise<void> {
    const response = await fetch(`${this.baseUrl}/invoices/${invoice.id}/pdf`, {
      headers: this.headers(),
    });
    if (!response.ok) {
      throw new Error(await this.errorMessage(response));
    }
    const url = URL.createObjectURL(await response.blob());
    const link = document.createElement('a');
    link.href = url;
    link.download = `invoice-${invoice.number ?? invoice.id}.pdf`;
    link.click();
    URL.revokeObjectURL(url);
  }

  private headers(): Record<string, string> {
    const token = this.auth()?.token;
    return token ? { Authorization: `Bearer ${token}` } : {};
  }

  private async request<T>(path: string, init: RequestInit = {}): Promise<T> {
    const headers: Record<string, string> = { ...this.headers() };
    if (init.body && typeof init.body === 'string') {
      headers['Content-Type'] = 'application/json';
    }
    const response = await fetch(`${this.baseUrl}${path}`, { ...init, headers });
    if (!response.ok) {
      throw new Error(await this.errorMessage(response));
    }
    return response.json() as Promise<T>;
  }

  private async errorMessage(response: Response): Promise<string> {
    try {
      const body = await response.json();
      return body.message ?? `Request failed (${response.status})`;
    } catch {
      return `Request failed (${response.status})`;
    }
  }
}
