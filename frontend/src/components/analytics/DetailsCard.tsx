import { useMemo, useState } from 'react';
import {
  Box,
  Button,
  Card,
  CardActions,
  CardContent,
  CardHeader,
  Divider,
  Link,
  Stack,
  Typography,
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import ArrowForwardIcon from '@mui/icons-material/ArrowForward';

import ClicksCard from './ClicksCard';
import DailyClicksCard from './DailyClicksCard';
import UniqueClicksCard from './UniqueClicksCard';
import GeoCardCarousel from './GeoCardCarousel';
import type { SlugAnalytics } from './types/SlugAnalytics';
import { aggregateClicks } from './utils/aggregateClicks';

export interface DetailsCardProps {
  slugs: SlugAnalytics[];
}

export default function DetailsCard({ slugs }: DetailsCardProps) {
  const [index, setIndex] = useState(0);

  const safeIndex = slugs.length > 0 ? Math.min(index, slugs.length - 1) : 0;
  const current = slugs[safeIndex];

  const { totalClicks, dailyData, uniqueData } = useMemo(
    () => aggregateClicks(current?.data ?? []),
    [current],
  );

  if (!current) {
    return null;
  }

  const handleBack = () => {
    setIndex((prev) => Math.max(0, Math.min(prev, slugs.length - 1) - 1));
  };

  const handleNext = () => {
    setIndex((prev) => Math.min(slugs.length - 1, Math.min(prev, slugs.length - 1) + 1));
  };

  return (
    <Card sx={{ width: '100%' }}>
      <CardHeader
        title={current.slug}
        subheader={
          <Link
            href={current.url}
            target="_blank"
            rel="noopener noreferrer"
            underline="hover"
            color="text.secondary"
            sx={{ overflowWrap: 'anywhere' }}
          >
            {current.url}
          </Link>
        }
      />

      <Divider />

      <CardContent>
        <Stack key={current.slug} spacing={1.5}>
          <Box
            sx={{
              display: 'grid',
              gap: 1,
              gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))',
            }}
          >
            <ClicksCard label="Total Clicks" value={totalClicks} />
            <DailyClicksCard data={dailyData} />
            <UniqueClicksCard data={uniqueData} />
          </Box>
          <GeoCardCarousel data={current.data} />
        </Stack>
      </CardContent>

      <Divider />

      <CardActions sx={{ justifyContent: 'space-between', px: 2, py: 1 }}>
        <Button
          size="small"
          startIcon={<ArrowBackIcon />}
          onClick={handleBack}
          disabled={safeIndex === 0}
        >
          Back
        </Button>

        <Typography variant="body2" color="text.secondary">
          {safeIndex + 1} / {slugs.length}
        </Typography>

        <Button
          size="small"
          endIcon={<ArrowForwardIcon />}
          onClick={handleNext}
          disabled={safeIndex >= slugs.length - 1}
        >
          Next
        </Button>
      </CardActions>
    </Card>
  );
}
