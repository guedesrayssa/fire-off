import type { Metadata } from 'next';
import IncidentDetailsClient from "./client";

interface IncidentDetailsPageProps {
  params: Promise<{
    id: string;
  }>;
}

export async function generateMetadata({
  params,
}: IncidentDetailsPageProps): Promise<Metadata> {
  const { id } = await params;

  return {
    title: `Ocorrência ${id}`,
  };
}

export default async function IncidentDetailsPage({
  params,
}: IncidentDetailsPageProps) {
  const { id } = await params;
  return <IncidentDetailsClient incidentId={id} />;
}
