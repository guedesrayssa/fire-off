import IncidentDetailsClient from "./client";

interface IncidentDetailsPageProps {
  params: {
    id: string;
  };
}

export default function IncidentDetailsPage({
  params,
}: IncidentDetailsPageProps) {
  return <IncidentDetailsClient incidentId={params.id} />;
}
