import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import {
  BusinessPartnerCompanyResponse,
  BusinessPartnerPersonResponse,
  BusinessPartnerSearchControllerService,
} from '@api/businesspartner';
import { fakeResource } from '../../../../testing/fake-resource';
import { BusinessPartners } from './business-partners';

describe('BusinessPartners', () => {
  async function create(page?: object, url = '/businesspartners') {
    const searchResource = vi.fn((_params: () => unknown) => fakeResource(page));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'businesspartners', component: BusinessPartners }]),
        { provide: BusinessPartnerSearchControllerService, useValue: { searchResource } },
      ],
    });

    const harness = await RouterTestingHarness.create();
    const component = await harness.navigateByUrl(url, BusinessPartners);
    await harness.fixture.whenStable();
    const requestParams = () => searchResource.mock.calls[0][0]();
    const currentUrl = () => TestBed.inject(Router).url;

    return { harness, component, requestParams, currentUrl };
  }

  it('starts with the first page with 500 entries and shows it in the url', async () => {
    const { requestParams, currentUrl } = await create();

    expect(requestParams()).toEqual({ page: { page: 0, size: 500 } });
    expect(currentUrl()).toBe('/businesspartners?page=1&size=500');
  });

  it('restores page and page size from the url', async () => {
    const { requestParams, currentUrl } = await create(
      undefined,
      '/businesspartners?page=4&size=10',
    );

    expect(requestParams()).toEqual({ page: { page: 3, size: 10 } });
    expect(currentUrl()).toBe('/businesspartners?page=4&size=10');
  });

  it('requests the page selected in the datagrid', async () => {
    const { harness, component, requestParams, currentUrl } = await create();

    component.refresh({ page: { size: 500, current: 2 } });
    await harness.fixture.whenStable();

    expect(requestParams()).toEqual({ page: { page: 1, size: 500 } });
    expect(currentUrl()).toBe('/businesspartners?page=2&size=500');
  });

  it('goes back to the first page when the page size changes', async () => {
    const { harness, component, requestParams, currentUrl } = await create(
      undefined,
      '/businesspartners?page=2&size=500',
    );

    component.refresh({ page: { size: 10, current: 2 } });
    await harness.fixture.whenStable();

    expect(requestParams()).toEqual({ page: { page: 0, size: 10 } });
    expect(currentUrl()).toBe('/businesspartners?page=1&size=10');
  });

  it('shows companies by name and persons by first and last name', async () => {
    const { harness, component } = await create({
      content: [
        { id: 1, type: BusinessPartnerCompanyResponse.TypeEnum.Company, name: 'Muster GmbH' },
        {
          id: 2,
          type: BusinessPartnerPersonResponse.TypeEnum.Person,
          firstName: 'Max',
          lastName: 'Mustermann',
          scammer: true,
        },
      ],
      page: { totalPages: 1, totalElements: 2 },
    });

    const links = Array.from<HTMLAnchorElement>(
      harness.routeNativeElement!.querySelectorAll('clr-dg-row a'),
    ).map((link) => link.textContent.replace(/\s+/g, ' ').trim());
    expect(links).toEqual(['Muster GmbH', 'Max Mustermann Scammer']);
    expect(component.businessPartners().length).toBe(2);
  });

  it('has no business partners before anything was loaded', async () => {
    const { component } = await create();

    expect(component.businessPartners()).toEqual([]);
  });
});
