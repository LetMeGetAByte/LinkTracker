import SparkLineCard from './SparkLineCard';

import AdsClickIcon from '@mui/icons-material/AdsClick';
import type { DataPoint } from './types/DataPoint';

export default function DailyClicksCard({ data }: { data: DataPoint[] }) {
  return (
    <SparkLineCard
      data={data}
      label='Daily Clicks'
      Icon={AdsClickIcon}
    />
  );
}