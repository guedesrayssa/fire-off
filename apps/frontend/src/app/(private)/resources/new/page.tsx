import type { Metadata } from "next";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import { mockResourcesLegacy as mockResources } from "@/data";
import NewResourceClient from "./client";

export const metadata: Metadata = {
  title: "Cadastro de recurso",
};

const baseOptions = [...new Set(mockResources.map((resource) => resource.baseName))]
  .sort((a, b) => a.localeCompare(b));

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
        <NewResourceClient baseOptions={baseOptions} initialEditId={initialEditId} />
      </main>
    </GoogleMapsAPIProvider>
  );
}
