"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "./authProvider";

const withPrivateRoute = (WrappedComponent) => {
  const HOC = (props) => {
    const router = useRouter();
    const { authData, isLoading } = useAuth();
    const [loading, setLoading] = useState(true);

    useEffect(() => {
      // Wait until AuthProvider finishes restoring
      if (!isLoading) {
        if (!authData?.token) {
          console.log("[PrivateRoute] No token, redirecting to login...");
          router.replace("/"); 
        } else {
          console.log("[PrivateRoute] Token found, rendering component");
          setLoading(false);
        }
      }
    }, [authData, isLoading, router]);

    if (loading || isLoading) {
      return <div>Loading...</div>; // fallback UI until auth check completes
    }

    return <WrappedComponent {...props} />;
  };

  HOC.displayName = `withPrivateRoute(${WrappedComponent.displayName || WrappedComponent.name || 'Component'})`;
  return HOC;
};

export default withPrivateRoute;
