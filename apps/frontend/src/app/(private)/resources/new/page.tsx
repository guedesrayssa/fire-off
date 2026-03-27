import type { Metadata } from "next";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import NewResourceClient from "./client";

export const metadata: Metadata = {
  title: "Cadastro de recurso",
};

type NewResourcePageProps = {
  searchParams?: Promise<{
    edit?: string;
  }>;
};

export default async function NewResourcePage({ searchParams }: NewResourcePageProps) {
  const params = await searchParams;
  const initialEditId = params?.edit ?? "";

  return (
    <GoogleMapsAPIProvider>
      <main>
        <NewResourceClient initialEditId={initialEditId} />
      </main>
    </GoogleMapsAPIProvider>
  );
}
