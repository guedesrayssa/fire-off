"use client";

import { useRouter, useSearchParams } from "next/navigation";

export function ViewToggle() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const view = searchParams.get("view") || "quadro";

  const setView = (newView: "quadro" | "lista") => {
    const params = new URLSearchParams(searchParams.toString());
    params.set("view", newView);
    router.push(`?${params.toString()}`);
  };

  return (
    <div className="inline-flex h-10 items-center gap-1 rounded-xl border border-white/10 bg-[#182334] p-1">
      <button
        onClick={() => setView("quadro")}
        className={`inline-flex h-8 min-w-21 items-center justify-center rounded-lg px-3 text-[0.8rem] font-semibold transition-colors ${
          view === "quadro"
            ? "bg-[#32445E] text-white shadow-[inset_0_1px_0_rgba(255,255,255,0.07)]"
            : "text-white/56 hover:text-white/88"
        }`}
        aria-pressed={view === "quadro"}
      >
        Quadro
      </button>
      <button
        onClick={() => setView("lista")}
        className={`inline-flex h-8 min-w-21 items-center justify-center rounded-lg px-3 text-[0.8rem] font-semibold transition-colors ${
          view === "lista"
            ? "bg-[#32445E] text-white shadow-[inset_0_1px_0_rgba(255,255,255,0.07)]"
            : "text-white/56 hover:text-white/88"
        }`}
        aria-pressed={view === "lista"}
      >
        Lista
      </button>
    </div>
  );
}
