import PublicIcon from '@mui/icons-material/Public';
import SparkLineCard from './SparkLineCard';
import type { DataPoint } from './types/DataPoint';

export interface GeoCardProps {
  country: string;
  data: DataPoint[];
}

export default function GeoCard({ country, data }: GeoCardProps) {
  return (
    <SparkLineCard
      data={data}
      label={country}
      Icon={PublicIcon}
    />
  );
}
