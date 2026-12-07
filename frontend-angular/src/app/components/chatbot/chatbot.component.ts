import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BankApiService } from '../../services/bank-api.service';
import { ChatMessage } from '../../models/bank.models';

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chatbot.component.html',
  styleUrl: './chatbot.component.css'
})
export class ChatbotComponent {
  readonly api = inject(BankApiService);

  messages = signal<ChatMessage[]>([
    {
      role: 'assistant',
      text: 'Session ouverte sur beneficiary-mcp-server et virement-mcp-server. Vous pouvez interroger le repertoire des beneficiaires ou l’etat des virements.',
      timestamp: new Date(),
      toolUsed: 'mcp.handshake'
    }
  ]);

  prompt = '';
  sending = signal(false);

  suggestions = [
    'Lister les beneficiaires enregistres',
    'Afficher la synthese des virements en attente',
    'Quel est le volume des virements executes'
  ];

  mcpServers = [
    {
      name: 'beneficiary-mcp-server',
      endpoint: 'localhost:8081/sse',
      tools: ['getAllBeneficiaries', 'getBeneficiaryById', 'getBeneficiaryByRib']
    },
    {
      name: 'virement-mcp-server',
      endpoint: 'localhost:8082/sse',
      tools: ['getAllVirements', 'getVirementById', 'getVirementsByBeneficiary']
    }
  ];

  sendMessage(text?: string): void {
    const content = (text ?? this.prompt).trim();
    if (!content || this.sending()) return;

    this.messages.update((list) => [
      ...list,
      { role: 'user', text: content, timestamp: new Date() }
    ]);
    if (!text) this.prompt = '';
    this.sending.set(true);

    const inferredTool = content.toLowerCase().includes('beneficiaire')
      ? 'getAllBeneficiaries'
      : 'getAllVirements';

    this.api.askChatbot(content).subscribe({
      next: (res) => {
        this.messages.update((list) => [
          ...list,
          {
            role: 'assistant',
            text: res.response,
            timestamp: new Date(),
            toolUsed: inferredTool
          }
        ]);
        this.sending.set(false);
      }
    });
  }
}
