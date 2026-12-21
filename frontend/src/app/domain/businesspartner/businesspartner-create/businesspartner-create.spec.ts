import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';
import { BusinessPartnerAddressCountryControllerService } from '@api/businesspartner';
import {
  DeviceBusinessPartnerCompanyControllerService,
  DeviceBusinessPartnerPersonControllerService,
} from '@api/device';
import { BehaviorSubject } from 'rxjs';
import { fakeResource } from '../../../../testing/fake-resource';
import { BusinessPartnerCreate, BusinessPartnerType } from './businesspartner-create';

describe('BusinessPartnerCreate', () => {
  let queryParamMap: BehaviorSubject<ReturnType<typeof convertToParamMap>>;
  let fixture: ComponentFixture<BusinessPartnerCreate>;
  let navigate: ReturnType<typeof vi.spyOn>;

  async function render(params: Record<string, string>): Promise<BusinessPartnerCreate> {
    queryParamMap = new BehaviorSubject(convertToParamMap(params));
    await TestBed.configureTestingModule({
      imports: [BusinessPartnerCreate],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            queryParamMap,
            snapshot: { queryParamMap: convertToParamMap(params) },
          },
        },
        {
          provide: BusinessPartnerAddressCountryControllerService,
          useValue: { getAllCountriesResource: () => fakeResource([]) },
        },
        { provide: DeviceBusinessPartnerPersonControllerService, useValue: {} },
        { provide: DeviceBusinessPartnerCompanyControllerService, useValue: {} },
      ],
    }).compileComponents();

    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    fixture = TestBed.createComponent(BusinessPartnerCreate);
    fixture.detectChanges();
    await fixture.whenStable();

    return fixture.componentInstance;
  }

  it('offers person and company', async () => {
    const component = await render({ type: 'Person' });

    expect(component.businessPartnerTypes).toEqual(['Person', 'Company']);
  });

  it('shows the person form for the type Person', async () => {
    const component = await render({ type: 'Person' });

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Person);
    expect(fixture.nativeElement.querySelector('app-person')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('app-company')).toBeNull();
    expect(navigate).not.toHaveBeenCalled();
  });

  it('shows the company form for the type Company', async () => {
    const component = await render({ type: 'Company' });

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Company);
    expect(fixture.nativeElement.querySelector('app-company')).not.toBeNull();
    expect(fixture.nativeElement.querySelector('app-person')).toBeNull();
  });

  it('defaults to Person and writes it to the url when no type is given', async () => {
    const component = await render({});

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Person);
    expect(navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({ queryParams: { type: 'Person' }, replaceUrl: true }),
    );
  });

  it('defaults to Person for an unknown type', async () => {
    const component = await render({ type: 'Robot' });

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Person);
    expect(navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({ queryParams: { type: 'Person' } }),
    );
  });

  it('accepts the type in any case and normalizes it in the url', async () => {
    const component = await render({ type: 'company' });

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Company);
    expect(navigate).toHaveBeenCalledWith(
      [],
      expect.objectContaining({ queryParams: { type: 'Company' } }),
    );
  });

  it('reads the device id from the query parameters', async () => {
    const component = await render({ type: 'Person', deviceId: '7' });

    expect(component.deviceId()).toBe(7);
  });

  it('has no device id without a usable query parameter', async () => {
    expect((await render({ type: 'Person' })).deviceId()).toBeUndefined();
  });

  it('switches the type through the url and keeps the other parameters', async () => {
    const component = await render({ type: 'Person', deviceId: '7' });

    component.selectType(BusinessPartnerType.Company);

    expect(navigate).toHaveBeenCalledWith([], {
      relativeTo: expect.anything(),
      queryParams: { type: 'Company' },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  });

  it('follows changes of the type in the url', async () => {
    const component = await render({ type: 'Person' });

    queryParamMap.next(convertToParamMap({ type: 'Company' }));
    fixture.detectChanges();

    expect(component.selectedBusinessPartnerType()).toBe(BusinessPartnerType.Company);
  });
});
