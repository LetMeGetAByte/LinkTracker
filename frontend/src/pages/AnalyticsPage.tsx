import { Stack } from "@mui/material";
import DailyClicksCard from "../components/analytics/DailyClicksCard";
import UniqueClicksCard from "../components/analytics/UniqueClicksCard";

export default function AnalyticsPage() {
  return (
    <>
      <Stack
        spacing={1}
        direction={'row'}
        useFlexGap
        sx={{
          flexWrap: 'wrap'
        }}
      >
        <DailyClicksCard />
        <UniqueClicksCard />
      </Stack>
    </>
  )
}
