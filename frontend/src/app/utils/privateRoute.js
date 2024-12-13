"use client";

import { useAuth } from "./authProvider";
import { useEffect, useState } from "react";
import { usePathname, redirect } from "next/navigation";

const withPrivateRoute = (WrappedComponent) => {
  const HOC = (props) => {
    const [loading, setLoading] = useState(true);
    const [isClient, setIsClient] = useState(false);
    const { token } = useAuth() || {}; // Use the token from auth context if available
    const pathname = usePathname();

    useEffect(() => {
      setIsClient(true); // Mark the component as client-side

      // Check localStorage for the token if it's not available from the context
      const storedToken = token || localStorage.getItem("token");

      if (!storedToken) {
        // Redirect to login page if token is not available
        redirect('/');
      } else {
        setLoading(false); // Set loading to false once token is available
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
