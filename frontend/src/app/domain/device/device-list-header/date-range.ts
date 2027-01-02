import { formatDate } from '@angular/common';

export function formatDateRange(dates: (string | undefined)[], locale: string): string {
  const sortedDates = dates.filter((date) => date !== undefined).sort();
  const first = sortedDates.at(0);
  const last = sortedDates.at(-1);

  if (!first || !last) {
    return '';
  }

  const formattedDates = [first, last].map((date) => formatDate(date, 'dd.MM.yyyy', locale));

  return [...new Set(formattedDates)].join(' – ');
}
