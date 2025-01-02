"use client";


import { useEffect, useState } from "react";
import { usePathname, redirect } from "next/navigation";
import { useAuth } from "./authProvider";

const withPrivateRoute = (WrappedComponent) => {
  const HOC = (props) => {
    const [loading, setLoading] = useState(true);
    const [isClient, setIsClient] = useState(false);
    const { authData } = useAuth();

    const { token } = authData



    const pathname = usePathname();

    useEffect(() => {
      setIsClient(true);
      const storedToken = token || localStorage.getItem("token");

      if (!storedToken) {
        redirect('/');
      } else {
        setLoading(false);
      }
    }, [token, pathname]);

    if (!isClient) {
      return null; // Render nothing during SSR
    }

    if (loading) {
      return <div>Loading...</div>; // Show a loading spinner or fallback content
    }

    return <WrappedComponent {...props} />;
  };

  // Set the displayName for easier debugging
  HOC.displayName = `withPrivateRoute(${WrappedComponent.displayName || WrappedComponent.name || 'Component'})`;

  return HOC;
};

export default withPrivateRoute;
