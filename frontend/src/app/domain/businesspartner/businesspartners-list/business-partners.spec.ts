import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import {
  BusinessPartnerCompanyResponse,
  BusinessPartnerPersonResponse,
  BusinessPartnerSearchControllerService,
} from '@api/businesspartner';
import { fakeResource } from '../../../../testing/fake-resource';
import { BusinessPartners } from './business-partners';

describe('BusinessPartners', () => {
  function create(page?: object) {
    const searchResource = vi.fn((_params: () => unknown) => fakeResource(page));
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: BusinessPartnerSearchControllerService, useValue: { searchResource } },
      ],
    });

    const fixture = TestBed.createComponent(BusinessPartners);
    fixture.detectChanges();
    const requestParams = () => searchResource.mock.calls[0][0]();

    return { fixture, component: fixture.componentInstance, requestParams };
  }

  it('requests the first page with 500 entries', () => {
    expect(create().requestParams()).toEqual({ page: { page: 0, size: 500 } });
  });

  it('requests the page selected in the datagrid', () => {
    const { component, requestParams } = create();

    component.refresh({ page: { size: 500, current: 2 } });

    expect(requestParams()).toEqual({ page: { page: 1, size: 500 } });
  });

  it('goes back to the first page when the page size changes', () => {
    const { component, requestParams } = create();
    component.refresh({ page: { size: 500, current: 2 } });

    component.refresh({ page: { size: 10, current: 2 } });

    expect(requestParams()).toEqual({ page: { page: 0, size: 10 } });
  });

  it('shows companies by name and persons by first and last name', () => {
    const { fixture, component } = create({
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
      fixture.nativeElement.querySelectorAll('clr-dg-row a'),
    ).map((link) => link.textContent.replace(/\s+/g, ' ').trim());
    expect(links).toEqual(['Muster GmbH', 'Max Mustermann Scammer']);
    expect(component.businessPartners().length).toBe(2);
  });

  it('has no business partners before anything was loaded', () => {
    expect(create(undefined).component.businessPartners()).toEqual([]);
  });
});
