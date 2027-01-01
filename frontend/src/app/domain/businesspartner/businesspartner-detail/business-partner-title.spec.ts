import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap } from '@angular/router';
import {
  BusinessPartnerCompanyDetailResponse,
  BusinessPartnerControllerService,
  BusinessPartnerPersonDetailResponse,
} from '@api/businesspartner';
import { firstValueFrom, Observable, of } from 'rxjs';
import { FakeStompService } from '../../../../testing/fake-stomp-service';
import { StompService } from '../../../websocket/stomp-service';
import { businessPartnerTitle, loadBusinessPartnerDetails } from './business-partner-title';

const COMPANY = BusinessPartnerCompanyDetailResponse.TypeEnum.Company;
const PERSON = BusinessPartnerPersonDetailResponse.TypeEnum.Person;

function route(businessPartnerId: string): ActivatedRouteSnapshot {
  return { paramMap: convertToParamMap({ businessPartnerId }) } as ActivatedRouteSnapshot;
}

describe('business partner title', () => {
  const getBusinessPartnerDetails = vi.fn();
  let stomp: FakeStompService;

  beforeEach(() => {
    getBusinessPartnerDetails.mockReset();
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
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

  function titles(snapshot: ActivatedRouteSnapshot): string[] {
    const values: string[] = [];
    TestBed.runInInjectionContext(() =>
      (businessPartnerTitle(snapshot) as Observable<string>).subscribe((value) =>
        values.push(value),
      ),
    );

    return values;
  }

  it('takes over the new name of a person from the websocket', () => {
    getBusinessPartnerDetails.mockReturnValue(
      of({ type: PERSON, firstName: 'Max', lastName: 'Mustermann' }),
    );
    const values = titles(route('7'));

    stomp.emit('/topic/businesspartner/8/name', { firstName: 'Other', lastName: 'Partner' });
    stomp.emit('/topic/businesspartner/7/name', { firstName: 'Erika', lastName: 'Musterfrau' });
    stomp.emit('/topic/businesspartner/7/name', { firstName: 'Erika' });

    expect(values).toEqual(['Max Mustermann', 'Erika Musterfrau', 'Erika']);
  });

  it('keeps the company name when the contact person changes', () => {
    getBusinessPartnerDetails.mockReturnValue(of({ type: COMPANY, name: 'Muster GmbH' }));
    const values = titles(route('5'));

    stomp.emit('/topic/businesspartner/5/name', { firstName: 'Erika', lastName: 'Musterfrau' });

    expect(values.at(-1)).toBe('Muster GmbH');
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
