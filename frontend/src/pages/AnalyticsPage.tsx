import { useMemo, useState } from "react";

import { Box, Stack } from "@mui/material";

import DailyClicksCard from "../components/analytics/DailyClicksCard";
import UniqueClicksCard from "../components/analytics/UniqueClicksCard";
import ClicksCard from "../components/analytics/ClicksCard";
import GeoCardCarousel from "../components/analytics/GeoCardCarousel";
import DetailsCard from "../components/analytics/DetailsCard";
import type { DataPoint } from "../components/analytics/types/DataPoint";
import type { DummyTimeData } from "../components/analytics/types/DummyTimeData";
import type { SlugAnalytics } from "../components/analytics/types/SlugAnalytics";

const dateFormatter = (value: Date) =>
  value.toLocaleDateString(undefined, {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  });

const DUMMY_LINKS = [
  { slug: 'summer-promo', url: 'https://example.com/campaigns/summer-promo-2026' },
  { slug: 'docs', url: 'https://docs.example.com/getting-started' },
  { slug: 'launch-video', url: 'https://video.example.com/watch?v=launch-2026' },
  { slug: 'pricing', url: 'https://example.com/pricing?utm_source=newsletter' },
];

// TODO: impl real analytics fetching from API
function generateDummySlugAnalytics(): SlugAnalytics[] {
  const rng = (a: number, b: number) => Math.floor((b - a) * Math.random()) + a;

  return DUMMY_LINKS.map(({ slug, url }) => {
    const dd: DummyTimeData[] = [];
    for (let i = 0; i < rng(100, 400); i++) {
      const date = new Date();
      const ip = `${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}`;
      date.setDate(date.getDate() + rng(0, 90));
      const fDateStr = dateFormatter(date);

      for (let j = 0; j <= rng(0, 25); j++) {
        dd.push({ ip, date: fDateStr });
      }
    }
    return { slug, url, data: dd };
  });
}

export default function AnalyticsPage() {
  const [slugAnalytics] = useState<SlugAnalytics[]>(() => generateDummySlugAnalytics());

  const { timeData, data, uniqueData } = useMemo(() => {
    const dd = slugAnalytics.flatMap((s) => s.data);

    const eventsByDate = new Map<string, string[]>();
    for (const o of dd) {
      const ips = eventsByDate.get(o.date);
      if (ips) {
        ips.push(o.ip);
      } else {
        eventsByDate.set(o.date, [o.ip]);
      }
    }

    const sortedDates = Array.from(eventsByDate.keys()).sort(
      (a, b) => Date.parse(a) - Date.parse(b),
    );

    const daily: DataPoint[] = [];
    const unique: DataPoint[] = [];
    const seen = new Set<string>();

    for (const date of sortedDates) {
      const ips = eventsByDate.get(date) ?? [];
      daily.push([date, ips.length]);

      let newUniqueCount = 0;
      for (const ip of ips) {
        if (!seen.has(ip)) {
          seen.add(ip);
          newUniqueCount++;
        }
      }
      unique.push([date, newUniqueCount]);
    }

    return {
      timeData: dd,
      data: daily,
      uniqueData: unique,
    };
  }, [slugAnalytics]);

  return (
    <Stack spacing={2} sx={{ width: '100%' }}>
      <Box
        sx={{
          display: 'grid',
          gap: 1,
          gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))',
        }}
      >
        <ClicksCard
          label="Total Clicks"
          value={data.reduce((a, dp) => a + dp[1], 0)}
        />
        <DailyClicksCard data={data} />
        <UniqueClicksCard data={uniqueData} />
      </Box>
      <GeoCardCarousel data={timeData} />
      <DetailsCard slugs={slugAnalytics} />
    </Stack>
  );
}
