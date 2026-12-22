import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, Router } from '@angular/router';
import { BusinessPartnerDetail } from './businesspartner-detail';

describe('BusinessPartnerDetail', () => {
  const navigate = vi.fn();

  function create(params: Record<string, string>, query: Record<string, string>) {
    navigate.mockReset();
    TestBed.configureTestingModule({
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: convertToParamMap(params),
              queryParamMap: convertToParamMap(query),
            },
          },
        },
        { provide: Router, useValue: { navigate } },
      ],
    });
    TestBed.overrideComponent(BusinessPartnerDetail, { set: { template: '', imports: [] } });

    return TestBed.createComponent(BusinessPartnerDetail).componentInstance;
  }

  it('reads the business partner id from the route', () => {
    expect(create({ businessPartnerId: '12' }, {}).businessPartnerId()).toBe(12);
  });

  it('lists the cards of the page', () => {
    const labels = create({ businessPartnerId: '12' }, {}).navItems.map((item) => item.label);

    expect(labels).toEqual(['Contact', 'Devices', 'Activity']);
  });

  it('has no device to go back to by default', () => {
    expect(create({ businessPartnerId: '12' }, {}).deviceId()).toBeUndefined();
  });

  it('goes back to the device it was opened from', () => {
    const component = create({ businessPartnerId: '12' }, { deviceId: '7' });

    component.goBack();

    expect(navigate).toHaveBeenCalledWith(['/devices', 7]);
  });
});
