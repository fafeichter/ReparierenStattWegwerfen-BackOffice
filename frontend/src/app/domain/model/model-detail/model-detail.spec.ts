import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap } from '@angular/router';
import { ModelControllerService } from '@api/model';
import { firstValueFrom, Observable, of } from 'rxjs';
import { fakeResource } from '../../../../testing/fake-resource';
import { ModelDetail, modelTitle } from './model-detail';

const GB = (id: number, size: number) => ({ id, size, unit: 'GB' });
const TB = (id: number, size: number) => ({ id, size, unit: 'TB' });
const PRO = { id: 1, name: 'Pro' };
const MAX = { id: 2, name: 'Max' };

function silicon(id: number, name: string, variant: object, memory: object[], storage: object[]) {
  return { id, name, variant, memoryOptions: memory, storageOptions: storage };
}

describe('ModelDetail', () => {
  function create(model: unknown, modelId: unknown = '3') {
    TestBed.configureTestingModule({
      providers: [
        {
          provide: ModelControllerService,
          useValue: { getModelDetailsResource: vi.fn(() => fakeResource(model)) },
        },
      ],
    });
    TestBed.overrideComponent(ModelDetail, { set: { template: '', imports: [] } });
    const fixture = TestBed.createComponent(ModelDetail);
    fixture.componentRef.setInput('modelId', modelId);
    fixture.detectChanges();

    return fixture.componentInstance;
  }

  it('reads the model id as number', () => {
    expect(create(undefined, '3').modelId()).toBe(3);
  });

  it('lists the cards of the page', () => {
    const labels = create(undefined).navItems.map((item) => item.label);

    expect(labels).toEqual(['Model', 'Hardware', 'Features']);
  });

  it('has no options while the model is not loaded', () => {
    const component = create(undefined);

    expect(component['model']()).toBeUndefined();
    expect(component['siliconGroups']()).toEqual([]);
    expect(component['memoryOptions']()).toEqual([]);
  });

  it('groups the chips by variant in their order of arrival', () => {
    const component = create({
      siliconOptions: [
        silicon(1, 'M3 Pro', PRO, [], []),
        silicon(2, 'M3 Max', MAX, [], []),
        silicon(3, 'M4 Pro', PRO, [], []),
      ],
    });

    const groups = component['siliconGroups']() as { variant: object; chips: { name: string }[] }[];
    expect(groups.map((group) => group.variant)).toEqual([PRO, MAX]);
    expect(groups[0].chips.map((chip) => chip.name)).toEqual(['M3 Pro', 'M4 Pro']);
  });

  it('marks a size offered by every chip', () => {
    const component = create({
      siliconOptions: [
        silicon(1, 'M3 Pro', PRO, [GB(1, 16)], []),
        silicon(2, 'M3 Max', MAX, [GB(1, 16)], []),
      ],
    });

    expect(component['memoryOptions']()).toEqual([
      { id: 1, label: '16 GB', onAllChips: true, availableOn: ['Pro', 'Max'] },
    ]);
  });

  it('names the single chips when a variant only partly offers a size', () => {
    const component = create({
      siliconOptions: [
        silicon(1, 'M3 Pro', PRO, [GB(1, 16)], []),
        silicon(3, 'M4 Pro', PRO, [], []),
        silicon(2, 'M3 Max', MAX, [GB(1, 16)], []),
      ],
    });

    expect(component['memoryOptions']()).toEqual([
      { id: 1, label: '16 GB', onAllChips: false, availableOn: ['M3 Pro', 'Max'] },
    ]);
  });

  it('sorts the sizes with terabytes after gigabytes', () => {
    const component = create({
      siliconOptions: [silicon(1, 'M3 Pro', PRO, [], [TB(3, 1), GB(2, 512), GB(1, 256), TB(4, 2)])],
    });

    const labels = (component['storageOptions']() as { label: string }[]).map(
      (option) => option.label,
    );
    expect(labels).toEqual(['256 GB', '512 GB', '1 TB', '2 TB']);
  });
});

describe('modelTitle', () => {
  it('combines model number and name', async () => {
    const getModelDetails = vi.fn(() => of({ modelNumber: 'A2918', name: 'MacBook Pro' }));
    TestBed.configureTestingModule({
      providers: [{ provide: ModelControllerService, useValue: { getModelDetails } }],
    });
    const route = { paramMap: convertToParamMap({ modelId: '5' }) } as ActivatedRouteSnapshot;

    const title = await TestBed.runInInjectionContext(() =>
      firstValueFrom(modelTitle(route) as Observable<string>),
    );

    expect(getModelDetails).toHaveBeenCalledWith(5);
    expect(title).toBe('A2918 | MacBook Pro');
  });
});
