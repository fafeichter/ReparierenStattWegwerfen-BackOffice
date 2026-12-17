import { Injector, runInInjectionContext } from '@angular/core';
import { NgControl } from '@angular/forms';
import { DeviceSerialNumber } from './device-serial-number.directive';
import { beforeEach, describe, expect, it, vi } from 'vitest';

describe('SerialNumber Directive', () => {
  let directive: DeviceSerialNumber;
  let mockNgControl: { control: { setValue: ReturnType<typeof vi.fn> } };
  let inputElement: HTMLInputElement;

  beforeEach(() => {
    mockNgControl = {
      control: {
        setValue: vi.fn(),
      },
    };

    const injector = Injector.create({
      providers: [{ provide: NgControl, useValue: mockNgControl }],
    });

    directive = runInInjectionContext(injector, () => new DeviceSerialNumber());
    inputElement = document.createElement('input');
  });

  it('should create an instance', () => {
    expect(directive).toBeTruthy();
  });

  it('should sanitize input to uppercase and alphanumeric only', () => {
    inputElement.value = 'abc-123 xyz!';

    // Simulate the input event
    const event = new InputEvent('input', { bubbles: true });
    Object.defineProperty(event, 'target', { value: inputElement, enumerable: true });

    directive.onInputChange(event);

    // Expect the input value to be cleaned and uppercased
    expect(inputElement.value).toBe('ABC123XYZ');

    // Expect the reactive form control value to be updated using Vitest's 'toHaveBeenCalledWith'
    expect(mockNgControl.control.setValue).toHaveBeenCalledWith('ABC123XYZ', { emitEvent: false });
  });

  it('should not update value or trigger control change if already clean and uppercase', () => {
    inputElement.value = 'ABC123XYZ';
    const event = new InputEvent('input', { bubbles: true });
    Object.defineProperty(event, 'target', { value: inputElement, enumerable: true });

    directive.onInputChange(event);

    expect(inputElement.value).toBe('ABC123XYZ');
    expect(mockNgControl.control.setValue).not.toHaveBeenCalled();
  });
});
