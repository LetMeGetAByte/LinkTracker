import SparkLineCard, { type DataPoint } from './SparkLineCard';

import AdsClickIcon from '@mui/icons-material/AdsClick';

export default function UniqueClicksCard({ data }: { data: DataPoint[] }) {
  return (
    <SparkLineCard
      data={data}
      label='Unique Clicks'
      Icon={AdsClickIcon}
    />
  );
}