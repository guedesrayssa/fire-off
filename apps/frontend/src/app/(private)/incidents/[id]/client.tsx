'use client';

import { useEffect, useMemo, useState, useRef } from 'react';
import Link from 'next/link';
import { AdvancedMarker, Map, useMap, Pin } from '@vis.gl/react-google-maps';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import { defaultRestrictions, severityConfig } from '@/components/ui/map';
import { incidentService } from '@/services/incident.service';
import { resourceService } from '@/services/resource.service';
import { baseService } from '@/services/base.service';
import {
  IncidentResponseDTO,
  IncidentStatus,
  ResourceResponseDTO,
  ResourceType,
  BaseStationResponseDTO,
  incidentStatusDisplayNames,
  resourceTypeDisplayNames,
  operationalStatusDisplayNames,
  OperationalStatus,
} from '@/types';
import {
  RiskLevelCard,
  type ResourcesConfig,
  type ResourceKey,
} from '@/components/algorithm/risk-level-card';
import { Button } from '@/components/ui/button';

const EMPTY_ALLOCATION: ResourcesConfig = {
  AIRPLANE: 0,
  HELICOPTER: 0,
  WATER_TRUCK: 0,
  VEHICLE_4X2: 0,
  UTILITY_VEHICLE: 0,
  VEHICLE_4X4: 0,
};

function getSuggestedAllocation(level: number): ResourcesConfig {
  const normalized = Math.max(1, Math.min(6, level));

  if (normalized === 1) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 0,
      WATER_TRUCK: 1,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 0,
      VEHICLE_4X4: 0,
    };
  }

  if (normalized === 2) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 0,
      WATER_TRUCK: 1,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 1,
    };
  }

  if (normalized === 3) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 1,
      WATER_TRUCK: 2,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 1,
    };
  }

  if (normalized === 4) {
    return {
      AIRPLANE: 1,
      HELICOPTER: 1,
      WATER_TRUCK: 3,
      VEHICLE_4X2: 2,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 2,
    };
  }

  if (normalized === 5) {
    return {
      AIRPLANE: 1,
      HELICOPTER: 2,
      WATER_TRUCK: 4,
      VEHICLE_4X2: 2,
      UTILITY_VEHICLE: 2,
      VEHICLE_4X4: 3,
    };
  }

  return {
    AIRPLANE: 2,
    HELICOPTER: 2,
    WATER_TRUCK: 5,
    VEHICLE_4X2: 3,
    UTILITY_VEHICLE: 2,
    VEHICLE_4X4: 4,
  };
}

function mapResourceTypeToAllocationKey(type: ResourceType): ResourceKey {
  if (type === ResourceType.AIRPLANE) return "AIRPLANE";
  if (type === ResourceType.HELICOPTER) return "HELICOPTER";
  if (type === ResourceType.WATER_TRUCK) return "WATER_TRUCK";
  if (type === ResourceType.VEHICLE_4X2) return "VEHICLE_4X2";
  if (type === ResourceType.UTILITY_VEHICLE) return "UTILITY_VEHICLE";
  return "VEHICLE_4X4";
}

function calculateDistanceKm(
  latitudeA: number,
  longitudeA: number,
  latitudeB: number,
  longitudeB: number,
): number {
  const earthRadiusKm = 6371;
  const toRadians = (value: number) => (value * Math.PI) / 180;

  const dLat = toRadians(latitudeB - latitudeA);
  const dLng = toRadians(longitudeB - longitudeA);

  const valueA =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRadians(latitudeA)) *
      Math.cos(toRadians(latitudeB)) *
      Math.sin(dLng / 2) *
      Math.sin(dLng / 2);

  const valueC = 2 * Math.atan2(Math.sqrt(valueA), Math.sqrt(1 - valueA));

  return earthRadiusKm * valueC;
}

function getSeverityStyles(level: number) {
  if (level >= 5) return 'border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978]';
  if (level >= 4) return 'border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a]';
  if (level >= 3) return 'border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066]';
  return 'border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1]';
}

function formatDate(date?: string | null): string {
  if (!date) return '-';
  return new Date(date).toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

interface MapPolylinesOverlayProps {
  incident: IncidentResponseDTO;
  nearbyBases: BaseStationResponseDTO[];
}

function MapPolylinesOverlay({ incident, nearbyBases }: MapPolylinesOverlayProps) {
  const map = useMap();
  const polylinesRef = useRef<google.maps.Polyline[]>([]);

  useEffect(() => {
    if (!map) return;

    polylinesRef.current.forEach((polyline) => polyline.setMap(null));
    polylinesRef.current = [];

    nearbyBases.forEach((base) => {
      if (base.latitude != null && base.longitude != null) {
        try {
          const polyline = new google.maps.Polyline({
            path: [
              { lat: incident.latitude, lng: incident.longitude },
              { lat: base.latitude, lng: base.longitude },
            ],
            geodesic: true,
            strokeColor: '#ff5a5f',
            strokeOpacity: 0.9,
            strokeWeight: 2,
            map,
            icons: [
              {
                icon: {
                  path: 'M 0,-1 0,1',
                  strokeOpacity: 1,
                  strokeColor: '#ff8f93',
                  scale: 3,
                },
                offset: '0',
                repeat: '10px',
              },
            ],
          });
          polylinesRef.current.push(polyline);
        } catch (error) {
          console.error('Erro ao desenhar polyline:', error);
        }
      }
    });

    return () => {
      polylinesRef.current.forEach((polyline) => polyline.setMap(null));
    };
  }, [map, incident, nearbyBases]);

  return null;
}

export default function IncidentDetailsClient({ incidentId }: { incidentId: string }) {
  const [incident, setIncident] = useState<IncidentResponseDTO | null>(null);
  const [resources, setResources] = useState<ResourceResponseDTO[]>([]);
  const [bases, setBases] = useState<BaseStationResponseDTO[]>([]);
  const [allocationDraft, setAllocationDraft] = useState<ResourcesConfig>(EMPTY_ALLOCATION);
  const [isLoading, setIsLoading] = useState(true);
  const [isApplying, setIsApplying] = useState(false);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);

  useEffect(() => {
    async function loadDetails() {
      setIsLoading(true);
      try {
        const [incidentResponse, resourcesResponse, basesResponse] = await Promise.all([
          incidentService.findById(incidentId),
          resourceService.findAll(),
          baseService.findAll(),
        ]);

        setIncident(incidentResponse);
        setResources(resourcesResponse);
        setBases(basesResponse);
        setAllocationDraft(getSuggestedAllocation(incidentResponse.level));
      } catch (error) {
        console.error('Erro ao carregar detalhes da ocorrência:', error);
        setIncident(null);
      } finally {
        setIsLoading(false);
      }
    }
    loadDetails();
  }, [incidentId]);

  const nearbyBases = useMemo(() => {
    if (!incident) return [];
    return bases.filter((base) => {
      const distance = calculateDistanceKm(
        incident.latitude,
        incident.longitude,
        base.latitude,
        base.longitude
      );
      return distance <= 70;
    });
  }, [bases, incident]);

  const relatedResources = useMemo(() => {
    if (!incident) return [];
    return resources
      .filter((resource) => {
        if (resource.latitude == null || resource.longitude == null) return false;
        if (resource.assignedIncidentId === incident.id) return true;
        
        const distance = calculateDistanceKm(
          incident.latitude,
          incident.longitude,
          resource.latitude,
          resource.longitude
        );
        return distance <= 70;
      })
      .sort((a, b) => {
        const aAllocated = a.assignedIncidentId === incident.id ? 0 : 1;
        const bAllocated = b.assignedIncidentId === incident.id ? 0 : 1;
        return aAllocated - bAllocated;
      });
  }, [resources, incident]);

  const allocatedResources = useMemo(() => {
    return resources.filter((r) => r.assignedIncidentId === incident?.id);
  }, [resources, incident]);

  const currentAllocation = useMemo(() => {
    return allocatedResources.reduce<ResourcesConfig>(
      (accumulator, resource) => {
        const key = mapResourceTypeToAllocationKey(resource.type);
        accumulator[key] += 1;
        return accumulator;
      },
      { ...EMPTY_ALLOCATION }
    );
  }, [allocatedResources]);

  const suggestedAllocation = useMemo(
    () => getSuggestedAllocation(incident?.level ?? 1),
    [incident?.level]
  );

  const statusHistory = useMemo(() => {
    const fromBackend = incident?.statusHistory ?? [];
    if (fromBackend.length > 0) {
      return [...fromBackend].sort(
        (a, b) => new Date(b.changedAt).getTime() - new Date(a.changedAt).getTime()
      );
    }
    if (!incident) return [];
    return [{ from: null, to: incident.status, changedAt: incident.createdAt }];
  }, [incident]);

  const handleAcceptSuggestion = async () => {
    if (!incident) return;
    setFeedbackMessage(null);
    setAllocationDraft(suggestedAllocation);

    if (incident.confirmed) {
      setFeedbackMessage('Sugestão aplicada no rascunho de alocação.');
      return;
    }

    setIsApplying(true);
    try {
      const updated = await incidentService.confirm(incident.id);
      setIncident(updated);
      setFeedbackMessage('Sugestão aceita e ocorrência confirmada!');
    } catch (error) {
      console.error(error);
      setFeedbackMessage('Erro ao confirmar ocorrência.');
    } finally {
      setIsApplying(false);
    }
  };

  const fwiValue = Number(incident?.riskFactor ?? 0);

  if (isLoading) {
    return <main className="dashboard-shell py-20 text-center text-white/50">Carregando...</main>;
  }

  if (!incident) {
    return (
      <main className="dashboard-shell py-20 text-center">
        <p className="text-white/70 mb-4">Ocorrência não encontrada.</p>
        <Link href="/incidents" className="text-[#3AFF8F] hover:underline">Voltar para listagem</Link>
      </main>
    );
  }

  return (
    <main className="dashboard-shell flex flex-col gap-8">
      {/* Header Panel */}
      <section className="dashboard-panel relative px-5 py-5 overflow-hidden">
        <Link
          href="/incidents"
          className="absolute right-5 top-5 z-10 flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 bg-white/5 text-white/70 hover:bg-white/10"
        >
          <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5">
            <line x1="18" y1="6" x2="6" y2="18" /><line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </Link>

        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <h1 className="text-2xl font-bold text-white mb-2">Ocorrência #{incident.id.substring(0, 8)}</h1>
            <p className="text-white/60">
              {incident.productiveUnit?.name || 'Localização Geral'} · {incidentStatusDisplayNames[incident.status]}
            </p>
          </div>
          <div className="flex gap-3">
            <Button variant="primary" onClick={handleAcceptSuggestion} disabled={isApplying}>
              {isApplying ? 'Aplicando...' : 'Aceitar Sugestão'}
            </Button>
          </div>
        </div>

        <div className="mt-6 grid grid-cols-2 gap-3 md:grid-cols-3 lg:grid-cols-5">
          {[
            { label: 'Status', value: incidentStatusDisplayNames[incident.status] },
            { label: 'Risco', value: incident.level, isBadge: true },
            { label: 'FWI', value: fwiValue.toFixed(2), isHighlight: true },
            { label: 'Alocados', value: allocatedResources.length },
            { label: 'Criado em', value: formatDate(incident.createdAt) },
          ].map((stat, idx) => (
            <div key={idx} className="dashboard-panel-soft rounded-2xl px-4 py-3 border border-white/5">
              <p className="text-[0.62rem] font-bold uppercase tracking-widest text-white/40 mb-1">{stat.label}</p>
              {stat.isBadge ? (
                <span className={`inline-flex px-2 py-0.5 rounded-full text-[0.7rem] font-bold ${getSeverityStyles(incident.level)}`}>
                  {stat.value}
                </span>
              ) : (
                <p className={`text-lg font-semibold ${stat.isHighlight ? 'text-[#7fd1ff]' : 'text-white/90'}`}>
                  {stat.value}
                </p>
              )}
            </div>
          ))}
        </div>
      </section>

      {/* Map & Allocation Section */}
      <section className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-8 flex flex-col gap-4">
          <div className="dashboard-panel-soft h-[500px] overflow-hidden rounded-2xl relative shadow-2xl border border-white/10">
            <GoogleMapsAPIProvider>
              <Map
                defaultZoom={12}
                defaultCenter={{ lat: incident.latitude, lng: incident.longitude }}
                mapTypeId="satellite"
                disableDefaultUI
                zoomControl
                styles={[{ featureType: 'poi', stylers: [{ visibility: 'off' }] }]}
                restriction={defaultRestrictions}
              >
                <MapPolylinesOverlay incident={incident} nearbyBases={nearbyBases} />
                <AdvancedMarker position={{ lat: incident.latitude, lng: incident.longitude }}>
                  <Pin background="#FF3B30" glyphColor="#fff" borderColor="#fff" />
                </AdvancedMarker>
                
                {nearbyBases.map(base => (
                  <AdvancedMarker key={base.id} position={{ lat: base.latitude, lng: base.longitude }}>
                    <div className="h-4 w-4 rounded-full bg-[#29c36a] border-2 border-white shadow-lg" />
                  </AdvancedMarker>
                ))}

                {relatedResources.map(res => (
                  <AdvancedMarker key={res.id} position={{ lat: res.latitude!, lng: res.longitude! }}>
                    <Pin background={res.assignedIncidentId === incident.id ? '#007AFF' : '#3AFF8F'} borderColor="#fff" />
                  </AdvancedMarker>
                ))}
              </Map>
            </GoogleMapsAPIProvider>

            <div className="absolute bottom-4 left-4 z-10 p-3 bg-black/60 backdrop-blur-md rounded-xl border border-white/10 text-[0.7rem] text-white/80 space-y-2">
              <div className="flex items-center gap-2"><span className="h-3 w-3 rounded-full bg-[#FF3B30]" /><span>Foco de Incêndio</span></div>
              <div className="flex items-center gap-2"><span className="h-3 w-3 rounded-full bg-[#007AFF]" /><span>Recurso no Local</span></div>
              <div className="flex items-center gap-2"><span className="h-3 w-3 rounded-full bg-[#3AFF8F]" /><span>Recurso Disponível</span></div>
              <div className="flex items-center gap-2"><span className="h-3 w-3 rounded-full bg-[#29c36a]" /><span>Base de Apoio</span></div>
            </div>
          </div>
        </div>

        <div className="lg:col-span-4 flex flex-col gap-6">
          <div className="dashboard-panel px-5 py-5 flex flex-col gap-4">
            <h2 className="text-lg font-semibold text-white">Alocação</h2>
            <RiskLevelCard
              level={incident.level}
              description=""
              resources={allocationDraft}
              hideHeader
              onResourceChange={(key, val) => setAllocationDraft(prev => ({ ...prev, [key]: Math.max(0, val) }))}
            />
            {feedbackMessage && <p className="text-xs font-medium text-[#73f5b4]">{feedbackMessage}</p>}
            
            <div className="pt-4 border-t border-white/10">
               <div className="flex justify-between text-xs text-white/50 mb-2">
                 <span>Sugestão: {Object.values(suggestedAllocation).reduce((a,b)=>a+b,0)}</span>
                 <span>Rascunho: {Object.values(allocationDraft).reduce((a,b)=>a+b,0)}</span>
               </div>
               <div className="flex justify-between text-sm font-semibold text-white">
                 <span>Recursos Alocados</span>
                 <span className="text-[#3AFF8F]">{allocatedResources.length}</span>
               </div>
            </div>
          </div>

          <div className="dashboard-panel px-5 py-5 flex flex-col gap-4 overflow-y-auto max-h-[300px]">
            <h2 className="text-sm font-bold uppercase tracking-widest text-white/40">Histórico</h2>
            <div className="space-y-3">
              {statusHistory.map((h, i) => (
                <div key={i} className="dashboard-panel-soft p-3 rounded-xl border border-white/5">
                  <p className="text-[0.65rem] text-white/40 mb-1">{formatDate(h.changedAt)}</p>
                  <p className="text-[0.8rem] text-white/90">
                    <span className="font-semibold">{h.from ? incidentStatusDisplayNames[h.from as IncidentStatus] : 'Criação'}</span>
                    <span className="mx-2 text-white/20">→</span>
                    <span className="font-semibold text-[#73f5b4]">{incidentStatusDisplayNames[h.to as IncidentStatus]}</span>
                  </p>
                </div>
              ))}
            </div>
          </div>
        </div>
      </section>

      {/* List Panel */}
      <section className="dashboard-panel p-6">
        <h2 className="text-lg font-semibold text-white mb-6">Recursos em Campo</h2>
        <div className="overflow-x-auto">
          <table className="w-full border-separate border-spacing-y-2">
            <thead>
              <tr className="text-[0.65rem] uppercase tracking-widest text-white/40">
                <th className="px-4 py-2 text-left">Identificador</th>
                <th className="px-4 py-2 text-left">Categoria</th>
                <th className="px-4 py-2 text-left">Status Operacional</th>
                <th className="px-4 py-2 text-left">Visto pela última vez</th>
              </tr>
            </thead>
            <tbody>
              {allocatedResources.length === 0 ? (
                <tr><td colSpan={4} className="text-center py-10 text-white/30 border border-dashed border-white/10 rounded-xl">Nenhum recurso designado no momento.</td></tr>
              ) : (
                allocatedResources.map(res => (
                  <tr key={res.id} className="dashboard-panel-soft bg-white/5 border border-white/5">
                    <td className="px-4 py-3 rounded-l-xl font-mono text-sm text-white/90">{res.id.substring(0, 8)}</td>
                    <td className="px-4 py-3 text-sm text-white/70">{resourceTypeDisplayNames[res.type]}</td>
                    <td className="px-4 py-3">
                      <span className={`px-2 py-0.5 rounded-full text-[0.65rem] font-bold ${
                        res.status === OperationalStatus.AVAILABLE ? 'bg-[#3AFF8F]/10 text-[#73f5b4]' : 'bg-[#007AFF]/10 text-[#53b7ff]'
                      }`}>
                        {operationalStatusDisplayNames[res.status]}
                      </span>
                    </td>
                    <td className="px-4 py-3 rounded-r-xl text-sm text-white/50">{formatDate(res.lastStatusChange)}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="dashboard-panel p-6">
        <h2 className="text-lg font-semibold text-white mb-4">Informações Complementares</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
           {[
             { label: 'Latitude', value: incident.latitude.toFixed(6) },
             { label: 'Longitude', value: incident.longitude.toFixed(6) },
             { label: 'Área Estimada', value: incident.estimatedAreaHectares ? `${incident.estimatedAreaHectares} ha` : 'Não informada' },
             { label: 'Unidade Produtiva', value: incident.productiveUnit?.name || 'Geral' },
             { label: 'Código Unidade', value: incident.productiveUnit?.code || '-' },
             { label: 'Confirmado', value: incident.confirmed ? 'Sim' : 'Não', highlight: true }
           ].map((item, idx) => (
             <div key={idx} className="flex justify-between p-3 dashboard-panel-soft rounded-lg border border-white/5">
               <span className="text-white/48 text-[0.75rem]">{item.label}</span>
               <span className={`text-[0.75rem] font-semibold ${item.highlight ? 'text-[#3AFF8F]' : 'text-white/80'}`}>{item.value}</span>
             </div>
           ))}
        </div>
      </section>
    </main>
  );
}
