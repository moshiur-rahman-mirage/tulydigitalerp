"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "./authProvider";

const withPrivateRoute = (WrappedComponent) => {
  const HOC = (props) => {
    const [loading, setLoading] = useState(true);
    const router = useRouter();
    const { authData } = useAuth();
    const { token } = authData;

    useEffect(() => {
      const storedToken = token || localStorage.getItem("token");

      if (!storedToken) {
        router.replace("/"); // use client-side router for redirect
      } else {
        setLoading(false);
      }
    }, [token, router]);

    if (loading) {
      return <div>Loading...</div>; // fallback until token checked
    }

    return <WrappedComponent {...props} />;
  };

  HOC.displayName = `withPrivateRoute(${WrappedComponent.displayName || WrappedComponent.name || 'Component'})`;
  return HOC;
};

export default withPrivateRoute;
