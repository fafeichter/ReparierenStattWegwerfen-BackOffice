import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, convertToParamMap } from '@angular/router';
import { BusinessPartnerControllerService } from '@api/businesspartner';
import { textOf } from '../../../../../testing/card';
import { FakeStompService } from '../../../../../testing/fake-stomp-service';
import { writableResource } from '../../../../../testing/writable-resource';
import { StompService } from '../../../../websocket/stomp-service';
import { BusinessPartnerPageTitle } from './title';

const PERSON = { type: 'PERSON', id: 4, firstName: 'Erika', lastName: 'Musterfrau' };
const COMPANY = { ...PERSON, type: 'COMPANY', name: 'Muster GmbH' };

describe('BusinessPartnerPageTitle', () => {
  let stomp: FakeStompService;

  function create(partner: Record<string, unknown>) {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: BusinessPartnerControllerService,
          useValue: { getBusinessPartnerDetailsResource: () => writableResource(partner) },
        },
      ],
    });
    const fixture = TestBed.createComponent(BusinessPartnerPageTitle);
    fixture.componentRef.setInput('route', {
      paramMap: convertToParamMap({ businessPartnerId: '4' }),
    } as ActivatedRouteSnapshot);
    fixture.detectChanges();

    return fixture;
  }

  it('shows the new name of a person from the websocket', () => {
    const fixture = create(PERSON);
    expect(textOf(fixture)).toContain('Erika Musterfrau');

    stomp.emit('/topic/businesspartner/4/name', { firstName: 'Max', lastName: 'Mustermann' });
    fixture.detectChanges();

    expect(textOf(fixture)).toContain('Max Mustermann');
  });

  it('keeps the company name when the contact person changes', () => {
    const fixture = create(COMPANY);

    stomp.emit('/topic/businesspartner/4/name', { firstName: 'Max', lastName: 'Mustermann' });
    fixture.detectChanges();

    expect(textOf(fixture)).toContain('Muster GmbH');
    expect(textOf(fixture)).not.toContain('Mustermann');
  });
});
