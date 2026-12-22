import { TestBed } from '@angular/core/testing';
import { SystemInfoControllerService } from '@api/system';
import { fakeResource } from '../../../testing/fake-resource';
import { NAV_ITEM, textOf } from '../../../testing/card';
import { Database } from './database';

describe('Database', () => {
  function render(systemInfo?: object) {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: SystemInfoControllerService,
          useValue: { getSystemInfoResource: () => fakeResource(systemInfo) },
        },
      ],
    });

    const fixture = TestBed.createComponent(Database);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the navigation item as card title', () => {
    const fixture = render();

    expect(fixture.nativeElement.querySelector('clr-card').id).toBe('card-id');
    expect(textOf(fixture)).toContain('Card Label');
  });

  it('does not break without system info', () => {
    expect(() => render(undefined)).not.toThrow();
  });

  it('shows the database and its connection pool', () => {
    const fixture = render({
      database: {
        name: 'MySQL',
        version: '9.1',
        url: 'jdbc:mysql://localhost/db',
        isolationLevel: 'REPEATABLE_READ',
        batchFetchSize: 16,
        connectionPool: {
          maximumPoolSize: 10,
          minimumIdle: 2,
          idleTimeout: 600000,
          maxLifetime: 1800000,
          connectionTimeout: 30000,
          leakDetectionThreshold: 0,
          activeConnections: 1,
          idleConnections: 2,
          totalConnections: 3,
        },
      },
    });

    const text = textOf(fixture);
    expect(text).toContain('Name: MySQL');
    expect(text).toContain('Version: 9.1');
    expect(text).toContain('Transaction Isolation: REPEATABLE_READ');
    expect(text).toContain('Batch Fetch Size: 16');
    expect(text).toContain('Maximum Pool Size: 10');
    expect(text).toContain('1 active, 2 idle, 3 total');
  });
});
