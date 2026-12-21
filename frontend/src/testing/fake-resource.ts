/** Minimal stand-in for the read side of the httpResource objects of the generated API clients. */
export interface FakeResource<T> {
  hasValue: () => boolean;
  value: () => T;
  isLoading: () => boolean;
  error: () => unknown;
}

export function fakeResource<T>(
  value: T | undefined,
  options: { loading?: boolean } = {},
): FakeResource<T> {
  return {
    hasValue: () => value !== undefined,
    value: () => value as T,
    isLoading: () => options.loading ?? false,
    error: () => undefined,
  };
}
