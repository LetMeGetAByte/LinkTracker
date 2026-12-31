// Analytics dates are calendar days in ISO form (YYYY-MM-DD), so they sort as
// plain strings and parse the same way in every locale. All arithmetic is done
// in UTC to keep daylight saving changes from skipping or repeating a day.
const DAY_MS = 24 * 60 * 60 * 1000;

const displayFormat = new Intl.DateTimeFormat(undefined, {
  month: 'long',
  day: 'numeric',
  year: 'numeric',
  timeZone: 'UTC',
});

/** The local calendar day of `date`, as YYYY-MM-DD. */
export function toIsoDate(date: Date): string {
  const utc = Date.UTC(date.getFullYear(), date.getMonth(), date.getDate());
  return new Date(utc).toISOString().slice(0, 10);
}

/** Formats a YYYY-MM-DD day for display in the user's locale. */
export function formatIsoDate(isoDate: string): string {
  return displayFormat.format(Date.parse(isoDate));
}

/** Every day from the earliest to the latest of `isoDates`, including days not in the input. */
export function fillDateRange(isoDates: Iterable<string>): string[] {
  const sorted = Array.from(isoDates).sort();
  if (sorted.length === 0) return [];

  const last = Date.parse(sorted[sorted.length - 1]);
  const days: string[] = [];
  for (let t = Date.parse(sorted[0]); t <= last; t += DAY_MS) {
    days.push(new Date(t).toISOString().slice(0, 10));
  }
  return days;
}
