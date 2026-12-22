import { TestBed } from '@angular/core/testing';
import { BusinessPartnerActivityControllerService } from '@api/businesspartner';
import { NAV_ITEM } from '../../../../../testing/card';
import { fakeResource } from '../../../../../testing/fake-resource';
import { FakeStompService } from '../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../websocket/stomp-service';
import { Activity } from './activity';

function activity(id: number, action: string) {
  return {
    businessPartnerActivityId: id,
    action,
    value: `Value ${id}`,
    actor: 'Fabian',
    date: '2026-12-01T10:00:00Z',
  };
}

describe('Activity of a business partner', () => {
  let stomp: FakeStompService;

  function create(activities: unknown[]) {
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: BusinessPartnerActivityControllerService,
          useValue: { getActivitiesResource: vi.fn(() => fakeResource(activities)) },
        },
      ],
    });
    const fixture = TestBed.createComponent(Activity);
    fixture.componentRef.setInput('businessPartnerId', 4);
    fixture.componentRef.setInput('navItem', NAV_ITEM);
    fixture.detectChanges();

    return fixture;
  }

  function actions(fixture: ReturnType<typeof create>): string[] {
    const cells = fixture.nativeElement.querySelectorAll('tbody tr td:first-child');

    return Array.from(cells as NodeListOf<HTMLElement>).map((cell) => cell.textContent!.trim());
  }

  it('lists the loaded activities', () => {
    const fixture = create([activity(1, 'Created'), activity(2, 'Address changed')]);

    expect(actions(fixture)).toEqual(['Created', 'Address changed']);
  });

  it('puts an activity pushed through the websocket first', () => {
    const fixture = create([activity(1, 'Created')]);

    stomp.emit('/topic/businesspartner/4/activities', activity(2, 'Marked as scammer'));
    fixture.detectChanges();

    expect(actions(fixture)).toEqual(['Marked as scammer', 'Created']);
  });

  it('collapses the rows above ten until expanded', () => {
    const many = Array.from({ length: 12 }, (_, index) =>
      activity(index + 1, `Action ${index + 1}`),
    );
    const fixture = create(many);
    const toggle = fixture.nativeElement.querySelector('.toggle-rows') as HTMLButtonElement;

    expect(actions(fixture)).toHaveLength(10);
    expect(toggle.textContent).toContain('Show 2 more');

    toggle.click();
    fixture.detectChanges();

    expect(actions(fixture)).toHaveLength(12);
    expect(toggle.textContent).toContain('Show less');
  });
});
