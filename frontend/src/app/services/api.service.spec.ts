import { TestBed } from '@angular/core/testing';
import { HttpEventType, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { API_URL, ApiService } from './api.service';

describe('ApiService', () => {
  let service: ApiService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ApiService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('posts the message and the conversation id to /chat', () => {
    let reply = '';
    service.chat('Bonjour', 'conv-1').subscribe((res) => (reply = res.reply));

    const req = httpMock.expectOne(`${API_URL}/chat`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ message: 'Bonjour', conversationId: 'conv-1' });
    req.flush({ conversationId: 'conv-1', reply: 'Salut !' });

    expect(reply).toBe('Salut !');
  });

  it('emits the streamed text progressively, then the full reply', () => {
    const received: string[] = [];
    service.chatStream('Liste des cours', 'conv-2').subscribe((text) => received.push(text));

    const req = httpMock.expectOne(`${API_URL}/chat/stream`);
    expect(req.request.method).toBe('POST');
    expect(req.request.reportProgress).toBe(true);
    req.event({ type: HttpEventType.DownloadProgress, loaded: 5, partialText: 'Voici' });
    req.flush('Voici les cours');

    expect(received).toEqual(['Voici', 'Voici les cours']);
  });
});
