import { useEffect, useState } from 'react';

import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import { Card, CircularProgress, type SvgIconTypeMap } from '@mui/material';
import type { OverridableComponent } from '@mui/material/OverridableComponent';

import type { SparkLineChartProps } from '@mui/x-charts/SparkLineChart';
import { SparkLineChart } from '@mui/x-charts/SparkLineChart';
import { lineClasses } from '@mui/x-charts/LineChart';
import { chartsAxisHighlightClasses } from '@mui/x-charts/ChartsAxisHighlight';

export type DataPoint = [string, number];

export interface SparkLineCardProps {
    data: DataPoint[],
    label: string,
    Icon?: OverridableComponent<SvgIconTypeMap<{}, "svg">> & {muiName: string}
}

function genSettings({ data }: Omit<SparkLineCardProps, "label" | "Icon">) {
  const x = data.map((item) => item[0]);
  const y = data.map((item) => item[1]);
  
  return {
    data: y,
    baseline: 'min',
    margin: { bottom: 0, top: 5, left: 4, right: 0 },
    xAxis: { id: 'x-axis', data: x },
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
    axisHighlight: { x: 'line' }
} as SparkLineChartProps};

export default function DailyClicksCard({ data, label, Icon }: SparkLineCardProps) {
  const [xIndex, setXIndex] = useState<null | number>(null);
  const [settings, setSettings] = useState<SparkLineChartProps>(genSettings({ data }));

  useEffect(() => {
    setSettings(genSettings({ data }));
  }, [data]);

  return (
    <Card
      onKeyDown={(event) => {
        switch (event.key) {
          case 'ArrowLeft':
            setXIndex((p) =>
              p === null ? data.length - 1 : (data.length + p - 1) % data.length,
            );
            break;
          case 'ArrowRight':
            setXIndex((p) => (p === null ? 0 : (p + 1) % data.length));
            break;
          default:
        }
      }}
      onFocus={() => {
        setXIndex((p) => (p === null ? 0 : p));
      }}
      role="button"
      aria-label={`Showing ${label}`}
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
          {
            Icon &&
              <Icon width="8px"
                height="12px"
                style={{ marginRight: 8 }}
              />
          }
          {xIndex === null ? label : `${data[xIndex]?.[0]}`}
        </Typography>
        <Stack
          direction="row"
          sx={{
            justifyContent: 'space-between',
            alignItems: 'flex-end',
            borderBottom: 'solid 2px rgba(137, 86, 255, 0.2)',
          }}
        >
          <Typography
            component={'div'}
            sx={{ fontSize: '1.25rem', fontWeight: 500 }}
          >
            {
              data[xIndex ?? data.length - 1]?.[1]
                ? `${data[xIndex ?? data.length - 1]?.[1]}`
                : <CircularProgress size={16}/>
            }
          </Typography>

          <SparkLineChart
            height={40}
            width={195}
            area
            showHighlight
            color="rgb(137, 86, 255)"
            onHighlightedAxisChange={(axisItems) => {
              setXIndex(axisItems[0]?.dataIndex ?? null);
            }}
            highlightedAxis={
              xIndex === null
                ? []
                : [{ axisId: 'x-axis', dataIndex: xIndex }]
            }
            {...settings}
          />
        </Stack>
      </Stack>
    </Card>
  );
}