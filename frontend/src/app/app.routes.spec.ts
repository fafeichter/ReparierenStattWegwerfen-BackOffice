import { Route } from '@angular/router';
import { routes } from './app.routes';
import { Dashboard } from './dashboard/dashboard';
import { SystemInfo } from './system-info/system-info';

describe('routes', () => {
  const children = routes[0].children as Route[];
  const child = (path: string) => children.find((route) => route.path === path)!;

  it('protects all pages with the login guard', () => {
    expect(routes[0].canActivateChild).toHaveLength(1);
  });

  it('redirects the root to the dashboard', () => {
    expect(child('').redirectTo).toBe('dashboard');
  });

  it('titles the areas', () => {
    const titles = ['devices', 'businesspartners', 'models', 'systeminfo'].map(
      (path) => child(path).data?.['title'],
    );

    expect(titles).toEqual(['Devices', 'Business Partners', 'Models', 'System Info']);
  });

  it('loads the dashboard and the system info lazily', async () => {
    const dashboard = await (child('dashboard').loadComponent as () => Promise<unknown>)();
    const systemInfo = await (child('systeminfo').loadComponent as () => Promise<unknown>)();

    expect(dashboard).toBe(Dashboard);
    expect(systemInfo).toBe(SystemInfo);
  });

  it('loads the child routes of devices, business partners and models lazily', async () => {
    for (const path of ['devices', 'businesspartners', 'models']) {
      const loaded = (await (child(path).loadChildren as () => Promise<Route[]>)()) as Route[];

      expect(loaded.length).toBeGreaterThan(1);
    }
  });
});
