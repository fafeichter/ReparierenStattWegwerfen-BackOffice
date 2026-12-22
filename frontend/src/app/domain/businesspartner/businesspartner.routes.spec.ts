import { BusinessPartnerCreate } from './businesspartner-create/businesspartner-create';
import { BusinessPartnerDetail } from './businesspartner-detail/businesspartner-detail';
import { BusinessPartners } from './businesspartners-list/business-partners';
import { BUSINESS_PARTNER_ROUTES } from './businesspartner.routes';

describe('BUSINESS_PARTNER_ROUTES', () => {
  const route = (path: string) => BUSINESS_PARTNER_ROUTES.find((entry) => entry.path === path);

  it('lists the business partners at the root', () => {
    expect(route('')?.component).toBe(BusinessPartners);
  });

  it('declares the create page before the detail page', () => {
    const paths = BUSINESS_PARTNER_ROUTES.map((entry) => entry.path);

    expect(route('create')?.component).toBe(BusinessPartnerCreate);
    expect(route('create')?.data?.['title']).toBe('Add Business Partner');
    expect(paths.indexOf('create')).toBeLessThan(paths.indexOf(':businessPartnerId'));
  });

  it('shows the detail page with a dynamic title', () => {
    expect(route(':businessPartnerId')?.component).toBe(BusinessPartnerDetail);
    expect(typeof route(':businessPartnerId')?.data?.['title']).toBe('function');
  });
});
