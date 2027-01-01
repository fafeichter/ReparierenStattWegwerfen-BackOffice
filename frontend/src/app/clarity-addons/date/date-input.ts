import { AbstractControl, ValidationErrors } from '@angular/forms';

export function toIsoDate(date: string): string {
  if (/^\d{4}-\d{2}-\d{2}$/.test(date)) {
    return date;
  }

  const [day, month = '', year = ''] = date.split(/[./]/);

  return `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`;
}

export function notInFuture(control: AbstractControl<string | null>): ValidationErrors | null {
  const today = toIsoDate(new Date().toLocaleDateString('de-AT'));

  return control.value && toIsoDate(control.value) > today ? { max: true } : null;
}
