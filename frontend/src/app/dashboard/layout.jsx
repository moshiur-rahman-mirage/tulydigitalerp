"use client";
import SideNav from "@/app/ui/dashboard/sidenav";
import Breadcrumbs from "../ui/breadcrumb/breadcrumb";
import withPrivateRoute from "../utils/privateRoute";
import { ThemeProvider, createTheme } from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import theme from "../ui/Theme";
import Navbar from "../ui/navbar/navbar";



function Layout({ children }) {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline /> {/* Optional: Reset CSS for consistency */}
    <div className="flex h-screen flex-col">
      <div className="w-full">
        <Navbar />
      </div>
      <div className="flex h-screen  flex-col md:flex-row md:overflow-hidden">
        <div className="w-full   flex-none md:w-64 bg-[#fcfcfc]">
          <SideNav />
        </div>
        <div className="flex flex-col w-full">
          <div className="flex flex-row justify-between p-5 w-full border-b ">
       
            <Breadcrumbs></Breadcrumbs>
           
          </div>

          <div className="flex-grow  md:overflow-y-auto md:p-5 ">
            {children}
          </div>
        </div>
      </div>
    </div>
    </ThemeProvider>
  );
}

export default withPrivateRoute(Layout);
