import { Box, Stack } from "@mui/material";
import DailyClicksCard from "../components/analytics/DailyClicksCard";

export default function AnalyticsPage() {
  return (
    <>
      <Stack
        spacing={1}
        direction={'row'}
      >
        <DailyClicksCard />
      </Stack>
    </>
  )
}
