import { Stack } from "@mui/material";
import DailyClicksCard from "../components/analytics/DailyClicksCard";
import UniqueClicksCard from "../components/analytics/UniqueClicksCard";
import ClicksCard from "../components/analytics/ClicksCard";

export default function AnalyticsPage() {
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
          value={0}
        />
        <DailyClicksCard />
        <UniqueClicksCard />
      </Stack>
    </>
  )
}
