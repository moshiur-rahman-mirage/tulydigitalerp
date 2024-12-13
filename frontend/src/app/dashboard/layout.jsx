"use client";
import SideNav from "@/app/ui/dashboard/sidenav";
import Navbar from "../ui/navbar/navbar";
import Breadcrumbs from "../ui/breadcrumb/breadcrumb";
import { AuthProvider } from "../utils/authProvider";
import withPrivateRoute from "../utils/privateRoute";

function Layout({ children }) {
  return (
    <AuthProvider>
    <div className="flex h-screen flex-col">
      <div className="w-full">
        {/* <Navbar /> */}
      </div>
      <div className="flex h-screen  flex-col md:flex-row md:overflow-hidden">
        <div className="w-full   flex-none md:w-64">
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
    </AuthProvider>
  );
}

export default withPrivateRoute(Layout);
