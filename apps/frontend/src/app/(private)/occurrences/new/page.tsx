import type { Metadata } from "next";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import NewOccurrenceClient from "./client";

export const metadata: Metadata = {
  title: "Criando uma Ocorrência",
};

export default function NewOccurrencePage() {
  return (
    <GoogleMapsAPIProvider>
      <main className="flex-1 p-12 lg:p-16 h-full flex flex-col gap-6 bg-background overflow-y-auto w-full">
        <div>
          <h1 className="text-white text-3xl font-bold tracking-tight">
            Criando uma Ocorrência
          </h1>
        </div>
        <NewOccurrenceClient />
      </main>
    </GoogleMapsAPIProvider>
  );
}
