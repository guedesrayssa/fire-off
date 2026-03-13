'use client';

import { Map, type MapMouseEvent } from '@vis.gl/react-google-maps';
import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { defaultMapCenter, defaultRestrictions } from '@/components/ui/map';
import type { GeoPoint } from '@/types/geo';
import type { MockOccurrence } from '@/data';
import { loadOccurrences, saveOccurrences } from '../../store';
import { IncidentStatus } from '@/types';
import { useEffect } from 'react';

export default function EditOccurrenceClient({ occurrenceId }: { occurrenceId: string }) {
  const router = useRouter();

  const [currentStep, setCurrentStep] = useState(1);
  const [location, setLocation] = useState<GeoPoint | null>(null);

  const [channels, setChannels] = useState<{
    whatsapp: boolean;
    satellite: boolean;
    radio: boolean;
  }>({
    whatsapp: false,
    satellite: false,
    radio: false,
  });

  const [confirmed, setConfirmed] = useState<boolean | null>(null);

  useEffect(() => {
    const allOccurrences = loadOccurrences();
    const occurrence = allOccurrences.find((o: MockOccurrence) => o.id === occurrenceId);
    if (occurrence) {
      if (occurrence.centerLocation) {
        setLocation({
          latitude: occurrence.centerLocation.lat,
          longitude: occurrence.centerLocation.lng
        });
      }
      setConfirmed(occurrence.currentStatus === IncidentStatus.IN_PROGRESS || occurrence.currentStatus === IncidentStatus.SOLVED);
      setChannels({ whatsapp: true, satellite: false, radio: true });
      setCurrentStep(4);
    }
  }, [occurrenceId]);

  const handleMapClick = (e: MapMouseEvent) => {
    if (e.detail.latLng) {
      setLocation({
        latitude: e.detail.latLng.lat,
        longitude: e.detail.latLng.lng,
      });
      setCurrentStep(2);
    }
  };

  const handleChannelToggle = (ch: keyof typeof channels) => {
    setChannels((prev) => {
      const next = { ...prev, [ch]: !prev[ch] };
      if (next.whatsapp || next.satellite || next.radio) {
        if (currentStep < 3) setCurrentStep(3);
      } else {
        setCurrentStep(2);
      }
      return next;
    });
  };

  const handleConfirmedToggle = (val: boolean) => {
    setConfirmed(val);
    if (currentStep < 4) setCurrentStep(4);
  };

  const submitOccurrence = () => {
    const allOccurrences = loadOccurrences();
    const index = allOccurrences.findIndex((o: MockOccurrence) => o.id === occurrenceId);
    
    if (index >= 0) {
      const occ = allOccurrences[index];
      occ.centerLocation = location
        ? { lat: location.latitude, lng: location.longitude }
        : occ.centerLocation;
      
      const newStatus = confirmed ? IncidentStatus.IN_PROGRESS : IncidentStatus.OPEN;
      if (occ.currentStatus !== newStatus) {
         occ.currentStatus = newStatus;
         occ.statusHistory.push(newStatus);
         occ.level = confirmed ? 5 : 2;
         occ.riskFactor = confirmed ? 4.5 : 1.2;
         occ.resourceDemands = confirmed ? { Caminhões: 2 } : {};
      }
      saveOccurrences(allOccurrences);
    }
    
    router.push('/occurrences');
  };

  const Step = ({
    num,
    title,
    children,
  }: {
    num: number;
    title: string;
    children: React.ReactNode;
  }) => {
    const isCompleted = currentStep > num;
    const isActive = currentStep === num;
    const isLocked = currentStep < num;

    return (
      <div
        className={`relative flex gap-6 ${
          isLocked ? 'pointer-events-none opacity-40' : ''
        }`}
      >
        {num < 4 && (
          <div className="absolute bottom-0 left-[17px] top-[44px] w-[2px] bg-slate-700/60 z-0" />
        )}

        <div
          className={`relative z-10 flex h-[36px] w-[36px] shrink-0 items-center justify-center rounded-full text-base font-bold transition-all duration-300 ${
            isActive
              ? 'border-2 border-[#25b583] bg-transparent text-[#25b583] shadow-[0_0_12px_rgba(37,181,131,0.25)]'
              : isCompleted
                ? 'border-2 border-[#25b583] bg-[#25b583] text-[#0f172a] shadow-[0_0_12px_rgba(37,181,131,0.25)]'
                : 'border-2 border-slate-700/60 bg-transparent text-[#6b7280]'
          }`}
        >
          {num}
        </div>

        <div className="flex-1 pb-10 pt-1.5">
          <h2
            className={`text-lg font-bold tracking-tight mb-4 transition-colors ${
              isActive || isCompleted ? 'text-gray-200' : 'text-gray-500'
            }`}
          >
            {title}
          </h2>
          {children}
        </div>
      </div>
    );
  };

  return (
    <div className="w-full max-w-4xl rounded-2xl bg-[#1A2332] p-8 lg:p-12 shadow-xl border border-gray-800">
      <Step num={1} title="Selecione a localização estimada da ocorrência">
        {currentStep === 1 ? (
          <div className="h-[360px] w-full mt-2 overflow-hidden rounded-[18px] border border-gray-700/50 relative">
            <Map
              mapId="occurrence-creation-map"
              defaultZoom={11}
              defaultCenter={defaultMapCenter}
              mapTypeId="satellite"
              disableDefaultUI={true}
              zoomControl={true}
              gestureHandling="greedy"
              restriction={defaultRestrictions}
              onClick={handleMapClick}
            />
          </div>
        ) : (
          <p className="text-gray-500 font-semibold mb-2">
            R:{' '}
            {location
              ? `Próximo à marcação (${location.latitude.toFixed(2)}, ${location.longitude.toFixed(2)})`
              : 'Não definida'}
          </p>
        )}
      </Step>

      <Step num={2} title="Em quais canais vocês receberam esta ocorrência?">
        <div className="flex flex-col gap-3">
          {(
            [
              ['whatsapp', 'WhatsApp'],
              ['satellite', 'Satélite'],
              ['radio', 'Rádio'],
            ] as const
          ).map(([key, label]) => (
            <label
              key={key}
              className="flex items-center gap-3 cursor-pointer select-none text-gray-400 hover:text-gray-200 w-fit"
            >
              <div
                className={`flex h-5 w-5 items-center justify-center rounded-md border text-background transition-colors ${
                  channels[key]
                    ? 'border-[#25b583] bg-[#25b583]'
                    : 'border-gray-600 bg-transparent'
                }`}
              >
                {channels[key] && (
                  <svg width="12" height="10" viewBox="0 0 12 10" fill="none">
                    <path
                      d="M1 5L4.5 8.5L11 1.5"
                      stroke="currentColor"
                      strokeWidth="2"
                      strokeLinecap="round"
                      strokeLinejoin="round"
                    />
                  </svg>
                )}
              </div>
              <input
                type="checkbox"
                className="hidden"
                checked={channels[key]}
                onChange={() => handleChannelToggle(key)}
              />
              <span
                className={`text-sm ${
                  channels[key] ? 'text-gray-300' : 'text-gray-500'
                }`}
              >
                {label}
              </span>
            </label>
          ))}
        </div>
      </Step>

      <Step num={3} title="O fogo já foi confirmado?">
        <div className="flex flex-col gap-3">
          {(
            [
              [true, 'Sim'],
              [false, 'Não'],
            ] as const
          ).map(([val, label]) => (
            <label
              key={label}
              className="flex items-center gap-3 cursor-pointer select-none w-fit"
            >
              <div
                className={`flex h-[18px] w-[18px] items-center justify-center rounded-full border transition-colors ${
                  confirmed === val ? 'border-[#25b583]' : 'border-gray-600'
                }`}
              >
                {confirmed === val && (
                  <div className="h-2.5 w-2.5 rounded-full bg-[#25b583]" />
                )}
              </div>
              <input
                type="radio"
                name="fogo-confirmado"
                className="hidden"
                checked={confirmed === val}
                onChange={() => handleConfirmedToggle(val)}
              />
              <span
                className={`text-sm ${
                  confirmed === val ? 'text-gray-300' : 'text-gray-500'
                }`}
              >
                {label}
              </span>
            </label>
          ))}
        </div>
      </Step>

      <Step num={4} title="Confirmação">
        <div className="max-w-md">
          <p className="mb-4 text-sm font-semibold text-gray-200">
            {confirmed
              ? 'O sistema executará uma análise de risco na região; Em seguida, alocará a demanda conforme o nível de gravidade da ocorrência.'
              : 'O fogo ainda não foi confirmado; o sistema executará uma análise de risco na região enquanto isso.'}
          </p>

          <button
            onClick={submitOccurrence}
            className={`px-6 py-2.5 rounded-md font-semibold text-white transition-colors cursor-pointer ${
              confirmed
                ? 'bg-[#D32F2F] hover:bg-[#B71C1C]'
                : 'bg-[#00937a] hover:bg-[#007f6b]'
            }`}
          >
            Salvar Alterações
          </button>

          <p className="mt-4 text-xs font-medium text-gray-600">
            Lembre-se de manter o status da ocorrência atualizado.
          </p>
        </div>
      </Step>
    </div>
  );
}
