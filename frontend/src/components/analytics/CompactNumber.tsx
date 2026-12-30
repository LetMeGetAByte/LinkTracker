import { CircularProgress, Typography, type TypographyProps } from "@mui/material";

export interface CompactNumberProps {
  value: number | undefined
  typographyProps: TypographyProps
}

const DENOMS = ["", "K", "M", "B", "T", "Qa", "Qi"];

function compact(n: number) {
  // this converts the index of a denom into its corresponding p10
  const p = (x: number) => Math.pow(10, 3 * x);
  let didx = 0;
  while (n > p(didx + 1)) {
    didx++; // loop through p10s until the next would be larger than n
  }

  const v = (n / p(didx)).toFixed(didx > 0 ? 2 : 0);
  const s =
    didx < DENOMS.length
      ? DENOMS[didx]
      : `E+${3 *didx}`; // if n is too large, we use scientific notation
  return `${v}${s}`;
}

export default function CompactNumber({ value, typographyProps }: CompactNumberProps) {
  return (
    <Typography
      {...typographyProps}
    >
      {
        value !== undefined
          ? compact(value)
          : <CircularProgress size={16}/>
      }
    </Typography>
  );
}