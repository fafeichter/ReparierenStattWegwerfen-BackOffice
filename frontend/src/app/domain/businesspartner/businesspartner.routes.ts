import { Routes } from '@angular/router';
import { BusinessPartnerCreate } from './businesspartner-create/businesspartner-create';
import { BusinessPartnerDetail } from './businesspartner-detail/businesspartner-detail';
import { businessPartnerTitle } from './businesspartner-detail/business-partner-title';
import { BusinessPartnerPageTitle } from './businesspartner-detail/title/title';
import { BusinessPartners } from './businesspartners-list/business-partners';

export const BUSINESS_PARTNER_ROUTES: Routes = [
  {
    path: '',
    component: BusinessPartners,
  },
  {
    path: 'create',
    component: BusinessPartnerCreate,
    data: { title: 'Add Business Partner' },
  },
  {
    path: ':businessPartnerId',
    component: BusinessPartnerDetail,
    data: { title: businessPartnerTitle, titleComponent: BusinessPartnerPageTitle },
  },
];
