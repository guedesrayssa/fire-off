import type { Metadata } from "next";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import NewProductiveUnitClient from "./client";

export const metadata: Metadata = {
  title: "Cadastro de Unidade Produtiva",
};

export default function NewProductiveUnitPage() {
  return (
    <GoogleMapsAPIProvider>
      <main>
        <NewProductiveUnitClient />
      </main>
    </GoogleMapsAPIProvider>
  );
}
