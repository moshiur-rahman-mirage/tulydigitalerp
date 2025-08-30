"use client";

export default function Error({ error, reset }) {
  return (
    <div className="flex flex-col items-center justify-center h-screen bg-gray-50 text-gray-900">
      <h1 className="text-5xl font-bold mb-4">500</h1>
      <p className="text-xl mb-6">Something went wrong. Please contact the developer.</p>
      <button
        className="px-6 py-2 bg-red-600 text-white rounded hover:bg-red-700"
        onClick={() => reset()}
      >
        Try Again
      </button>
    </div>
  );
}
