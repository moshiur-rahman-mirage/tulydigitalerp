export async function GET() {
  return new Response(JSON.stringify({ apiBaseUrl: "http://localhost:8080" }), {
    status: 200,
    headers: { "Content-Type": "application/json" },
  });
}
