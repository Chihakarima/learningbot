import {
  ChangeDetectionStrategy,
  Component,
  ElementRef,
  OnDestroy,
  afterRenderEffect,
  computed,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { Marked } from 'marked';
import { ApiService } from '../services/api.service';

export interface Message {
  role: 'bot' | 'user';
  /** Texte brut (affiché tel quel pour l'utilisateur). */
  text: string;
  /** Rendu HTML du Markdown, uniquement pour les messages du bot (assaini par Angular). */
  html?: string;
  time: string;
  error?: boolean;
}

const markdown = new Marked({ gfm: true, breaks: true });

const WELCOME =
  'Bonjour ! Je suis **LearningBot**. Je peux consulter les cours, les catégories et les inscriptions, ' +
  'créer des cours ou inscrire un apprenant. Que voulez-vous faire ?';

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html',
  styleUrl: './chat.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChatComponent implements OnDestroy {
  private readonly api = inject(ApiService);
  private readonly container = viewChild<ElementRef<HTMLElement>>('messagesContainer');
  private conversationId = newConversationId();
  private subscription?: Subscription;

  readonly suggestions = [
    'Quels cours sont disponibles ?',
    'Liste les catégories',
    'Qui est inscrit à quels cours ?',
    'Crée une catégorie DevOps',
  ];

  readonly query = signal('');
  readonly loading = signal(false);
  readonly messages = signal<Message[]>([botMessage(WELCOME)]);
  /** Indicateur « en train d'écrire » tant que le premier morceau de réponse n'est pas arrivé. */
  readonly waitingForFirstChunk = computed(() => this.loading() && this.messages().at(-1)?.role === 'user');

  constructor() {
    // Fait défiler la conversation vers le bas à chaque nouveau message ou morceau de réponse.
    afterRenderEffect(() => {
      this.messages();
      this.waitingForFirstChunk();
      const element = this.container()?.nativeElement;
      element?.scrollTo({ top: element.scrollHeight, behavior: 'smooth' });
    });
  }

  send(text: string = this.query()): void {
    const message = text.trim();
    if (!message || this.loading()) return;

    this.query.set('');
    this.loading.set(true);
    this.messages.update((list) => [...list, { role: 'user', text: message, time: now() }]);

    let botIndex = -1;
    this.subscription = this.api.chatStream(message, this.conversationId).subscribe({
      next: (partialText) => {
        if (!partialText) return;
        if (botIndex === -1) {
          botIndex = this.messages().length;
          this.messages.update((list) => [...list, botMessage(partialText)]);
        } else {
          this.messages.update((list) =>
            list.map((m, i) => (i === botIndex ? botMessage(partialText, m.time) : m)),
          );
        }
      },
      error: () => {
        this.loading.set(false);
        this.messages.update((list) => [
          ...list.filter((_, i) => i !== botIndex),
          { ...botMessage("Impossible de joindre le serveur. Vérifiez que l'API est démarrée puis réessayez."), error: true },
        ]);
      },
      complete: () => {
        this.loading.set(false);
        if (botIndex === -1) {
          this.messages.update((list) => [...list, botMessage("Je n'ai pas reçu de réponse. Réessayez.")]);
        }
      },
    });
  }

  /** Repart d'une conversation vide : l'agent oublie les échanges précédents. */
  newConversation(): void {
    this.subscription?.unsubscribe();
    this.conversationId = newConversationId();
    this.loading.set(false);
    this.query.set('');
    this.messages.set([botMessage(WELCOME)]);
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
  }
}

function botMessage(text: string, time: string = now()): Message {
  return { role: 'bot', text, html: markdown.parse(text, { async: false }) as string, time };
}

function now(): string {
  return new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
}

function newConversationId(): string {
  return globalThis.crypto?.randomUUID?.() ?? `${Date.now()}-${Math.random().toString(36).slice(2)}`;
}
