import { Injectable, inject } from '@angular/core';
import {
  HttpClient,
  HttpDownloadProgressEvent,
  HttpEvent,
  HttpEventType,
  HttpResponse,
} from '@angular/common/http';
import { Observable, filter, map } from 'rxjs';

export const API_URL = 'http://localhost:8080/api';

export interface ChatReply {
  conversationId: string;
  reply: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  /** Envoie un message et attend la réponse complète de l'agent. */
  chat(message: string, conversationId: string): Observable<ChatReply> {
    return this.http.post<ChatReply>(`${API_URL}/chat`, { message, conversationId });
  }

  /**
   * Envoie un message et émet le texte cumulé de la réponse au fur et à mesure
   * qu'il arrive (streaming HTTP lu via l'API fetch).
   */
  chatStream(message: string, conversationId: string): Observable<string> {
    return this.http
      .post(`${API_URL}/chat/stream`, { message, conversationId }, {
        observe: 'events',
        responseType: 'text',
        reportProgress: true,
      })
      .pipe(
        filter(
          (event: HttpEvent<string>): event is HttpDownloadProgressEvent | HttpResponse<string> =>
            event.type === HttpEventType.DownloadProgress || event.type === HttpEventType.Response,
        ),
        map((event) =>
          event.type === HttpEventType.DownloadProgress ? (event.partialText ?? '') : (event.body ?? ''),
        ),
      );
  }
}
