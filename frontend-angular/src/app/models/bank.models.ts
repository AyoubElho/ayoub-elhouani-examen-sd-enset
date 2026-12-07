export type TypePersonne = 'PHYSIQUE' | 'MORALE';

export interface Beneficiary {
  id: string;
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}

export interface CreateBeneficiaryRequest {
  nom: string;
  prenom: string;
  rib: string;
  type: TypePersonne;
}

export type TypeVirement = 'NORMAL' | 'INSTANTANE';

export type StatutVirement = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';

export interface Virement {
  id: string;
  beneficiaryId: string;
  sourceAccountRib: string;
  amount: number;
  description: string;
  date: string;
  type: TypeVirement;
  status: StatutVirement;
}

export interface CreateVirementRequest {
  beneficiaryId: string;
  sourceAccountRib: string;
  amount: number;
  description: string;
  type: TypeVirement;
}

export interface ChatMessage {
  role: 'user' | 'assistant';
  text: string;
  timestamp: Date;
  toolUsed?: string;
}
