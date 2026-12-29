import SparkLineCard, { type DataPoint } from './SparkLineCard';

import AdsClickIcon from '@mui/icons-material/AdsClick';

export default function DailyClicksCard({ data }: { data: DataPoint[] }) {
  return (
    <SparkLineCard
      data={data}
      label='Daily Clicks'
      Icon={AdsClickIcon}
    />
  );
}