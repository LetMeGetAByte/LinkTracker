import { CircularProgress, Typography, type TypographyProps } from "@mui/material";

export interface CompactNumberProps {
  /** Shows a dash when undefined. */
  value: number | undefined
  loading?: boolean
  typographyProps: TypographyProps
}

const compactFormat = new Intl.NumberFormat(undefined, {
  notation: 'compact',
  maximumFractionDigits: 0,
});

export default function CompactNumber({ value, loading = false, typographyProps }: CompactNumberProps) {
  return (
    <Typography
      {...typographyProps}
    >
      {
        loading
          ? <CircularProgress size={16}/>
          : value !== undefined
            ? compactFormat.format(value)
            : '–'
      }
    </Typography>
  );
}