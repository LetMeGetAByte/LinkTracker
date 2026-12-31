import type { DataPoint } from '../types/DataPoint';
import type { DummyTimeData } from '../types/DummyTimeData';
import { fillDateRange } from './dates';

export interface ClickTotals {
  totalClicks: number;
  /** Clicks per day, with 0 for days that had none. */
  dailyData: DataPoint[];
  /** IPs seen for the first time on each day, so a returning IP is counted once. */
  uniqueData: DataPoint[];
}

export function aggregateClicks(events: DummyTimeData[]): ClickTotals {
  const ipsByDate = new Map<string, string[]>();
  for (const { date, ip } of events) {
    const ips = ipsByDate.get(date);
    if (ips) {
      ips.push(ip);
    } else {
      ipsByDate.set(date, [ip]);
    }
  }

  const dailyData: DataPoint[] = [];
  const uniqueData: DataPoint[] = [];
  const seen = new Set<string>();

  for (const date of fillDateRange(ipsByDate.keys())) {
    const ips = ipsByDate.get(date) ?? [];
    dailyData.push([date, ips.length]);

    const seenBefore = seen.size;
    for (const ip of ips) seen.add(ip);
    uniqueData.push([date, seen.size - seenBefore]);
  }

  return { totalClicks: events.length, dailyData, uniqueData };
}
