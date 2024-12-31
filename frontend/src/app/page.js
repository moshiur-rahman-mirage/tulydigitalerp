"use client";
import { useRouter } from "next/navigation";
import { AtSymbolIcon, KeyIcon } from "@heroicons/react/24/outline";
import { ArrowRightIcon } from "@heroicons/react/20/solid";
import { Button } from "./ui/button";
import { useState } from "react";
import { useAuth } from "./utils/authProvider";

export default function LoginForm() {
  const router = useRouter();
  const [zemail, setZemail] = useState("");
  const [xpassword, setXpassword] = useState("");
  const [error, setError] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const { login } = useAuth();

  const handleLogin = async (event) => {
    localStorage.clear();
    event.preventDefault();
    setIsLoading(true);
    setError("");

    try {
      const res = await fetch("http://localhost:8080/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ zemail, xpassword }),
      });

      const data = await res.json();
      if (res.ok && data.token) {
        document.cookie = `token=${data.token}; path=/; secure; samesite=strict`;
        login(data);
        router.push("/home");
      } else {
        setError(data.message || "Invalid credentials");
      }
    } catch (error) {
      console.error("Login failed:", error);
      setError("An error occurred. Please try again.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex h-screen w-screen items-center justify-center">
      <div className="flex flex-col items-center justify-center border border-black">
        <form className="space-y-3 border border-black" onSubmit={handleLogin}>
          <div className="flex-1 rounded-lg bg-gray-50 px-6 pb-4 pt-8">
            <h1 className="mb-3 text-2xl">Please log in to continue.</h1>
            <div className="w-full">
              <div>
                <label
                  className="mb-3 mt-5 block text-xs font-medium text-gray-900"
                  htmlFor="zemail"
                >
                  User ID
                </label>
                <div className="relative">
                  <input
                    className="peer block w-full rounded-md border border-gray-200 py-[9px] pl-10 text-sm outline-2 placeholder:text-gray-500"
                    id="zemail"
                    type="text"
                    value={zemail}
                    onChange={(e) => setZemail(e.target.value)}
                    name="zemail"
                    placeholder="Enter your User Id"
                  />
                  <AtSymbolIcon className="pointer-events-none absolute left-3 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-gray-500 peer-focus:text-gray-900" />
                </div>
              </div>
              <div className="mt-4">
                <label
                  className="mb-3 mt-5 block text-xs font-medium text-gray-900"
                  htmlFor="xpassword"
                >
                  Password
                </label>
                <div className="relative">
                  <input
                    className="peer block w-full rounded-md border border-gray-200 py-[9px] pl-10 text-sm outline-2 placeholder:text-gray-500"
                    id="xpassword"
                    type="password"
                    value={xpassword}
                    onChange={(e) => setXpassword(e.target.value)}
                    name="xpassword"
                    placeholder="Enter password"
                    required
                  />
                  <KeyIcon className="pointer-events-none absolute left-3 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-gray-500 peer-focus:text-gray-900" />
                </div>
              </div>
            </div>
            <Button className="mt-4 w-full" type="submit" disabled={isLoading}>
              {isLoading ? "Logging in..." : "Log in"}
              {!isLoading && (
                <ArrowRightIcon className="ml-auto h-5 w-5 text-gray-50" />
              )}
            </Button>
            {error && <p className="mt-2 text-sm text-red-600">{error}</p>}
          </div>
        </form>
      </div>
    </div>
  );
}
