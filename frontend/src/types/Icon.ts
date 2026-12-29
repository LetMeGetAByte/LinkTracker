import type { SvgIconTypeMap } from "@mui/material";
import type { OverridableComponent } from "@mui/material/OverridableComponent";

export type Icon = OverridableComponent<SvgIconTypeMap<{}, "svg">> & {muiName: string};