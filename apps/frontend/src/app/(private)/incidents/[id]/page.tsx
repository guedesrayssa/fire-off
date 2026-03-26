import IncidentDetailsClient from "./client";

interface IncidentDetailsPageProps {
  params: Promise<{
    id: string;
  }>;
}

export default function IncidentDetailsPage({
  params,
}: IncidentDetailsPageProps) {
  return <IncidentDetailsClient incidentId={params.id} />;
}
