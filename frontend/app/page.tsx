type Health = { status: string; database: string };

async function getHealth(): Promise<Health | null> {
  try {
    const res = await fetch(`${process.env.BACKEND_URL}/api/health`, { cache: "no-store" });
    return res.ok ? res.json() : null;
  } catch {
    return null;
  }
}

export default async function Home() {
  const health = await getHealth();
  return (
    <main className="p-8 space-y-2">
      <h1 className="text-2xl font-semibold">Patungin</h1>
      <p>Backend: {health?.status ?? "DOWN"}</p>
      <p>Database: {health?.database ?? "DOWN"}</p>
    </main>
  );
}