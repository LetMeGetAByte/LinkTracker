import { useMemo, useState } from "react";

import { Box, Stack } from "@mui/material";

import DailyClicksCard from "../components/analytics/DailyClicksCard";
import UniqueClicksCard from "../components/analytics/UniqueClicksCard";
import ClicksCard from "../components/analytics/ClicksCard";
import GeoCardCarousel from "../components/analytics/GeoCardCarousel";
import DetailsCard from "../components/analytics/DetailsCard";
import type { DummyTimeData } from "../components/analytics/types/DummyTimeData";
import type { SlugAnalytics } from "../components/analytics/types/SlugAnalytics";
import { aggregateClicks } from "../components/analytics/utils/aggregateClicks";
import { toIsoDate } from "../components/analytics/utils/dates";

const DUMMY_LINKS = [
  { slug: 'summer-promo', url: 'https://example.com/campaigns/summer-promo-2026' },
  { slug: 'docs', url: 'https://docs.example.com/getting-started' },
  { slug: 'launch-video', url: 'https://video.example.com/watch?v=launch-2026' },
  { slug: 'pricing', url: 'https://example.com/pricing?utm_source=newsletter' },
];

// TODO: impl real analytics fetching from API
function generateDummySlugAnalytics(): SlugAnalytics[] {
  const rng = (a: number, b: number) => Math.floor((b - a) * Math.random()) + a;

  // Days with an exact click count, all on the first link, to check wide values
  const spikes = new Map([[45, 998], [60, 950_000]].map(([dayOffset, clicks]) => {
    const date = new Date();
    date.setDate(date.getDate() + dayOffset);
    return [toIsoDate(date), clicks] as const;
  }));

  return DUMMY_LINKS.map(({ slug, url }, linkIndex) => {
    const dd: DummyTimeData[] = [];
    if (linkIndex === 0) {
      for (const [date, clicks] of spikes) {
        for (let i = 0; i < clicks; i++) {
          dd.push({ ip: '203.0.113.1', date });
        }
      }
    }
    for (let i = 0; i < rng(100, 400); i++) {
      const date = new Date();
      const ip = `${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}`;
      date.setDate(date.getDate() + rng(0, 90));
      const isoDate = toIsoDate(date);
      if (spikes.has(isoDate)) continue;

      for (let j = 0; j <= rng(0, 25); j++) {
        dd.push({ ip, date: isoDate });
      }
    }
    return { slug, url, data: dd };
  });
}

export default function AnalyticsPage() {
  const [slugAnalytics] = useState<SlugAnalytics[]>(() => generateDummySlugAnalytics());

  const timeData = useMemo(() => slugAnalytics.flatMap((s) => s.data), [slugAnalytics]);
  const { totalClicks, dailyData, uniqueData } = useMemo(() => aggregateClicks(timeData), [timeData]);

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
          value={totalClicks}
        />
        <DailyClicksCard data={dailyData} />
        <UniqueClicksCard data={uniqueData} />
      </Box>
      <GeoCardCarousel data={timeData} />
      <DetailsCard slugs={slugAnalytics} />
    </Stack>
  );
}
