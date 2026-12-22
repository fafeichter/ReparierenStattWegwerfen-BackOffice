import { signal, WritableSignal } from '@angular/core';

export interface WritableFakeResource<T> {
  hasValue: () => boolean;
  isLoading: () => boolean;
  error: () => unknown;
  value: WritableSignal<T | undefined>;
  reload: ReturnType<typeof vi.fn>;
  update: ReturnType<typeof vi.fn>;
}

export function writableResource<T>(initial: T | undefined): WritableFakeResource<T> {
  const value = signal<T | undefined>(initial);

  return {
    hasValue: () => value() !== undefined,
    isLoading: () => false,
    error: () => undefined,
    value,
    reload: vi.fn(),
    update: vi.fn(),
  };
}
