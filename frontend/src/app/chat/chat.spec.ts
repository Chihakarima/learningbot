import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Subject, of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { ChatComponent } from './chat';
import { ApiService } from '../services/api.service';

describe('ChatComponent', () => {
  let fixture: ComponentFixture<ChatComponent>;
  let component: ChatComponent;
  const api = { chatStream: vi.fn() };

  beforeEach(async () => {
    api.chatStream.mockReset();
    await TestBed.configureTestingModule({
      imports: [ChatComponent],
      providers: [{ provide: ApiService, useValue: api }],
    }).compileComponents();

    fixture = TestBed.createComponent(ChatComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('starts with a welcome message from the bot', () => {
    expect(component.messages()).toHaveLength(1);
    expect(component.messages()[0].role).toBe('bot');
    expect(component.messages()[0].html).toContain('<strong>LearningBot</strong>');
  });

  it('ignores blank messages', () => {
    component.send('   ');
    expect(api.chatStream).not.toHaveBeenCalled();
    expect(component.messages()).toHaveLength(1);
  });

  it('streams the bot reply and renders it as Markdown', () => {
    api.chatStream.mockReturnValue(of('Voici **les', 'Voici **les cours**'));

    component.send('Quels cours ?');

    const messages = component.messages();
    expect(messages).toHaveLength(3);
    expect(messages[1]).toMatchObject({ role: 'user', text: 'Quels cours ?' });
    expect(messages[2].role).toBe('bot');
    expect(messages[2].html).toContain('<strong>les cours</strong>');
    expect(component.loading()).toBe(false);
    expect(component.query()).toBe('');
  });

  it('keeps the same conversation id between two messages', () => {
    api.chatStream.mockReturnValue(of('OK'));

    component.send('Bonjour');
    component.send('Et ensuite ?');

    const [firstId, secondId] = api.chatStream.mock.calls.map((call) => call[1]);
    expect(firstId).toBeTruthy();
    expect(secondId).toBe(firstId);
  });

  it('starts a new conversation with a new id and a fresh history', () => {
    api.chatStream.mockReturnValue(of('OK'));
    component.send('Bonjour');
    const firstId = api.chatStream.mock.calls[0][1];

    component.newConversation();
    component.send('Salut');

    expect(api.chatStream.mock.calls[1][1]).not.toBe(firstId);
    expect(component.messages()).toHaveLength(3);
  });

  it('shows an error message when the server cannot be reached', () => {
    api.chatStream.mockReturnValue(throwError(() => new Error('Network error')));

    component.send('Bonjour');

    const last = component.messages().at(-1)!;
    expect(last.role).toBe('bot');
    expect(last.error).toBe(true);
    expect(component.loading()).toBe(false);
  });

  it('does not send a second message while a reply is loading', () => {
    api.chatStream.mockReturnValue(new Subject<string>());

    component.send('Premier');
    component.send('Second');

    expect(api.chatStream).toHaveBeenCalledTimes(1);
    expect(component.waitingForFirstChunk()).toBe(true);
  });

  it('displays user text as plain text, never as HTML', async () => {
    api.chatStream.mockReturnValue(of('OK'));

    component.send('<img src=x onerror=alert(1)>');
    await fixture.whenStable();

    const userBubble: HTMLElement = fixture.nativeElement.querySelector('.msg.user .bubble');
    expect(userBubble.textContent).toContain('<img src=x onerror=alert(1)>');
    expect(userBubble.querySelector('img')).toBeNull();
  });
});
