import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';
import {
  Beneficiary,
  CreateVirementRequest,
  StatutVirement,
  Virement
} from '../../models/bank.models';

@Component({
  selector: 'app-virements',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './virements.component.html',
  styleUrl: './virements.component.css'
})
export class VirementsComponent implements OnInit {
  readonly api = inject(BankApiService);

  virements = signal<Virement[]>([]);
  beneficiaries = signal<Beneficiary[]>([]);
  loading = signal(false);
  submitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  statusFilter = signal<'ALL' | StatutVirement>('ALL');

  form: CreateVirementRequest = {
    beneficiaryId: '',
    sourceAccountRib: '230810000011112222333344',
    amount: 2500,
    description: '',
    type: 'INSTANTANE'
  };

  executedVolume = computed(() =>
    this.virements()
      .filter((v) => v.status === 'EXECUTED')
      .reduce((sum, v) => sum + v.amount, 0)
  );

  pendingVolume = computed(() =>
    this.virements()
      .filter((v) => v.status === 'PENDING')
      .reduce((sum, v) => sum + v.amount, 0)
  );

  availableBalance = computed(() => Math.max(0, 50000 - this.executedVolume()));

  pendingCount = computed(() => this.virements().filter((v) => v.status === 'PENDING').length);
  executedCount = computed(() => this.virements().filter((v) => v.status === 'EXECUTED').length);
  instantCount = computed(() => this.virements().filter((v) => v.type === 'INSTANTANE').length);

  filteredVirements = computed(() => {
    const f = this.statusFilter();
    if (f === 'ALL') return this.virements();
    return this.virements().filter((v) => v.status === f);
  });

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.loading.set(true);
    this.api.getBeneficiaries().subscribe({
      next: (data) => {
        this.beneficiaries.set(data);
        if (!this.form.beneficiaryId && data.length > 0) {
          this.form.beneficiaryId = data[0].id;
        }
      }
    });
    this.api.getVirements().subscribe({
      next: (data) => {
        this.virements.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      }
    });
  }

  onSubmit(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.submitting.set(true);

    this.api.createVirement(this.form).subscribe({
      next: (res) => {
        this.successMessage.set(res.message || 'Ordre de virement enregistre');
        this.form.description = '';
        this.submitting.set(false);
        setTimeout(() => this.loadData(), 220);
      },
      error: (err) => {
        const msg = err?.error?.error || 'Validation refusee par les regles metier';
        this.errorMessage.set(msg);
        this.submitting.set(false);
      }
    });
  }

  changeStatus(virementId: string, status: StatutVirement): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.api.updateVirementStatus(virementId, status).subscribe({
      next: () => {
        this.successMessage.set(`Ordre ${virementId} passe a ${this.statusLabel(status)}`);
        setTimeout(() => this.loadData(), 220);
      },
      error: (err) => {
        const msg = err?.error?.error || 'Transition refusee';
        this.errorMessage.set(msg);
      }
    });
  }

  beneficiaryName(beneficiaryId: string): string {
    const found = this.beneficiaries().find((b) => b.id === beneficiaryId);
    return found ? `${found.nom} ${found.prenom}` : beneficiaryId;
  }

  beneficiaryBank(beneficiaryId: string): string {
    const found = this.beneficiaries().find((b) => b.id === beneficiaryId);
    return found ? this.api.bankLabelFromRib(found.rib) : 'RIB';
  }

  statusLabel(status: StatutVirement): string {
    const labels: Record<StatutVirement, string> = {
      PENDING: 'En attente',
      EXECUTED: 'Execute',
      REJECTED: 'Rejete',
      CANCELED: 'Annule'
    };
    return labels[status];
  }

  formatDh(amount: number): string {
    return (
      new Intl.NumberFormat('fr-MA', {
        maximumFractionDigits: 0
      }).format(Math.round(amount)) + ' DH'
    );
  }
}
