import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { forkJoin, interval, Subscription } from 'rxjs';

interface Account {
  vpa: string;
  holderName: string;
  bankBalance: number;
  walletBalance: number;
  balance?: number;
}

interface Transaction {
  id: string;
  senderVpa: string;
  receiverVpa: string;
  amount: number;
  paymentMode: string;
  status: string;
  bridgeNodeId: string;
  hopCount: number;
  settledAt: string;
}

interface MeshDevice {
  deviceId: string;
  hasInternet: boolean;
  packetCount: number;
  packetIds: string[];
}

interface MeshState {
  devices: MeshDevice[];
  idempotencyCacheSize: number;
}

interface LogEntry {
  time: string;
  message: string;
  type: 'info' | 'success' | 'warn' | 'error';
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit, OnDestroy {
  accounts: Account[] = [];
  transactions: Transaction[] = [];
  meshState: MeshState | null = null;
  serverKeyReady = false;
  loading = false;
  activityLog: LogEntry[] = [];
  currentStep = 1;

  readonly vpaOptions = ['alice@demo', 'bob@demo', 'carol@demo', 'dave@demo'];
  readonly deviceOptions = [
    'phone-alice',
    'phone-stranger1',
    'phone-stranger2',
    'phone-stranger3',
    'phone-bridge'
  ];

  form = {
    senderVpa: 'alice@demo',
    receiverVpa: 'bob@demo',
    amount: 500,
    pin: '1234',
    ttl: 5,
    startDevice: 'phone-alice'
  };

  private refreshSub?: Subscription;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.refresh(false);
    this.refreshSub = interval(4000).subscribe(() => this.refresh(false));
  }

  ngOnDestroy(): void {
    this.refreshSub?.unsubscribe();
  }

  get bridgeCount(): number {
    return this.meshState?.devices.filter(d => d.hasInternet).length ?? 0;
  }

  get totalPackets(): number {
    return this.meshState?.devices.reduce((sum, d) => sum + d.packetCount, 0) ?? 0;
  }

  refresh(showLog = false): void {
    if (showLog) this.loading = true;

    forkJoin({
      accounts: this.http.get<Account[]>('/api/accounts'),
      transactions: this.http.get<Transaction[]>('/api/transactions'),
      mesh: this.http.get<MeshState>('/api/mesh/state'),
      serverKey: this.http.get<{ publicKey: string }>('/api/server-key')
    }).subscribe({
      next: ({ accounts, transactions, mesh, serverKey }) => {
        this.accounts = accounts;
        this.transactions = transactions;
        this.meshState = mesh;
        this.serverKeyReady = !!serverKey.publicKey;
        this.updateStep();
      },
      error: () => {
        this.log('Could not reach backend. Start the server on port 8080.', 'error');
      },
      complete: () => {
        if (showLog) {
          this.log('Dashboard refreshed.', 'info');
          this.loading = false;
        }
      }
    });
  }

  sendDemoPayment(): void {
    if (this.form.senderVpa === this.form.receiverVpa) {
      this.log('Sender and receiver must be different.', 'warn');
      return;
    }

    this.loading = true;
    this.http.post<{ packetId: string; injectedAt: string; ttl: number }>('/api/demo/send', this.form).subscribe({
      next: (res) => {
        this.log(
          `Payment encrypted and injected at ${res.injectedAt} (packet ${res.packetId.substring(0, 8)}…, TTL ${res.ttl}).`,
          'success'
        );
        this.currentStep = 2;
        this.refresh(false);
      },
      error: () => {
        this.log('Failed to inject payment into mesh.', 'error');
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  runMeshGossip(): void {
    this.loading = true;
    this.http.post<{ transfers: number; deviceCounts: Record<string, number> }>('/api/mesh/gossip', {}).subscribe({
      next: (res) => {
        this.log(`Gossip round: ${res.transfers} packet transfer(s) across the mesh.`, 'success');
        this.currentStep = 3;
        this.refresh(false);
      },
      error: () => {
        this.log('Gossip round failed.', 'error');
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  flushMesh(): void {
    this.loading = true;
    this.http.post<{ uploadsAttempted: number; results: Array<{ bridgeNode: string; packetId: string; outcome: string; reason: string }> }>(
      '/api/mesh/flush', {}
    ).subscribe({
      next: (res) => {
        this.log(`${res.uploadsAttempted} bridge upload(s) attempted.`, 'info');
        res.results.forEach(r => {
          const detail = r.reason ? ` (${r.reason})` : '';
          this.log(`  ${r.bridgeNode}: packet ${r.packetId} → ${r.outcome}${detail}`, r.outcome === 'SETTLED' ? 'success' : 'warn');
        });
        this.currentStep = 4;
        this.refresh(false);
      },
      error: () => {
        this.log('Bridge flush failed.', 'error');
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  resetMesh(): void {
    this.loading = true;
    this.http.post('/api/mesh/reset', {}).subscribe({
      next: () => {
        this.log('Mesh and idempotency cache cleared.', 'info');
        this.currentStep = 1;
        this.refresh(false);
      },
      error: () => {
        this.log('Reset failed.', 'error');
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }

  formatBalance(value: number): string {
    return Number(value).toFixed(2);
  }

  formatTime(iso: string): string {
    return new Date(iso).toLocaleTimeString();
  }

  statusClass(status: string): string {
    return `status-${status.toLowerCase()}`;
  }

  private updateStep(): void {
    if (!this.meshState) return;
    if (this.transactions.length > 0) {
      this.currentStep = 4;
    } else if (this.totalPackets > 0 && this.bridgeCount > 0 &&
      this.meshState.devices.some(d => d.hasInternet && d.packetCount > 0)) {
      this.currentStep = 3;
    } else if (this.totalPackets > 0) {
      this.currentStep = 2;
    }
  }

  private log(message: string, type: LogEntry['type'] = 'info'): void {
    this.activityLog.unshift({
      time: new Date().toLocaleTimeString(),
      message,
      type
    });
    if (this.activityLog.length > 50) {
      this.activityLog.length = 50;
    }
  }
}
