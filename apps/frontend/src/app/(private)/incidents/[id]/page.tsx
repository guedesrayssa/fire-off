import IncidentDetailsClient from './client';

interface IncidentDetailsPageProps {
  params: Promise<{
    id: string;
  }>;
}

export default async function IncidentDetailsPage({
  params,
}: IncidentDetailsPageProps) {
  const { id } = await params;
  return <IncidentDetailsClient incidentId={id} />;
}
