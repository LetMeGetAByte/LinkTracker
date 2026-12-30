import { Card, Stack, Typography } from "@mui/material";

import AdsClickIcon from '@mui/icons-material/AdsClick';
import CompactNumber from "./CompactNumber";

export interface ClicksCardProps {
  label: string,
  value: number
}

export default function ClicksCard({ label, value }: ClicksCardProps) {
  return (
    <Card
      sx={{
        boxSizing: 'border-box',
        p: 1,
        width: '100%',
        height: '100%',
        display: 'flex',
        alignItems: 'stretch',
      }}
    >
      <Stack
        sx={{
          width: '100%',
          height: '100%',
          justifyContent: 'space-between',
          borderBottom: 'solid 2px rgba(137, 86, 255, 0.2)',
        }}
      >
        <Typography>
          <AdsClickIcon
            width="8px"
            height="12px"
            style={{ marginRight: 8 }}
          />
          {label}
        </Typography>
        <Stack
          direction='row'
          sx={{
            height: 40,
            alignItems: 'flex-end'
          }}
        >
          <CompactNumber
            value={value}
            typographyProps={{
              variant:'h6',
              sx:{ fontWeight: 'bold' },
              component:'div'
            }}
          />
        </Stack>
      </Stack>
    </Card>
  );
}