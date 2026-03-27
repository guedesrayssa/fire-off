"use client";

import { AdvancedMarker, Map, type MapMouseEvent } from "@vis.gl/react-google-maps";
import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import { AccumulativeWizardStep } from "@/components/ui/accumulative-wizard";
import { Icon } from "@/components/ui/icon";
import { defaultMapCenter, defaultRestrictions } from "@/components/ui/map/default-config";
import { GeoPoint, BaseStationResponseDTO } from '@/types';
import { resourceService } from "@/services/resource.service";
import { baseService } from "@/services/base.service";
import { statusBadges, typeBadges } from "../typesBadge";
import {
  kindToResourceType,
  resourceStatuses,
  resourceTypeLabels,
  resourceTypes,
  ufs,
  type ResourceOld,
  type ResourceStatus,
  type ResourceType,
  type UF,
} from "../types";

type Resource = ResourceOld & {
  location?: GeoPoint;
  linkedBaseId?: string;
};

type NewResourceClientProps = {
  initialEditId?: string;
};

type BaseMapOption = {
  id: string;
  name: string;
  location: GeoPoint;
};

const fieldClassName =
  "w-full rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-3 text-sm text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50";

function createInitialResource(): Resource {
  const kind = resourceTypes[0];

  return {
    id: "",
    name: "",
    kind,
    type: kindToResourceType(kind),
    uf: "SP",
    baseName: "",
    status: resourceStatuses[1],
  };
}

function formatPoint(point?: GeoPoint) {
  if (!point) return "Nenhuma localizacao selecionada";
  return `${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}`;
}

function buildBaseMapOptions(baseOptions: BaseStationResponseDTO[]): BaseMapOption[] {
  return baseOptions.map((base) => ({
    id: base.id,
    name: base.name,
    location: {
      latitude: base.latitude || 0,
      longitude: base.longitude || 0,
    },
  }));
}

function ResourceLocationMap({
  bases,
  selectedLocation,
  selectedBaseId,
  onSelectLocation,
  onSelectBase,
}: {
  bases: BaseMapOption[];
  selectedLocation?: GeoPoint;
  selectedBaseId?: string;
  onSelectLocation: (location: GeoPoint) => void;
  onSelectBase: (baseId: string) => void;
}) {
  function handleMapClick(event: MapMouseEvent) {
    if (!event.detail.latLng) return;

    onSelectLocation({
      latitude: event.detail.latLng.lat,
      longitude: event.detail.latLng.lng,
    });
  }

  return (
    <div className="mt-5 overflow-hidden rounded-[18px] border border-white/10">
      <div className="h-90 w-full bg-[#182334]">
        <Map
          mapId="resource-location-map"
          defaultZoom={11}
          defaultCenter={defaultMapCenter}
          mapTypeId="satellite"
          disableDefaultUI={true}
          zoomControl={true}
          streetViewControl={false}
          fullscreenControl={false}
          mapTypeControl={false}
          gestureHandling="greedy"
          restriction={defaultRestrictions}
          onClick={handleMapClick}
        >
          {!selectedLocation &&
            bases.map((base) => (
              <AdvancedMarker
                key={base.id}
                position={{ lat: base.location.latitude, lng: base.location.longitude }}
                onClick={() => onSelectBase(base.id)}
              >
                <div
                  className={`rounded-full border px-3 py-1 text-xs font-semibold shadow-lg ${
                    selectedBaseId === base.id
                      ? "border-emerald-400 bg-emerald-500 text-slate-950"
                      : "border-white/20 bg-[#243247] text-white"
                  }`}
                >
                  {base.name}
                </div>
              </AdvancedMarker>
            ))}

          {selectedLocation && (
            <AdvancedMarker
              position={{ lat: selectedLocation.latitude, lng: selectedLocation.longitude }}
            >
              <div className="flex h-5 w-5 items-center justify-center rounded-full border-2 border-white bg-emerald-500 shadow-lg">
                <div className="h-2 w-2 rounded-full bg-slate-950" />
              </div>
            </AdvancedMarker>
          )}
        </Map>
      </div>
    </div>
  );
}

export default function NewResourceClient({ initialEditId = "" }: NewResourceClientProps) {
  const router = useRouter();
  const editId = initialEditId.trim();
  const [resource, setResource] = useState<Resource>(() => createInitialResource());
  const [errorMessage, setErrorMessage] = useState("");
  const [isEditing, setIsEditing] = useState(false);
  const [currentStep, setCurrentStep] = useState(0);
  const [bases, setBases] = useState<BaseStationResponseDTO[]>([]);

  useEffect(() => {
    async function loadBases() {
        try {
            const data = await baseService.findAll();
            setBases(data);
        } catch (err) {
            console.error(err);
        }
    }
    loadBases();
  }, []);

  const mapBases = useMemo(() => buildBaseMapOptions(bases), [bases]);

  useEffect(() => {
    if (!editId) {
        setResource(createInitialResource());
        setIsEditing(false);
        setCurrentStep(0);
        setErrorMessage("");
        return;
    }

    async function loadEditData() {
        try {
            const existingResource = await resourceService.findById(editId);
            const matchedBase = mapBases.find((base) => base.id === existingResource.baseStationId);

            let kind: "PLANE" | "HELICOPTER" | "TRUCK" = "TRUCK";
            if (existingResource.type === 'AIRPLANE') kind = 'PLANE';
            else if (existingResource.type === 'HELICOPTER') kind = 'HELICOPTER';
            else if (existingResource.type === 'WATER_TRUCK') kind = 'TRUCK';

            setResource({
                id: existingResource.id,
                name: existingResource.name,
                kind: kind,
                type: existingResource.type as any,
                status: existingResource.status as any,
                uf: "SP",
                baseName: matchedBase?.name || "",
                location: existingResource.latitude ? { latitude: existingResource.latitude, longitude: existingResource.longitude! } : undefined,
                linkedBaseId: existingResource.baseStationId || undefined
            });
            setIsEditing(true);
            setCurrentStep(0);
            setErrorMessage("");
        } catch (err) {
            setErrorMessage("O recurso solicitado nao foi encontrado.");
            setIsEditing(false);
            setResource(createInitialResource());
            setCurrentStep(0);
        }
    }
    loadEditData();
  }, [editId, mapBases]);

  function updateResource<K extends keyof Resource>(field: K, value: Resource[K]) {
    setErrorMessage("");
    setResource((currentValue: Resource) => ({
      ...currentValue,
      [field]: value,
    }));
  }

  function selectBase(baseId: string) {
    const selectedBase = mapBases.find((base) => base.id === baseId);
    if (!selectedBase) return;

    setErrorMessage("");
    setResource((currentValue: Resource) => ({
      ...currentValue,
      linkedBaseId: selectedBase.id,
      baseName: selectedBase.name,
      location: currentValue.location ?? selectedBase.location,
    }));
  }

  const normalizedId = resource.id.trim().toUpperCase();
  const hasLocation = Boolean(resource.location);
  const hasBase = resource.baseName.trim().length > 0;
  const hasIdentification = normalizedId.length > 0;
  const canFinish = hasLocation && hasBase && hasIdentification;

  const stepUnlocked = [
    true,
    hasLocation && hasBase,
    hasLocation && hasBase && hasIdentification,
    hasLocation && hasBase && hasIdentification && Boolean(resource.status),
  ];

  function goToStep(stepIndex: number) {
    if (!stepUnlocked[stepIndex]) return;
    setCurrentStep(stepIndex);
    setErrorMessage("");
  }

  function advanceFromLocation() {
    if (!hasLocation || !hasBase) {
      setErrorMessage("Selecione a localizacao no mapa e vincule uma base para continuar.");
      return;
    }

    setCurrentStep(1);
    setErrorMessage("");
  }

  function advanceFromIdentification() {
    if (!hasIdentification) {
      setErrorMessage("Informe o identificador do recurso para continuar.");
      return;
    }

    setCurrentStep(2);
    setErrorMessage("");
  }

  function advanceFromStatus() {
    setCurrentStep(3);
    setErrorMessage("");
  }

  async function handleSave() {
    if (!canFinish) {
      setErrorMessage("Conclua as etapas obrigatorias antes de criar o recurso.");
      return;
    }

    try {
        await resourceService.create({
            name: normalizedId,
            type: resource.type as any,
            baseStationId: resource.linkedBaseId || "",
            latitude: resource.location?.latitude || 0,
            longitude: resource.location?.longitude || 0
        });
        router.push("/resources");
    } catch (err: any) {
        setErrorMessage(err.message || "Erro ao salvar recurso no backend.");
    }
  }

  return (
    <main className="mx-auto w-full max-w-5xl px-6 py-8">
      <div className="space-y-3">
        <Link
          href="/resources"
          className="inline-flex items-center gap-2 text-sm text-white/65 transition-colors hover:text-white"
        >
          <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
          Voltar para recursos
        </Link>

        <div>
          <h1 className="text-4xl font-semibold tracking-tight text-white">
            {isEditing ? "Editando Recurso" : "Criando um Recurso"}
          </h1>
          <p className="mt-2 text-sm text-white/60">
            Fluxo acumulativo para cadastrar localizacao, base vinculada e dados operacionais.
          </p>
        </div>
      </div>

      <section className="mt-6 rounded-[18px] border border-white/50 bg-[#2A3B54] p-6 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
        {errorMessage && (
          <div className="mb-6 rounded-xl border border-[#FF5C5C]/40 bg-[#FF5C5C]/10 px-4 py-3 text-sm text-[#FFD6D6]">
            {errorMessage}
          </div>
        )}

        <AccumulativeWizardStep
          stepNumber={1}
          totalSteps={4}
          title="Selecionar localizacao"
          description="Clique no mapa para marcar a localizacao do recurso e escolha uma base da lista. A base vinculada e a localizacao sao independentes."
          isActive={currentStep === 0}
          isComplete={hasLocation && hasBase}
          isLocked={false}
          onEdit={() => goToStep(0)}
          summary={
            <div className="grid gap-3 md:grid-cols-2">
              <div>
                <p className="text-white/45">Localizacao</p>
                <p className="mt-1 font-semibold text-white">{formatPoint(resource.location)}</p>
              </div>
              <div>
                <p className="text-white/45">Base vinculada</p>
                <p className="mt-1 font-semibold text-white">{resource.baseName}</p>
              </div>
            </div>
          }
        >
          <div className="mt-5">
            <p className="text-sm text-white/75">
              Selecione a localizacao do recurso atraves do mapa abaixo.
            </p>

            <ResourceLocationMap
              bases={mapBases}
              selectedLocation={resource.location}
              selectedBaseId={resource.linkedBaseId}
              onSelectLocation={(location) => updateResource("location", location)}
              onSelectBase={selectBase}
            />

            <div className="mt-5 grid gap-4 lg:grid-cols-[minmax(0,1fr)_280px]">
              <div className="rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
                <p className="text-sm font-semibold text-white">Localizacao selecionada</p>
                <p className="mt-2 text-sm text-white/60">{formatPoint(resource.location)}</p>
              </div>

              <div className="rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
                <p className="text-sm font-semibold text-white">Base vinculada</p>
                <p className="mt-2 text-sm text-white/60">
                  {resource.baseName || "Selecione uma base na lista abaixo."}
                </p>
              </div>
            </div>

            <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] p-4">
              <div className="flex items-center justify-between gap-3">
                <div>
                  <p className="text-sm font-semibold text-white">Bases disponiveis no mapa</p>
                  <p className="mt-1 text-sm text-white/55">
                    Selecionar uma base no mapa tambem preenche a localizacao. Depois de marcar uma localizacao, escolha a base apenas por esta lista.
                  </p>
                </div>
                <span className="rounded-full border border-white/10 px-3 py-1 text-xs font-semibold uppercase tracking-[0.16em] text-white/50">
                  {mapBases.length} bases
                </span>
              </div>

              <div className="mt-4 grid gap-3 md:grid-cols-2">
                {mapBases.map((base) => (
                  <label
                    key={base.id}
                    className={`flex cursor-pointer items-start gap-3 rounded-[15px] border px-4 py-3 transition-colors ${
                      resource.linkedBaseId === base.id
                        ? "border-emerald-500/40 bg-emerald-500/10"
                        : "border-white/10 bg-[#243247] hover:border-white/20"
                    }`}
                  >
                    <input
                      type="radio"
                      name="linked-base"
                      checked={resource.linkedBaseId === base.id}
                      onChange={() => selectBase(base.id)}
                      className="mt-1 h-4 w-4 accent-emerald-500"
                    />
                    <span className="min-w-0">
                      <span className="block text-sm font-semibold text-white">{base.name}</span>
                      <span className="mt-1 block text-xs text-white/50">
                        {formatPoint(base.location)}
                      </span>
                    </span>
                  </label>
                ))}
              </div>
            </div>

            <div className="mt-5 flex justify-end">
              <button
                type="button"
                onClick={advanceFromLocation}
                className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
              >
                Continuar
              </button>
            </div>
          </div>
        </AccumulativeWizardStep>

        <AccumulativeWizardStep
          stepNumber={2}
          totalSteps={4}
          title="Informacoes do recurso"
          description="Defina o identificador principal e o tipo operacional do recurso."
          isActive={currentStep === 1}
          isComplete={hasIdentification}
          isLocked={!stepUnlocked[1]}
          onEdit={() => goToStep(1)}
          summary={
            <div className="grid gap-3 md:grid-cols-3">
              <div>
                <p className="text-white/45">Identificador</p>
                <p className="mt-1 font-semibold text-white">{resource.id}</p>
              </div>
              <div>
                <p className="text-white/45">Tipo</p>
                <div className="mt-2">{typeBadges[resource.kind]}</div>
              </div>
              <div>
                <p className="text-white/45">UF</p>
                <p className="mt-1 font-semibold text-white">{resource.uf}</p>
              </div>
            </div>
          }
        >
          <div className="mt-5 grid gap-5 md:grid-cols-3">
            <div className="md:col-span-2">
              <label className="text-sm font-semibold text-gray-300">Identificador</label>
              <input
                type="text"
                value={resource.id}
                onChange={(event) => updateResource("id", event.target.value.toUpperCase())}
                placeholder="Ex: PLN-021"
                className={`${fieldClassName} mt-2`}
              />
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-300">UF</label>
              <select
                value={resource.uf}
                onChange={(event) => updateResource("uf", event.target.value as UF)}
                className={`${fieldClassName} mt-2`}
              >
                {ufs.map((uf) => (
                  <option key={uf} value={uf}>
                    {uf}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="mt-5">
            <p className="text-sm font-semibold text-gray-300">Tipo do recurso</p>
            <div className="mt-3 grid gap-3 md:grid-cols-3">
              {resourceTypes.map((type) => (
                <label
                  key={type}
                  className={`flex cursor-pointer items-center gap-3 rounded-[15px] border px-4 py-3 transition-colors ${
                    resource.kind === type
                      ? "border-emerald-500/40 bg-emerald-500/10"
                      : "border-white/10 bg-[#202C3F] hover:border-white/20"
                  }`}
                >
                  <input
                    type="radio"
                    name="resource-type"
                    checked={resource.kind === type}
                    onChange={() => {
                      updateResource("kind", type as ResourceType);
                      updateResource("type", kindToResourceType(type as ResourceType));
                    }}
                    className="h-4 w-4 accent-emerald-500"
                  />
                  <span className="flex flex-col gap-1">
                    <span className="text-sm font-semibold text-white">{resourceTypeLabels[type]}</span>
                    <span className="text-xs text-white/45">Categoria operacional do recurso.</span>
                  </span>
                </label>
              ))}
            </div>
          </div>

          <div className="mt-5 flex items-center justify-between gap-3">
            <button
              type="button"
              onClick={() => goToStep(0)}
              className="inline-flex items-center gap-2 rounded-3xl border border-white/10 px-4 py-2 text-sm font-semibold text-gray-300 transition-colors hover:border-white/20 hover:text-white"
            >
              <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
              Voltar
            </button>

            <button
              type="button"
              onClick={advanceFromIdentification}
              className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
            >
              Continuar
            </button>
          </div>
        </AccumulativeWizardStep>

        <AccumulativeWizardStep
          stepNumber={3}
          totalSteps={4}
          title="Status inicial"
          description="Defina como o recurso entra no sistema imediatamente apos a criacao."
          isActive={currentStep === 2}
          isComplete={stepUnlocked[2]}
          isLocked={!stepUnlocked[2]}
          onEdit={() => goToStep(2)}
          summary={
            <div>
              <p className="text-white/45">Status selecionado</p>
              <div className="mt-2">{statusBadges[resource.status]}</div>
            </div>
          }
        >
          <div className="mt-5 grid gap-3">
            {resourceStatuses.map((status) => (
              <label
                key={status}
                className={`flex cursor-pointer items-center gap-3 rounded-[15px] border px-4 py-3 transition-colors ${
                  resource.status === status
                    ? "border-emerald-500/40 bg-emerald-500/10"
                    : "border-white/10 bg-[#202C3F] hover:border-white/20"
                }`}
              >
                <input
                  type="radio"
                  name="resource-status"
                  checked={resource.status === status}
                  onChange={() => updateResource("status", status)}
                  className="h-4 w-4 accent-emerald-500"
                />
                <span>{statusBadges[status]}</span>
              </label>
            ))}
          </div>

          <div className="mt-5 flex items-center justify-between gap-3">
            <button
              type="button"
              onClick={() => goToStep(1)}
              className="inline-flex items-center gap-2 rounded-3xl border border-white/10 px-4 py-2 text-sm font-semibold text-gray-300 transition-colors hover:border-white/20 hover:text-white"
            >
              <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
              Voltar
            </button>

            <button
              type="button"
              onClick={advanceFromStatus}
              className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
            >
              Continuar
            </button>
          </div>
        </AccumulativeWizardStep>

        <AccumulativeWizardStep
          stepNumber={4}
          totalSteps={4}
          title="Confirmacao"
          description="Revise os dados registrados antes de criar o recurso."
          isActive={currentStep === 3}
          isComplete={false}
          isLocked={!stepUnlocked[3]}
        >
          <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
            <p className="text-sm text-white/70">
              Informacoes registradas. O recurso esta pronto para ser criado.
            </p>

            <div className="mt-4 grid gap-3 md:grid-cols-2">
              <div>
                <p className="text-white/45">Recurso</p>
                <p className="mt-1 text-white">{normalizedId}</p>
              </div>
              <div>
                <p className="text-white/45">Base vinculada</p>
                <p className="mt-1 text-white">{resource.baseName}</p>
              </div>
              <div>
                <p className="text-white/45">Localizacao</p>
                <p className="mt-1 text-white">{formatPoint(resource.location)}</p>
              </div>
              <div>
                <p className="text-white/45">Status inicial</p>
                <div className="mt-2">{statusBadges[resource.status]}</div>
              </div>
            </div>
          </div>

          <div className="mt-5 flex items-center justify-between gap-3">
            <button
              type="button"
              onClick={() => goToStep(2)}
              className="inline-flex items-center gap-2 rounded-3xl border border-white/10 px-4 py-2 text-sm font-semibold text-gray-300 transition-colors hover:border-white/20 hover:text-white"
            >
              <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
              Voltar
            </button>

            <div className="flex items-center gap-3">
              <Link
                href="/resources"
                className="inline-flex items-center rounded-3xl px-5 py-3 text-sm font-semibold text-gray-300 transition-colors hover:text-white"
              >
                Cancelar
              </Link>
              <button
                type="button"
                onClick={handleSave}
                disabled={!canFinish}
                className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {isEditing ? "Salvar recurso" : "Criar recurso"}
              </button>
            </div>
          </div>

          <p className="mt-3 text-xs text-white/45">
            O recurso sera registrado localmente no fluxo atual. A vinculacao com backend continua desacoplada.
          </p>
        </AccumulativeWizardStep>
      </section>
    </main>
  );
}
