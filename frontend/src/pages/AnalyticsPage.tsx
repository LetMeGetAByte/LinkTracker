import { useEffect, useState } from "react";

import { Stack } from "@mui/material";

import DailyClicksCard from "../components/analytics/DailyClicksCard";
import UniqueClicksCard from "../components/analytics/UniqueClicksCard";
import ClicksCard from "../components/analytics/ClicksCard";
import type { DataPoint } from "../components/analytics/SparkLineCard";

const dateFormatter = (value: Date) =>
  value.toLocaleDateString(undefined, {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  });

export default function AnalyticsPage() {
  const [data, setData] = useState<DataPoint[]>([]);
  const [uniqueData, setUniqueData] = useState<DataPoint[]>([]);

  // TODO: impl real analytics fetching from API
  useEffect(() => {
    interface DummyData {
      ip: string,
      timestamp: number
    }

    const rng = (a: number, b: number) => Math.floor((b - a) * Math.random()) + a;

    const dd: DummyData[] = [];
    for (let i = 0; i < rng(0, 10000); i++) {
      const date = new Date();
      const ip = `${rng(0,255)}.${rng(0,255)}.${rng(0,255)}.${rng(0,255)}`;
      date.setDate(date.getDate() + rng(0, 90));

      for (let j = 0; j <= rng(0, 25); j++) {
        dd.push({ ip, timestamp: date.getTime()});
      }
    }

    console.log(dd);

    // Map obj to data wanted by the analytics comps

    // reduce {ip, ts} -> {ts, ts count}
    const dr = dd.reduce<Record<string, number>>(
      (acc, o) => {
        const date = new Date(o.timestamp);
        const fDateStr = dateFormatter(date);
        const c = acc[fDateStr] ?? 0;
        acc[fDateStr] = c + 1;

        return acc;
      },
      {}
    );

    // reduce {ip, ts} -> {ts, ts count}
    // count + 1 IFF !(ip in seen)
    const seen = new Set<string>();
    const udr = dd.reduce<Record<string, number>>(
      (acc, o) => {
        const date = new Date(o.timestamp);
        const fDateStr = dateFormatter(date);
        const c = acc[fDateStr] ?? 0;
        
        if (!seen.has(o.ip)) {
          acc[fDateStr] = c + 1;
        }

        seen.add(o.ip);

        return acc;
      },
      {}
    );

    setData(Object.entries(dr));
    setUniqueData(Object.entries(udr));
  }, []);

  return (
    <>
      <Stack
        spacing={1}
        direction={'row'}
        useFlexGap
        sx={{
          flexWrap: 'wrap',
          alignItems: 'stretch'
        }}
      >
        <ClicksCard
          label='Total Clicks'
          value={data.reduce((a, dp) => a + dp[1], 0)}
        />
        <DailyClicksCard data={data}/>
        <UniqueClicksCard data={uniqueData}/>
      </Stack>
    </>
  )
}
