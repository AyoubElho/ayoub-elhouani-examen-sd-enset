import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';
import { Beneficiary, CreateBeneficiaryRequest, TypePersonne } from '../../models/bank.models';

@Component({
  selector: 'app-beneficiaries',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './beneficiaries.component.html',
  styleUrl: './beneficiaries.component.css'
})
export class BeneficiariesComponent implements OnInit {
  private readonly api = inject(BankApiService);

  beneficiaries = signal<Beneficiary[]>([]);
  loading = signal(false);
  submitting = signal(false);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);
  searchTerm = signal('');

  form: CreateBeneficiaryRequest = {
    nom: '',
    prenom: '',
    rib: '',
    type: 'PHYSIQUE'
  };

  ngOnInit(): void {
    this.loadBeneficiaries();
  }

  loadBeneficiaries(): void {
    this.loading.set(true);
    this.api.getBeneficiaries().subscribe({
      next: (data) => {
        this.beneficiaries.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Impossible de charger les bénéficiaires depuis la passerelle API.');
        this.loading.set(false);
      }
    });
  }

  onSubmit(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.submitting.set(true);

    this.api.createBeneficiary(this.form).subscribe({
      next: (res) => {
        this.successMessage.set(res.message || 'Bénéficiaire enregistré.');
        this.form = { nom: '', prenom: '', rib: '', type: 'PHYSIQUE' };
        this.submitting.set(false);
        setTimeout(() => this.loadBeneficiaries(), 300);
      },
      error: (err) => {
        const msg = err?.error?.error || 'Erreur lors de la création du bénéficiaire.';
        this.errorMessage.set(msg);
        this.submitting.set(false);
      }
    });
  }

  filteredBeneficiaries(): Beneficiary[] {
    const term = this.searchTerm().trim().toLowerCase();
    if (!term) return this.beneficiaries();
    return this.beneficiaries().filter(
      (b) =>
        b.nom.toLowerCase().includes(term) ||
        b.prenom.toLowerCase().includes(term) ||
        b.rib.includes(term)
    );
  }

  formatRib(rib: string): string {
    return rib ? rib.replace(/(.{4})/g, '$1 ').trim() : '';
  }

  typeLabel(type: TypePersonne): string {
    return type === 'PHYSIQUE' ? 'Personne physique' : 'Personne morale';
  }
}
