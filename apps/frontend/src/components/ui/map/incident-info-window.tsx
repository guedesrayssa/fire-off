import { type IncidentDisplay } from './default-config';
import { incidentStatusDisplayNames } from '@/types';

interface IncidentInfoWindowProps {
  incidentDisplay: IncidentDisplay;
  headerColor?: string;
  onClose: () => void;
  onViewDetails?: () => void;
}

export const IncidentInfoWindow = ({
  incidentDisplay,
  headerColor = '#0AB9FF',
  onClose,
  onViewDetails,
}: IncidentInfoWindowProps) => {
  const { incident, activeTimeFormatted, resourceCounts, suggestedBases } =
    incidentDisplay;

  return (
    <div className="absolute top-1/2 right-0 -translate-y-1/2 bg-[#374357] rounded-l-2xl shadow-xl w-112.5 z-10 overflow-hidden">
      <div
        className="px-6 py-5 text-center"
        style={{ backgroundColor: headerColor + 'bb' }}
      >
        <h2 className="text-white text-xl font-semibold">
          Ocorrência #{incident.id}
        </h2>
      </div>

      <div className="p-6 space-y-5">
        <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
          <div className="text-gray-300">Status</div>
          <div className="text-white font-medium">
            {incidentStatusDisplayNames[incident.status]}
          </div>

          <div className="text-gray-300">Nível de Severidade</div>
          <div className="text-white font-medium">{incident.level}</div>

          <div className="text-gray-300">Unidade Produtiva</div>
          <div className="text-white font-medium">{incident.productiveUnit?.name ?? 'N/A'}</div>

          <div className="text-gray-300">Tempo de atividade</div>
          <div className="text-white font-medium">{activeTimeFormatted}</div>

          {incident.estimatedAreaHectares && (
            <>
              <div className="text-gray-300">Área estimada</div>
              <div className="text-white font-medium">
                {incident.estimatedAreaHectares.toFixed(1)} ha
              </div>
            </>
          )}

          <div className="text-gray-300">Fator de risco</div>
          <div className="text-white font-medium">
            {(incident.riskFactor * 100).toFixed(0)}%
          </div>
        </div>

        <div className="pt-4">
          <h3 className="text-[#4ADE80] font-semibold mb-3 text-base">
            Recursos Demandados
          </h3>
          <div className="space-y-2">
            {resourceCounts.trucks > 0 && (
              <div className="flex items-center gap-2 text-white text-sm">
                <svg
                  className="w-5 h-5"
                  viewBox="0 0 24 24"
                  fill="currentColor"
                >
                  <path d="M20 8h-3V4H3c-1.1 0-2 .9-2 2v11h2c0 1.66 1.34 3 3 3s3-1.34 3-3h6c0 1.66 1.34 3 3 3s3-1.34 3-3h2v-5l-3-4zM6 18.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm13.5-9l1.96 2.5H17V9.5h2.5zm-1.5 9c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z" />
                </svg>
                <span>{resourceCounts.trucks}x Caminhões-Pipa</span>
              </div>
            )}
            {resourceCounts.aircraft > 0 && (
              <div className="flex items-center gap-2 text-white text-sm">
                <svg
                  className="w-5 h-5"
                  viewBox="0 0 24 24"
                  fill="currentColor"
                >
                  <path d="M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z" />
                </svg>
                <span>{resourceCounts.aircraft}x Aeronaves</span>
              </div>
            )}
            {resourceCounts.brigades > 0 && (
              <div className="flex items-center gap-2 text-white text-sm">
                <svg
                  className="w-5 h-5"
                  viewBox="0 0 24 24"
                  fill="currentColor"
                >
                  <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z" />
                </svg>
                <span>{resourceCounts.brigades}x Brigadas</span>
              </div>
            )}
            {resourceCounts.vehicles > 0 && (
              <div className="flex items-center gap-2 text-white text-sm">
                <svg
                  className="w-5 h-5"
                  viewBox="0 0 24 24"
                  fill="currentColor"
                >
                  <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z" />
                </svg>
                <span>{resourceCounts.vehicles}x Veículos 4x4</span>
              </div>
            )}
          </div>
        </div>

        {suggestedBases && suggestedBases.length > 0 && (
          <div className="pt-2">
            <h3 className="text-[#4ADE80] font-semibold mb-3 text-base">
              Bases Sugeridas
            </h3>
            <div className="space-y-2">
              {suggestedBases.map((base, index) => (
                <div
                  key={index}
                  className="flex items-center gap-2 text-white text-sm"
                >
                  <svg
                    className="w-5 h-5"
                    viewBox="0 0 24 24"
                    fill="currentColor"
                  >
                    <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z" />
                  </svg>
                  <span>
                    {base.name} - {base.distance}
                  </span>
                </div>
              ))}
            </div>
          </div>
        )}

        <div className="pt-4 flex items-center gap-3">
          <button
            onClick={onClose}
            className="flex-1 bg-gray-600 hover:bg-gray-700 text-white font-medium px-6 py-2 rounded-lg transition-colors text-sm"
          >
            Fechar
          </button>
          <button
            onClick={onViewDetails}
            className="flex-1 bg-[#4ADE80] hover:bg-[#3BC96F] text-black font-medium px-6 py-2 rounded-lg transition-colors text-sm"
          >
            Ver Detalhes
          </button>
        </div>
      </div>
    </div>
  );
};
