import { useMemo, useState } from 'react';

import Box from '@mui/material/Box';
import Stack from '@mui/material/Stack';
import Typography from '@mui/material/Typography';
import { Card } from '@mui/material';

import type { SparkLineChartProps } from '@mui/x-charts/SparkLineChart';
import { SparkLineChart } from '@mui/x-charts/SparkLineChart';
import { lineClasses } from '@mui/x-charts/LineChart';
import { chartsAxisHighlightClasses } from '@mui/x-charts/ChartsAxisHighlight';

import type { Icon } from '../../types/Icon';
import CompactNumber from './CompactNumber';
import type { DataPoint } from './types/DataPoint';
import { formatIsoDate } from './utils/dates';

export interface SparkLineCardProps {
    data: DataPoint[],
    label: string,
    Icon?: Icon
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

export default function SparkLineCard({ data, label, Icon }: SparkLineCardProps) {
  const [xIndex, setXIndex] = useState<null | number>(null);
  const settings = useMemo(() => genSettings({ data }), [data]);

  const isEmpty = data.length === 0;
  // undefined when nothing is selected, or the selection no longer exists in data
  const selected = xIndex === null ? undefined : data[xIndex];
  const shown = selected ?? data[data.length - 1];

  return (
    <Card
      onKeyDown={(event) => {
        if (isEmpty) return;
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
      // Focus events bubble, and clicking moves focus from the card to the chart inside it.
      // Only react to keyboard focus on the card itself, and to focus leaving it entirely.
      onFocus={(event) => {
        if (isEmpty || event.target !== event.currentTarget) return;
        if (!event.currentTarget.matches(':focus-visible')) return;
        setXIndex((p) => (p === null ? 0 : p));
      }}
      onBlur={(event) => {
        if (event.currentTarget.contains(event.relatedTarget)) return;
        setXIndex(null);
      }}
      role="button"
      aria-label={`Showing ${label}`}
      tabIndex={0}
      sx={{
        boxSizing: 'border-box',
        p: 1,
        width: '100%',
        height: '100%',
        display: 'flex',
        alignItems: 'stretch',
      }}
    >
      <Stack sx={{ width: '100%', minWidth: 0, justifyContent: 'space-between' }}>
        <Typography>
          {
            Icon &&
              <Icon width="8px"
                height="12px"
                style={{ marginRight: 8 }}
              />
          }
          {selected ? formatIsoDate(selected[0]) : label}
        </Typography>
        <Stack
          direction='row'
          spacing={1}
          sx={{
            justifyContent: 'space-between',
            alignItems: 'flex-end',
            borderBottom: 'solid 2px rgba(137, 86, 255, 0.2)',
          }}
        >
          <CompactNumber
            value={shown?.[1]}
            typographyProps={{
              variant:'h6',
              sx:{ fontWeight: 'bold', flexShrink: 0, width: 50, whiteSpace: 'nowrap' },
              component:'div'
            }}
          />

          <Box
            sx={{ flex: 1, minWidth: 0, height: 40 }}
            onPointerLeave={() => setXIndex(null)}
          >
            {!isEmpty && <SparkLineChart
              height={40}
              area
              showHighlight
              color="rgb(137, 86, 255)"
              onHighlightedAxisChange={(axisItems) => {
                // The chart also reports "no highlight" after a click or drag while still
                // hovered, so clearing is left to onPointerLeave to avoid a flash.
                const index = axisItems[0]?.dataIndex;
                if (index !== undefined) setXIndex(index);
              }}
              highlightedAxis={
                xIndex === null || !selected
                  ? []
                  : [{ axisId: 'x-axis', dataIndex: xIndex }]
              }
              {...settings}
            />}
          </Box>
        </Stack>
      </Stack>
    </Card>
  );
}