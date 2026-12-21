class ObserverStub {
  observe(): void {
    // jsdom has no layout
  }

  unobserve(): void {
    // jsdom has no layout
  }

  disconnect(): void {
    // jsdom has no layout
  }

  takeRecords(): [] {
    return [];
  }
}

globalThis.ResizeObserver ??= ObserverStub;
globalThis.IntersectionObserver ??= ObserverStub as unknown as typeof IntersectionObserver;
