"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  Breadcrumbs as MUIBreadcrumbs,
  Typography,
  Link as MUILink,
} from "@mui/material";
import { generateCustomLabels } from "../../utils/generateCustomLabels";
import { menuitems } from "../../utils/menuitems";


export default function Breadcrumbs() {
  const pathname = usePathname();
  const customLabels = generateCustomLabels(menuitems);
  const pathSegments = pathname.split("/").filter(Boolean);

  const breadcrumbs = pathSegments.map((segment, index) => {
    const href = "/" + pathSegments.slice(0, index + 1).join("/");
    const label =
      customLabels[segment] ||
      segment.charAt(0).toUpperCase() + segment.slice(1);

    return {
      label, 
      href,
    };
  });

  return (
    <MUIBreadcrumbs aria-label="breadcrumb">
      <Typography color="inherit">~</Typography>
      {breadcrumbs.map((breadcrumb, index) => {
        const isLast = index === breadcrumbs.length - 1;
        return (
          <Typography key={index} color={isLast ? "text.primary" : "inherit"}>
            {breadcrumb.label}
          </Typography>
        );
      })}
    </MUIBreadcrumbs>
  );
}
