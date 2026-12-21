import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap } from '@angular/router';
import {
  BusinessPartnerCompanyDetailResponse,
  BusinessPartnerControllerService,
  BusinessPartnerPersonDetailResponse,
} from '@api/businesspartner';
import { firstValueFrom, Observable, of } from 'rxjs';
import { businessPartnerTitle, loadBusinessPartnerDetails } from './business-partner-title';

const COMPANY = BusinessPartnerCompanyDetailResponse.TypeEnum.Company;
const PERSON = BusinessPartnerPersonDetailResponse.TypeEnum.Person;

function route(businessPartnerId: string): ActivatedRouteSnapshot {
  return { paramMap: convertToParamMap({ businessPartnerId }) } as ActivatedRouteSnapshot;
}

describe('business partner title', () => {
  const getBusinessPartnerDetails = vi.fn();

  beforeEach(() => {
    getBusinessPartnerDetails.mockReset();
    TestBed.configureTestingModule({
      providers: [
        { provide: BusinessPartnerControllerService, useValue: { getBusinessPartnerDetails } },
      ],
    });
  });

  function title(snapshot: ActivatedRouteSnapshot): Promise<string> {
    return TestBed.runInInjectionContext(() =>
      firstValueFrom(businessPartnerTitle(snapshot) as Observable<string>),
    );
  }

  it('uses the company name for a company', async () => {
    getBusinessPartnerDetails.mockReturnValue(
      of({
        type: COMPANY,
        name: 'Muster GmbH',
        firstName: 'Erika',
        lastName: 'Musterfrau',
      }),
    );

    expect(await title(route('5'))).toBe('Muster GmbH');
    expect(getBusinessPartnerDetails).toHaveBeenCalledWith(5);
  });

  it('uses first and last name for a person', async () => {
    getBusinessPartnerDetails.mockReturnValue(
      of({ type: PERSON, firstName: 'Max', lastName: 'Mustermann' }),
    );

    expect(await title(route('7'))).toBe('Max Mustermann');
  });

  it('leaves out a missing name part of a person', async () => {
    getBusinessPartnerDetails.mockReturnValue(of({ type: PERSON, firstName: 'Max' }));

    expect(await title(route('7'))).toBe('Max');
  });

  it('loads the details only once per route snapshot', async () => {
    getBusinessPartnerDetails.mockReturnValue(of({ type: PERSON, firstName: 'Max' }));
    const snapshot = route('9');
    const api = TestBed.inject(BusinessPartnerControllerService);

    const first = loadBusinessPartnerDetails(api, snapshot);
    const second = loadBusinessPartnerDetails(api, snapshot);
    await firstValueFrom(first);
    await firstValueFrom(second);
    await title(snapshot);

    expect(first).toBe(second);
    expect(getBusinessPartnerDetails).toHaveBeenCalledTimes(1);
  });

  it('loads the details again for a new snapshot', async () => {
    getBusinessPartnerDetails.mockReturnValue(of({ type: PERSON, firstName: 'Max' }));
    const api = TestBed.inject(BusinessPartnerControllerService);

    await firstValueFrom(loadBusinessPartnerDetails(api, route('9')));
    await firstValueFrom(loadBusinessPartnerDetails(api, route('9')));

    expect(getBusinessPartnerDetails).toHaveBeenCalledTimes(2);
  });
});
