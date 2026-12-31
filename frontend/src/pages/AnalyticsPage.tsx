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

  return DUMMY_LINKS.map(({ slug, url }) => {
    const dd: DummyTimeData[] = [];
    for (let i = 0; i < rng(100, 400); i++) {
      const date = new Date();
      const ip = `${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}.${rng(0, 255)}`;
      date.setDate(date.getDate() + rng(0, 90));
      const isoDate = toIsoDate(date);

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
