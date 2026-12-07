import { Routes } from '@angular/router';
import { BeneficiariesComponent } from './components/beneficiaries/beneficiaries.component';
import { VirementsComponent } from './components/virements/virements.component';
import { ChatbotComponent } from './components/chatbot/chatbot.component';

export const routes: Routes = [
  { path: '', redirectTo: 'virements', pathMatch: 'full' },
  { path: 'beneficiaries', component: BeneficiariesComponent },
  { path: 'virements', component: VirementsComponent },
  { path: 'chatbot', component: ChatbotComponent },
  { path: '**', redirectTo: 'virements' }
];
