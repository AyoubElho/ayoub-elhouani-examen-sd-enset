import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, catchError, of, tap, throwError } from 'rxjs';
import {
  Beneficiary,
  CreateBeneficiaryRequest,
  CreateVirementRequest,
  StatutVirement,
  Virement
} from '../models/bank.models';

@Injectable({
  providedIn: 'root'
})
export class BankApiService {
  private readonly http = inject(HttpClient);
  private readonly gatewayUrl = 'http://localhost:8080';

  readonly gatewayOnline = signal<boolean>(false);

  private previewBeneficiaries: Beneficiary[] = [
    {
      id: 'ben-01',
      nom: 'Bennani',
      prenom: 'Youssef',
      rib: '007780000145230089124567',
      type: 'PHYSIQUE'
    },
    {
      id: 'ben-02',
      nom: 'El Fassi',
      prenom: 'Salma',
      rib: '230810000098451230007418',
      type: 'PHYSIQUE'
    },
    {
      id: 'ben-03',
      nom: 'Atlas Logistique',
      prenom: 'SARL',
      rib: '190780211160459088231154',
      type: 'MORALE'
    },
    {
      id: 'ben-04',
      nom: 'Chraibi',
      prenom: 'Mehdi',
      rib: '011780000045871200963251',
      type: 'PHYSIQUE'
    }
  ];

  private previewVirements: Virement[] = [
    {
      id: 'vir-9041',
      beneficiaryId: 'ben-03',
      sourceAccountRib: '230810000011112222333344',
      amount: 14800,
      description: 'Reglement facture transport T4',
      date: '2026-12-07T08:40:00',
      type: 'INSTANTANE',
      status: 'EXECUTED'
    },
    {
      id: 'vir-9042',
      beneficiaryId: 'ben-01',
      sourceAccountRib: '230810000011112222333344',
      amount: 6400,
      description: 'Loyer decembre Casablanca',
      date: '2026-12-07T09:12:00',
      type: 'NORMAL',
      status: 'PENDING'
    },
    {
      id: 'vir-9043',
      beneficiaryId: 'ben-02',
      sourceAccountRib: '230810000011112222333344',
      amount: 3250,
      description: 'Prestation audit comptable',
      date: '2026-12-06T16:25:00',
      type: 'INSTANTANE',
      status: 'EXECUTED'
    },
    {
      id: 'vir-9044',
      beneficiaryId: 'ben-04',
      sourceAccountRib: '230810000011112222333344',
      amount: 1950,
      description: 'Avance frais deplacement',
      date: '2026-12-05T11:05:00',
      type: 'NORMAL',
      status: 'CANCELED'
    }
  ];

  getBeneficiaries(): Observable<Beneficiary[]> {
    return this.http.get<Beneficiary[]>(`${this.gatewayUrl}/api/queries/beneficiaries`).pipe(
      tap(() => this.gatewayOnline.set(true)),
      catchError(() => {
        this.gatewayOnline.set(false);
        return of([...this.previewBeneficiaries]);
      })
    );
  }

  createBeneficiary(payload: CreateBeneficiaryRequest): Observable<{ id: string; message: string }> {
    return this.http
      .post<{ id: string; message: string }>(`${this.gatewayUrl}/api/commands/beneficiaries`, payload)
      .pipe(
        tap(() => this.gatewayOnline.set(true)),
        catchError((err) => {
          if (err.status === 0) {
            this.gatewayOnline.set(false);
            const normalized = (payload.rib || '').trim();
            if (!/^\d{24}$/.test(normalized) || normalized === '000000000000000000000000') {
              return throwError(() => ({ error: { error: `RIB invalide : ${payload.rib}` } }));
            }
            const id = 'ben-0' + (this.previewBeneficiaries.length + 1);
            this.previewBeneficiaries = [
              { id, ...payload, rib: normalized },
              ...this.previewBeneficiaries
            ];
            return of({ id, message: 'Beneficiaire enregistre en mode apercu' });
          }
          return throwError(() => err);
        })
      );
  }

  getVirements(): Observable<Virement[]> {
    return this.http.get<Virement[]>(`${this.gatewayUrl}/api/queries/virements`).pipe(
      tap(() => this.gatewayOnline.set(true)),
      catchError(() => {
        this.gatewayOnline.set(false);
        return of([...this.previewVirements]);
      })
    );
  }

  createVirement(
    payload: CreateVirementRequest
  ): Observable<{ id: string; status: string; message: string }> {
    return this.http
      .post<{ id: string; status: string; message: string }>(
        `${this.gatewayUrl}/api/commands/virements`,
        payload
      )
      .pipe(
        tap(() => this.gatewayOnline.set(true)),
        catchError((err) => {
          if (err.status === 0) {
            this.gatewayOnline.set(false);
            if (!payload.amount || payload.amount <= 100) {
              return throwError(() => ({
                error: { error: 'Le montant doit etre strictement superieur a 100 DH' }
              }));
            }
            if (payload.amount > 50000) {
              return throwError(() => ({
                error: { error: `Solde insuffisant pour le compte : ${payload.sourceAccountRib}` }
              }));
            }
            const id = 'vir-' + Math.floor(9050 + Math.random() * 900);
            this.previewVirements = [
              {
                id,
                ...payload,
                date: new Date().toISOString(),
                status: 'PENDING'
              },
              ...this.previewVirements
            ];
            return of({ id, status: 'PENDING', message: 'Ordre de virement cree en mode apercu' });
          }
          return throwError(() => err);
        })
      );
  }

  updateVirementStatus(
    id: string,
    status: StatutVirement
  ): Observable<{ id: string; status: string; message: string }> {
    return this.http
      .patch<{ id: string; status: string; message: string }>(
        `${this.gatewayUrl}/api/commands/virements/${id}/status`,
        { status }
      )
      .pipe(
        tap(() => this.gatewayOnline.set(true)),
        catchError((err) => {
          if (err.status === 0) {
            this.gatewayOnline.set(false);
            const target = this.previewVirements.find((v) => v.id === id);
            if (!target || target.status !== 'PENDING') {
              return throwError(() => ({
                error: { error: `Transition interdite vers ${status}` }
              }));
            }
            this.previewVirements = this.previewVirements.map((v) =>
              v.id === id ? { ...v, status } : v
            );
            return of({ id, status, message: 'Statut mis a jour' });
          }
          return throwError(() => err);
        })
      );
  }

  askChatbot(message: string): Observable<{ response: string }> {
    return this.http
      .post<{ response: string }>(`${this.gatewayUrl}/api/chatbot/chat`, { message })
      .pipe(
        tap(() => this.gatewayOnline.set(true)),
        catchError(() => {
          this.gatewayOnline.set(false);
          const q = message.toLowerCase();
          if (q.includes('beneficiaire') || q.includes('bénéficiaire')) {
            const list = this.previewBeneficiaries
              .map((b) => `- ${b.nom} ${b.prenom} (${b.type}) · RIB ${b.rib}`)
              .join('\n');
            return of({
              response: `${this.previewBeneficiaries.length} beneficiaires trouves via getAllBeneficiaries :\n${list}`
            });
          }
          const pending = this.previewVirements.filter((v) => v.status === 'PENDING');
          const executedTotal = this.previewVirements
            .filter((v) => v.status === 'EXECUTED')
            .reduce((s, v) => s + v.amount, 0);
          return of({
            response: `Synthese via getAllVirements : ${this.previewVirements.length} virements au journal, dont ${pending.length} en attente et ${executedTotal.toLocaleString('fr-MA')} DH executes.`
          });
        })
      );
  }

  bankLabelFromRib(rib: string): string {
    const code = (rib || '').substring(0, 3);
    const banks: Record<string, string> = {
      '007': 'AWB · 007',
      '230': 'CIH · 230',
      '190': 'BCP · 190',
      '011': 'BMCE · 011',
      '022': 'SGMA · 022'
    };
    return banks[code] || `RIB · ${code || '---'}`;
  }
}
