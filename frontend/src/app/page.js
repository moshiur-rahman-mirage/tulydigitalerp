"use client";
import { useRouter } from "next/navigation";
import { AtSymbolIcon, KeyIcon } from "@heroicons/react/24/outline";
import { ArrowRightIcon } from "@heroicons/react/20/solid";
import { Button } from "./ui/button";
import { useEffect, useState } from "react";
import { useAuth } from "./utils/authProvider";
import axiosInstance from "./utils/axiosInstance";

export default function LoginForm() {
  const router = useRouter();
  const [zemail, setZemail] = useState("");
  const [xpassword, setXpassword] = useState("");
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const { login, authData, isLoading: authLoading } = useAuth();

  useEffect(() => {
    if (!authLoading && authData?.token) {
      router.replace("/home");
    }
  }, [authData?.token, authLoading, router]);

  const handleLogin = async (event) => {
    localStorage.clear();
    event.preventDefault();
    setIsLoading(true);
    setError("");
  
    try {
      console.log("login")
      const { data } = await axiosInstance.post('/api/auth/login', { 
        zemail, 
        xpassword 
      }, {
        headers: {
          'Content-Type': 'application/json'
        }
      });
  
      if (data.token) {
        // Store token in both context and localStorage
        login(data); // Assuming this handles context/auth state
        localStorage.setItem('token', data.token);
        
        // If you need cookie-based authentication for SSR
        document.cookie = `token=${data.token}; path=/; secure; samesite=strict`;
        
        router.push("/home");
      } else {
        throw new Error("Authentication token missing in response");
      }
    } catch (error) {
      console.error("Login failed:", error);
      
      // Enhanced error handling
      const errorMessage = error.response?.data?.message 
        || error.message 
        || "An unexpected error occurred. Please try again.";
      
      // Specific error for invalid credentials
      if (error.response?.status === 401) {
        setError("Invalid email or password");
      } else if (error.response?.status === 500) {
        setError("Server error - please try again later");
      } else {
        setError(errorMessage);
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
   <div
  className="flex h-screen w-screen items-center justify-center bg-cover bg-center"
  style={{
    backgroundImage: "url('/img/bg.webp')",
    backgroundRepeat: "no-repeat",
  }}
>
  <div className="flex flex-col items-center justify-center bg-white/90 rounded-2xl shadow-lg p-8 w-full max-w-md border border-gray-200">
    
    {/* Business Logo / Name */}
    <div className="flex flex-col items-center mb-6">
      <h1 className="text-4xl font-bold text-gray-800">Tuly Digital Studio</h1>
      <p className="text-sm text-gray-500 mt-1">
        Gatepar || Jamalpur
      </p>
    </div>

    <form className="space-y-4 w-full" onSubmit={handleLogin}>
      <div className="flex flex-col">
        <label
          htmlFor="zemail"
          className="mb-2 text-sm font-medium text-gray-700"
        >
          User ID
        </label>
        <div className="relative">
          <input
            id="zemail"
            name="zemail"
            type="text"
            value={zemail}
            onChange={(e) => setZemail(e.target.value)}
            placeholder="Enter your User Id"
            className="peer block w-full rounded-md border border-gray-300 py-2 pl-10 text-sm placeholder-gray-400 focus:border-blue-500 focus:ring focus:ring-blue-200 outline-none"
          />
          <AtSymbolIcon className="absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-gray-400 peer-focus:text-blue-500" />
        </div>
      </div>

      <div className="flex flex-col">
        <label
          htmlFor="xpassword"
          className="mb-2 text-sm font-medium text-gray-700"
        >
          Password
        </label>
        <div className="relative">
          <input
            id="xpassword"
            name="xpassword"
            type="password"
            value={xpassword}
            onChange={(e) => setXpassword(e.target.value)}
            placeholder="Enter password"
            required
            className="peer block w-full rounded-md border border-gray-300 py-2 pl-10 text-sm placeholder-gray-400 focus:border-blue-500 focus:ring focus:ring-blue-200 outline-none"
          />
          <KeyIcon className="absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-gray-400 peer-focus:text-blue-500" />
        </div>
      </div>

      <Button
        className="mt-4 w-full"
        type="submit"
        disabled={isLoading}
        style={{ backgroundColor: "#3B82F6" }}
      >
        {isLoading ? "Logging in..." : "Log in"}
        {!isLoading && (
          <ArrowRightIcon className="ml-auto h-5 w-5 text-white" />
        )}
      </Button>

      {error && <p className="mt-2 text-sm text-red-600">{error}</p>}
    </form>
  </div>
</div>
  )
}
