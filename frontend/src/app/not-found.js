"use client";

import Link from "next/link";

export default function NotFound() {
  return (
    <div className="flex flex-col items-center justify-center h-screen bg-gray-50 text-gray-900">
      <h1 className="text-5xl font-bold mb-4">404</h1>
      <p className="text-xl mb-6">Page is not developed yet.</p>
      <Link href="/home">
        <button className="px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">
          Go to Home
        </button>
      </Link>
    </div>
  );
}
