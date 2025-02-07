"use client";
import React, { memo } from "react";
import SideNav from "@/app/ui/dashboard/sidenav";
import Breadcrumbs from "../ui/breadcrumb/breadcrumb";
import withPrivateRoute from "../utils/privateRoute";
import { ThemeProvider } from "@mui/material/styles";
import CssBaseline from "@mui/material/CssBaseline";
import theme from "../ui/Theme";
import Navbar from "../ui/navbar/navbar";

function Layout({ children }) {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline /> {/* Reset CSS for consistency */}
      <div className="flex h-screen flex-col">
        <div className="w-full">
          <Navbar />
        </div>
        <div className="flex flex-col md:flex-row md:overflow-hidden">
          <div className="w-full flex-none md:w-64">
            <SideNav />
          </div>
          <div className="flex flex-col w-full">
            <div className="flex flex-row justify-between p-5 w-full border-b">
              <Breadcrumbs />
            </div>
            <div className="flex-grow md:overflow-y-auto md:p-5">{children}</div>
          </div>
        </div>
      </div>
    </ThemeProvider>
  );
}

// Wrap Layout with React.memo to avoid unnecessary re-renders
const MemoizedLayout = memo(Layout);

// Export the layout wrapped with your private route HOC
export default withPrivateRoute(MemoizedLayout);
