import { headers } from "next/headers";
import ResourcesClient from "./client";
import {Metadata} from "next";

export const metadata: Metadata = {
  title: 'Recursos',
}

export default function ResourcesPage() {
  return (
    <>
      <ResourcesClient />
    </>
  );
}
