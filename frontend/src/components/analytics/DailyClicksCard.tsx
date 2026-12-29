import { useEffect, useState } from 'react';

import { Card } from '@mui/material';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import type { SparkLineChartProps } from '@mui/x-charts/SparkLineChart';
import { SparkLineChart } from '@mui/x-charts/SparkLineChart';
import { lineClasses } from '@mui/x-charts/LineChart';
import { chartsAxisHighlightClasses } from '@mui/x-charts/ChartsAxisHighlight';

import AdsClickIcon from '@mui/icons-material/AdsClick';

interface DataPoint {date: string, clicks: number};

const dateFormatter = (value: Date) =>
  value.toLocaleDateString(undefined, {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  });

const genSettings = (data: DataPoint[]) => {
  const clicks = data.map((item) => item.clicks);
  const dates = data.map((item) => item.date);
  
  return {
  data: clicks,
  baseline: 'min',
  margin: { bottom: 0, top: 5, left: 4, right: 0 },
  xAxis: { id: 'date-axis', data: dates },
  yAxis: {
    domainLimit: (_, maxValue) => ({
      min: -maxValue / 6, //  Hack to add 5px bellow 0 like npm.
      max: maxValue,
    }),
  },
  sx: {
    [`& .${lineClasses.area}`]: { opacity: 0.2 },
    [`& .${lineClasses.line}`]: { strokeWidth: 3 },
    [`& .${chartsAxisHighlightClasses.root}`]: {
      stroke: 'rgb(137, 86, 255)',
      strokeDasharray: 'none',
      strokeWidth: 2,
    },
  },
  slotProps: {
    lineHighlight: { r: 4 }, // Reduce the radius of the axis highlight.
  },
  clipAreaOffset: { top: 2, bottom: 2 },
  axisHighlight: { x: 'line' },
} as SparkLineChartProps};

export default function DailyClicksCard() {
  const [dateIndex, setDateIndex] = useState<null | number>(null);
  const [data, setData] = useState<DataPoint[]>([]);
  const [settings, setSettings] = useState<SparkLineChartProps>(genSettings(data));

  useEffect(() => {
    const d: DataPoint[] = [];
    for (let i = 0; i < 30; i++) {
      const date = new Date();
      const clicks = Math.floor(Math.random() * 100);

      date.setDate(date.getDate() + i);

      d.push({date: dateFormatter(date), clicks: clicks});

    }
    setData(d);
    setSettings(genSettings(d));
  }, []);

  return (
    <Card
      onKeyDown={(event) => {
        switch (event.key) {
          case 'ArrowLeft':
            setDateIndex((p) =>
              p === null ? data.length - 1 : (data.length + p - 1) % data.length,
            );
            break;
          case 'ArrowRight':
            setDateIndex((p) => (p === null ? 0 : (p + 1) % data.length));
            break;
          default:
        }
      }}
      onFocus={() => {
        setDateIndex((p) => (p === null ? 0 : p));
      }}
      role="button"
      aria-label="Showing daily clicks"
      tabIndex={0}
      sx={{
        boxSizing: 'border-box',
        p: 1,
        height: '100%',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
      }}
    >
      <Stack direction="column" sx={{ width: 300 }}>
        <Typography
          sx={{
            fontWeight: 500,
            fontSize: '0.9rem',
            pt: 1,
          }}
        >
          <AdsClickIcon
            width="8px"
            height="12px"
            style={{ marginRight: 8 }}
          />
          {dateIndex === null ? 'Daily Clicks' : data[dateIndex]?.date}
        </Typography>
        <Stack
          direction="row"
          sx={{
            justifyContent: 'space-between',
            alignItems: 'flex-end',
            borderBottom: 'solid 2px rgba(137, 86, 255, 0.2)',
          }}
        >
          <Typography sx={{ fontSize: '1.25rem', fontWeight: 500 }}>
            {data[dateIndex ?? data.length - 1]?.clicks}
          </Typography>

          <SparkLineChart
            height={40}
            width={195}
            area
            showHighlight
            color="rgb(137, 86, 255)"
            onHighlightedAxisChange={(axisItems) => {
              setDateIndex(axisItems[0]?.dataIndex ?? null);
            }}
            highlightedAxis={
              dateIndex === null
                ? []
                : [{ axisId: 'date-axis', dataIndex: dateIndex }]
            }
            {...settings}
          />
        </Stack>
      </Stack>
    </Card>
  );
}