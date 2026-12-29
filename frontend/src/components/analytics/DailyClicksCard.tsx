import SparkLineCard, { type DataPoint } from './SparkLineCard';

import { useEffect, useState } from 'react';

import AdsClickIcon from '@mui/icons-material/AdsClick';

const dateFormatter = (value: Date) =>
  value.toLocaleDateString(undefined, {
    month: 'long',
    day: 'numeric',
    year: 'numeric',
  });

export default function DailyClicksCard() {
  const [data, setData] = useState<DataPoint[]>([]);

  useEffect(() => {
    const d: DataPoint[] = [];
    for (let i = 0; i < 30; i++) {
      const date = new Date();
      const clicks = Math.floor(Math.random() * 100);

      date.setDate(date.getDate() + i);

      d.push([dateFormatter(date), clicks]);

    }
    setData(d);
  }, []);

  return (
    <SparkLineCard
      data={data}
      label='Daily Clicks'
      Icon={AdsClickIcon}
    />
  );
}