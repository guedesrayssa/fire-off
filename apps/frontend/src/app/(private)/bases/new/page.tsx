import type { Metadata } from "next";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import NewBaseClient from "./client";

export const metadata: Metadata = {
  title: "Cadastro de Base",
};

export default function NewBasePage() {
  return (
    <GoogleMapsAPIProvider>
      <main>
        <NewBaseClient />
      </main>
    </GoogleMapsAPIProvider>
  );
}
