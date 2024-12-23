"use client"
import { useRouter } from 'next/navigation';
import {
  AtSymbolIcon,
  KeyIcon,
} from '@heroicons/react/24/outline';
import { ArrowRightIcon } from '@heroicons/react/20/solid';
import { Button } from './ui/button';
import { useState } from 'react';

export default function LoginForm() {
  const router = useRouter(); // Initialize the router
  const [zemail, setZemail] = useState('');
  const [error,setError]=useState('')
  const [xpassword, setXpassword] = useState('');
  const handleLogin = async (event) => {
    // console.log(event)
    event.preventDefault();
    const res = await fetch("http://localhost:8080/auth/login", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ zemail, xpassword }),
    });

    const data = await res.json();
    // console.log(data)
    if (res.ok && data.token) {

      document.cookie = `token=${data.token}; path=/; secure; samesite=strict`; // for cookies
      // Or use localStorage (if you prefer not using cookies)
      localStorage.setItem("token", data.token);
      localStorage.setItem("zid", data.zid);
      localStorage.setItem("xwh", data.xwh);
      localStorage.setItem("xname", data.xname);
      localStorage.setItem("xroles", data.xrole); // Store xroles as a JSON string
      localStorage.setItem("zorg", data.zorg);
      // Redirect to the dashboard or protected page
      router.push("/home");
    } else {
      setError("Invalid credentials");
    }
  };


  return (
    <div className="flex h-screen w-screen items-center justify-center">
      <div className="flex flex-col items-center justify-center border border-black">
        <form className="space-y-3 border border-black" onSubmit={handleLogin}>
          <div className="flex-1 rounded-lg bg-gray-50 px-6 pb-4 pt-8">
            <h1 className="mb-3 text-2xl">
              Please log in to continue.
            </h1>
            <div className="w-full">
              <div>
                <label
                  className="mb-3 mt-5 block text-xs font-medium text-gray-900"
                  htmlFor="email"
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
                  // required
                  />
                  <AtSymbolIcon className="pointer-events-none absolute left-3 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-gray-500 peer-focus:text-gray-900" />
                </div>
              </div>
              <div className="mt-4">
                <label
                  className="mb-3 mt-5 block text-xs font-medium text-gray-900"
                  htmlFor="password"
                >
                  Password
                </label>
                <div className="relative">
                  <input
                    className="peer block w-full rounded-md border border-gray-200 py-[9px] pl-10 text-sm outline-2 placeholder:text-gray-500"
                    id="xpassword"
                    type="password"
                    name="xpassword"
                    value={xpassword}
                    onChange={(e) => setXpassword(e.target.value)}
                    placeholder="Enter password"
                    required
                  // minLength={6}
                  />
                  <KeyIcon className="pointer-events-none absolute left-3 top-1/2 h-[18px] w-[18px] -translate-y-1/2 text-gray-500 peer-focus:text-gray-900" />
                </div>
              </div>
            </div>
            <Button className="mt-4 w-full" type="submit">
              Log in <ArrowRightIcon className="ml-auto h-5 w-5 text-gray-50" />
            </Button>
            <div className="flex h-8 items-end space-x-1">
              {/* Add form errors here */}
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
