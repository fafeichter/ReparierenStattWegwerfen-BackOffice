import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';
import { ModelControllerService } from '@api/model';
import { BehaviorSubject } from 'rxjs';
import { fakeResource } from '../../../../testing/fake-resource';
import { Models, ModelTab } from './models';

describe('Models', () => {
  function create(queryParams: Record<string, string>) {
    const params = new BehaviorSubject(queryParams);
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: ActivatedRoute, useValue: { queryParams: params } },
        {
          provide: ModelControllerService,
          useValue: {
            getAllMacBooksResource: () => fakeResource([]),
            getAllIPadsResource: () => fakeResource([]),
          },
        },
      ],
    });

    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(Models);
    fixture.detectChanges();

    return { fixture, component: fixture.componentInstance, navigate, params };
  }

  it('shows the MacBook tab for the type macbook', () => {
    expect(create({ type: 'macbook' }).component.activeTab()).toBe(ModelTab.MacBook);
  });

  it('shows the tab of the type query parameter in any case', () => {
    expect(create({ type: 'IPad' }).component.activeTab()).toBe(ModelTab.IPad);
  });

  it('follows the type query parameter', () => {
    const { component, params } = create({ type: 'macbook' });

    params.next({ type: 'ipad' });

    expect(component.activeTab()).toBe(ModelTab.IPad);
  });

  it('writes the selected tab to the url and keeps the other parameters', () => {
    const { component, navigate } = create({});

    component.selectTab(ModelTab.IPad);

    expect(navigate).toHaveBeenCalledWith([], {
      relativeTo: expect.anything(),
      queryParams: { type: 'ipad' },
      queryParamsHandling: 'merge',
    });
  });
});
