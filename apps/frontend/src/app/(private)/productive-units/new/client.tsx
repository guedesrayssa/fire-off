"use client";

import { AdvancedMarker, Map, type MapMouseEvent } from "@vis.gl/react-google-maps";
import Link from "next/link";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { AccumulativeWizardStep } from "@/components/ui/accumulative-wizard";
import { Icon } from "@/components/ui/icon";
import { defaultMapCenter, defaultRestrictions } from "@/components/ui/map/default-config";
import { GeoPoint } from "@/types";
import { productiveUnitService } from "@/services/productive-unit.service";

type UnitFormData = {
  name: string;
  code: string;
  areaHectares: number;
  location?: GeoPoint;
};

const fieldClassName =
  "w-full rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-3 text-sm text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50";

function createInitialFormData(): UnitFormData {
  return {
    name: "",
    code: "",
    areaHectares: 0,
    location: undefined,
  };
}

function formatPoint(point?: GeoPoint) {
  if (!point) return "Nenhuma localizacao selecionada";
  return `${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}`;
}

function formatArea(value: number) {
  if (value === 0) return "Nao informada";
  return value.toLocaleString("pt-BR", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }) + " ha";
}

function LocationMap({
  selectedLocation,
  onSelectLocation,
}: {
  selectedLocation?: GeoPoint;
  onSelectLocation: (location: GeoPoint) => void;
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
          mapId="unit-location-map"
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
          {selectedLocation && (
            <AdvancedMarker
              position={{ lat: selectedLocation.latitude, lng: selectedLocation.longitude }}
            >
              <div className="flex h-6 w-6 items-center justify-center rounded-full border-2 border-white bg-amber-500 shadow-lg">
                <div className="h-2.5 w-2.5 rounded-full bg-slate-950" />
              </div>
            </AdvancedMarker>
          )}
        </Map>
      </div>
    </div>
  );
}

export default function NewProductiveUnitClient() {
  const router = useRouter();
  const [formData, setFormData] = useState<UnitFormData>(() => createInitialFormData());
  const [errorMessage, setErrorMessage] = useState("");
  const [currentStep, setCurrentStep] = useState(0);
  const [submitting, setSubmitting] = useState(false);

  function updateFormData<K extends keyof UnitFormData>(field: K, value: UnitFormData[K]) {
    setErrorMessage("");
    setFormData((current) => ({
      ...current,
      [field]: value,
    }));
  }

  const hasLocation = Boolean(formData.location);
  const hasName = formData.name.trim().length > 0;
  const hasCode = formData.code.trim().length > 0;
  const hasArea = formData.areaHectares > 0;
  const hasBasicInfo = hasName && hasCode && hasArea;
  const canFinish = hasLocation && hasBasicInfo;

  const stepUnlocked = [
    true,
    hasLocation,
    hasLocation && hasBasicInfo,
  ];

  function goToStep(stepIndex: number) {
    if (!stepUnlocked[stepIndex]) return;
    setCurrentStep(stepIndex);
    setErrorMessage("");
  }

  function advanceFromLocation() {
    if (!hasLocation) {
      setErrorMessage("Selecione a localizacao no mapa para continuar.");
      return;
    }

    setCurrentStep(1);
    setErrorMessage("");
  }

  function advanceFromInfo() {
    if (!hasName) {
      setErrorMessage("Informe o nome da unidade para continuar.");
      return;
    }
    if (!hasCode) {
      setErrorMessage("Informe o codigo da unidade para continuar.");
      return;
    }
    if (!hasArea) {
      setErrorMessage("Informe a area em hectares para continuar.");
      return;
    }

    setCurrentStep(2);
    setErrorMessage("");
  }

  async function handleSave() {
    if (!canFinish) {
      setErrorMessage("Conclua as etapas obrigatorias antes de criar a unidade.");
      return;
    }

    setSubmitting(true);
    try {
      await productiveUnitService.create({
        name: formData.name.trim(),
        code: formData.code.trim().toUpperCase(),
        latitude: formData.location!.latitude,
        longitude: formData.location!.longitude,
        areaHectares: formData.areaHectares,
      });
      router.push("/productive-units");
    } catch (err: any) {
      setErrorMessage(err.message || "Erro ao salvar unidade produtiva no backend.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="mx-auto w-full max-w-5xl px-6 py-8">
      <div className="space-y-3">
        <Link
          href="/productive-units"
          className="inline-flex items-center gap-2 text-sm text-white/65 transition-colors hover:text-white"
        >
          <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
          Voltar para unidades produtivas
        </Link>

        <div>
          <h1 className="text-4xl font-semibold tracking-tight text-white">
            Criando uma Unidade Produtiva
          </h1>
          <p className="mt-2 text-sm text-white/60">
            Fluxo para cadastrar uma nova unidade produtiva com localizacao geografica.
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
          totalSteps={3}
          title="Selecionar localizacao"
          description="Clique no mapa para marcar a localizacao da unidade produtiva."
          isActive={currentStep === 0}
          isComplete={hasLocation}
          isLocked={false}
          onEdit={() => goToStep(0)}
          summary={
            <div>
              <p className="text-white/45">Localizacao</p>
              <p className="mt-1 font-semibold text-white">{formatPoint(formData.location)}</p>
            </div>
          }
        >
          <div className="mt-5">
            <p className="text-sm text-white/75">
              Selecione a localizacao da unidade produtiva atraves do mapa abaixo.
            </p>

            <LocationMap
              selectedLocation={formData.location}
              onSelectLocation={(location) => updateFormData("location", location)}
            />

            <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
              <p className="text-sm font-semibold text-white">Localizacao selecionada</p>
              <p className="mt-2 text-sm text-white/60">{formatPoint(formData.location)}</p>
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
          totalSteps={3}
          title="Informacoes da unidade"
          description="Defina o nome, codigo e area da unidade produtiva."
          isActive={currentStep === 1}
          isComplete={hasBasicInfo}
          isLocked={!stepUnlocked[1]}
          onEdit={() => goToStep(1)}
          summary={
            <div className="grid gap-3 md:grid-cols-3">
              <div>
                <p className="text-white/45">Nome</p>
                <p className="mt-1 font-semibold text-white">{formData.name}</p>
              </div>
              <div>
                <p className="text-white/45">Codigo</p>
                <p className="mt-1 font-semibold text-white">{formData.code.toUpperCase()}</p>
              </div>
              <div>
                <p className="text-white/45">Area</p>
                <p className="mt-1 font-semibold text-white">{formatArea(formData.areaHectares)}</p>
              </div>
            </div>
          }
        >
          <div className="mt-5 grid gap-5 md:grid-cols-2">
            <div className="md:col-span-2">
              <label className="text-sm font-semibold text-gray-300">Nome da unidade</label>
              <input
                type="text"
                value={formData.name}
                onChange={(event) => updateFormData("name", event.target.value)}
                placeholder="Ex: Fazenda Sao Pedro"
                className={`${fieldClassName} mt-2`}
              />
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-300">Codigo</label>
              <input
                type="text"
                value={formData.code}
                onChange={(event) => updateFormData("code", event.target.value.toUpperCase())}
                placeholder="Ex: UP-001"
                className={`${fieldClassName} mt-2`}
              />
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-300">Area (hectares)</label>
              <input
                type="number"
                step="any"
                min="0"
                value={formData.areaHectares || ""}
                onChange={(event) => updateFormData("areaHectares", parseFloat(event.target.value) || 0)}
                placeholder="Ex: 1500.00"
                className={`${fieldClassName} mt-2`}
              />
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
              onClick={advanceFromInfo}
              className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
            >
              Continuar
            </button>
          </div>
        </AccumulativeWizardStep>

        <AccumulativeWizardStep
          stepNumber={3}
          totalSteps={3}
          title="Confirmacao"
          description="Revise os dados registrados antes de criar a unidade produtiva."
          isActive={currentStep === 2}
          isComplete={false}
          isLocked={!stepUnlocked[2]}
        >
          <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
            <p className="text-sm text-white/70">
              Informacoes registradas. A unidade produtiva esta pronta para ser criada.
            </p>

            <div className="mt-4 grid gap-3 md:grid-cols-2">
              <div>
                <p className="text-white/45">Nome</p>
                <p className="mt-1 text-white">{formData.name}</p>
              </div>
              <div>
                <p className="text-white/45">Codigo</p>
                <p className="mt-1 text-white">{formData.code.toUpperCase()}</p>
              </div>
              <div>
                <p className="text-white/45">Localizacao</p>
                <p className="mt-1 text-white">{formatPoint(formData.location)}</p>
              </div>
              <div>
                <p className="text-white/45">Area</p>
                <p className="mt-1 text-white">{formatArea(formData.areaHectares)}</p>
              </div>
            </div>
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

            <div className="flex items-center gap-3">
              <Link
                href="/productive-units"
                className="inline-flex items-center rounded-3xl px-5 py-3 text-sm font-semibold text-gray-300 transition-colors hover:text-white"
              >
                Cancelar
              </Link>
              <button
                type="button"
                onClick={handleSave}
                disabled={!canFinish || submitting}
                className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {submitting ? "Salvando..." : "Criar unidade"}
              </button>
            </div>
          </div>
        </AccumulativeWizardStep>
      </section>
    </main>
  );
}
