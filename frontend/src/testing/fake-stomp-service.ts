import { Observable, Subject } from 'rxjs';

/** Replaces StompService in tests: messages are pushed per destination with emit(). */
export class FakeStompService {
  private readonly subjects = new Map<string, Subject<unknown>>();

  stream<T>(destination: string): Observable<T> {
    return this.subject(destination).asObservable() as Observable<T>;
  }

  emit(destination: string, message: unknown): void {
    this.subject(destination).next(message);
  }

  private subject(destination: string): Subject<unknown> {
    let subject = this.subjects.get(destination);

    if (!subject) {
      subject = new Subject<unknown>();
      this.subjects.set(destination, subject);
    }

    return subject;
  }
}
