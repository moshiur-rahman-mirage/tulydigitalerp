"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { Breadcrumbs as MUIBreadcrumbs, Typography, Link as MUILink } from "@mui/material";

export default function Breadcrumbs() {
  const pathname = usePathname();

  // Split the pathname into segments
  const pathSegments = pathname.split("/").filter(Boolean);

  // Construct breadcrumb links
  const breadcrumbs = pathSegments.map((segment, index) => {
    const href = "/" + pathSegments.slice(0, index + 1).join("/");

    return {
      label: segment.charAt(0).toUpperCase() + segment.slice(1), // Capitalize
      href,
    };
  });

  return (
    <MUIBreadcrumbs aria-label="breadcrumb">
      <MUILink
        component={Link}
        href="/"
        underline="hover"
        color="inherit"
      >
        Home
      </MUILink>
      {breadcrumbs.map((breadcrumb, index) => {
        const isLast = index === breadcrumbs.length - 1;

        return isLast ? (
          <Typography
            key={breadcrumb.href}
            color="text.primary"
            
          >
            {breadcrumb.label}
          </Typography>
        ) : (
          <MUILink
            key={breadcrumb.href}
            component={Link}
            href={breadcrumb.href}
            underline="hover"
            color="inherit"
          >
            {breadcrumb.label}
          </MUILink>
        );
      })}
    </MUIBreadcrumbs>
  );
}
