"use client";

import Link from "next/link";
import { useState } from "react";
import { useRouter } from "next/navigation";
import { AccumulativeWizardStep } from "@/components/ui/accumulative-wizard";
import { Icon } from "@/components/ui/icon";
import { LocationPicker } from "@/components/ui/location-picker";
import { GeoPoint } from "@/types";
import { baseStationService } from "@/services/base-station.service";

type BaseFormData = {
  name: string;
  location?: GeoPoint;
};

const fieldClassName =
  "w-full rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-3 text-sm text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50";

function createInitialFormData(): BaseFormData {
  return {
    name: "",
    location: undefined,
  };
}

function formatPoint(point?: GeoPoint) {
  if (!point) return "Nenhuma localizacao selecionada";
  return `${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}`;
}

export default function NewBaseClient() {
  const router = useRouter();
  const [formData, setFormData] = useState<BaseFormData>(() => createInitialFormData());
  const [errorMessage, setErrorMessage] = useState("");
  const [currentStep, setCurrentStep] = useState(0);
  const [submitting, setSubmitting] = useState(false);

  function updateFormData<K extends keyof BaseFormData>(field: K, value: BaseFormData[K]) {
    setErrorMessage("");
    setFormData((current) => ({
      ...current,
      [field]: value,
    }));
  }

  const hasLocation = Boolean(formData.location);
  const hasName = formData.name.trim().length > 0;
  const canFinish = hasLocation && hasName;

  const stepUnlocked = [
    true,
    hasLocation,
    hasLocation && hasName,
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
      setErrorMessage("Informe o nome da base para continuar.");
      return;
    }

    setCurrentStep(2);
    setErrorMessage("");
  }

  async function handleSave() {
    if (!canFinish) {
      setErrorMessage("Conclua as etapas obrigatorias antes de criar a base.");
      return;
    }

    setSubmitting(true);
    try {
      await baseStationService.create({
        name: formData.name.trim(),
        latitude: formData.location!.latitude,
        longitude: formData.location!.longitude,
      });
      router.push("/bases");
    } catch (err: any) {
      setErrorMessage(err.message || "Erro ao salvar base no backend.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className="mx-auto w-full max-w-5xl px-6 py-8">
      <div className="space-y-3">
        <Link
          href="/bases"
          className="inline-flex items-center gap-2 text-sm text-white/65 transition-colors hover:text-white"
        >
          <Icon name="ChevronDownOutlined" size={16} className="rotate-90" />
          Voltar para bases
        </Link>

        <div>
          <h1 className="text-4xl font-semibold tracking-tight text-white">
            Criando uma Base
          </h1>
          <p className="mt-2 text-sm text-white/60">
            Fluxo para cadastrar uma nova base de operacoes com localizacao geografica.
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
          description="Selecione no mapa ou preencha as coordenadas manualmente."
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
          <LocationPicker
            mapId="base-location-map"
            selectedLocation={formData.location}
            onSelectLocation={(location) => updateFormData("location", location)}
            markerColor="emerald"
          />

          <div className="mt-5 flex justify-end">
            <button
              type="button"
              onClick={advanceFromLocation}
              className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
            >
              Continuar
            </button>
          </div>
        </AccumulativeWizardStep>

        <AccumulativeWizardStep
          stepNumber={2}
          totalSteps={3}
          title="Informacoes da base"
          description="Defina o nome da base de operacoes."
          isActive={currentStep === 1}
          isComplete={hasName}
          isLocked={!stepUnlocked[1]}
          onEdit={() => goToStep(1)}
          summary={
            <div>
              <p className="text-white/45">Nome</p>
              <p className="mt-1 font-semibold text-white">{formData.name}</p>
            </div>
          }
        >
          <div className="mt-5">
            <label className="text-sm font-semibold text-gray-300">Nome da base</label>
            <input
              type="text"
              value={formData.name}
              onChange={(event) => updateFormData("name", event.target.value)}
              placeholder="Ex: Base Central"
              className={`${fieldClassName} mt-2`}
            />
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
          description="Revise os dados registrados antes de criar a base."
          isActive={currentStep === 2}
          isComplete={false}
          isLocked={!stepUnlocked[2]}
        >
          <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
            <p className="text-sm text-white/70">
              Informacoes registradas. A base esta pronta para ser criada.
            </p>

            <div className="mt-4 grid gap-3 md:grid-cols-2">
              <div>
                <p className="text-white/45">Nome</p>
                <p className="mt-1 text-white">{formData.name}</p>
              </div>
              <div>
                <p className="text-white/45">Localizacao</p>
                <p className="mt-1 text-white">{formatPoint(formData.location)}</p>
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
                href="/bases"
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
                {submitting ? "Salvando..." : "Criar base"}
              </button>
            </div>
          </div>
        </AccumulativeWizardStep>
      </section>
    </main>
  );
}
