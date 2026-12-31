import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeviceStatusControllerService } from '@api/device';
import { of } from 'rxjs';
import { FakeStompService } from '../../../../../../testing/fake-stomp-service';
import { StompService } from '../../../../../websocket/stomp-service';
import { Status } from './status';

describe('Status', () => {
  const getAllNonSystemStatus = vi.fn();
  const updateStatus = vi.fn();
  let fixture: ComponentFixture<Status>;
  let component: Status;
  let stomp: FakeStompService;

  beforeEach(() => {
    getAllNonSystemStatus.mockReset().mockReturnValue(of([{ id: 3, name: 'In repair' }]));
    updateStatus.mockReset().mockReturnValue(of(undefined));
    stomp = new FakeStompService();
    TestBed.configureTestingModule({
      providers: [
        { provide: StompService, useValue: stomp },
        {
          provide: DeviceStatusControllerService,
          useValue: { getAllNonSystemStatus, updateStatus },
        },
      ],
    });

    fixture = TestBed.createComponent(Status);
    fixture.componentRef.setInput('deviceId', 7);
    fixture.componentRef.setInput('status', { id: 3, name: 'In repair' });
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('shows the status pushed over the websocket and passes it to the parent', () => {
    const passed: unknown[] = [];
    component.status.subscribe((status) => passed.push(status));

    stomp.emit('/topic/devices/7/status', { id: 8, name: 'Archived' });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Archived');
    expect(passed).toEqual([{ id: 8, name: 'Archived' }]);
  });

  it('loads the selectable states when editing starts', () => {
    component.activateStatusEditMode();

    expect(component.statusEditModeActive()).toBe(true);
    expect(component.statusForm.value).toEqual({ newStatusId: 3 });
    expect(component.deviceStatus()).toEqual([{ id: 3, name: 'In repair' }]);
  });

  it('requires a status', () => {
    component.statusForm.controls.newStatusId.setValue(null);

    expect(component.statusForm.valid).toBe(false);
  });

  it('saves the selected status', () => {
    component.activateStatusEditMode();
    component.statusForm.setValue({ newStatusId: '4' as unknown as number });

    component.changeStatus();

    expect(updateStatus).toHaveBeenCalledWith(7, { statusId: 4 });
    expect(component.statusEditModeActive()).toBe(false);
  });

  it('switches to the selling mode for the status sold', () => {
    component.statusSelected({ target: { value: '6' } } as unknown as Event);
    expect(component.statusSellingModeActive()).toBe(true);

    component.statusSelected({ target: { value: '3' } } as unknown as Event);
    expect(component.statusSellingModeActive()).toBe(false);
  });
});
