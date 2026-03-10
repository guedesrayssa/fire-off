import { type BaseStationDisplay } from './default-config';

interface BaseInfoWindowProps {
  baseDisplay: BaseStationDisplay;
  onClose: () => void;
}

export const BaseInfoWindow = ({ baseDisplay, onClose }: BaseInfoWindowProps) => {
  const { base, region, resourceSummary, coverageRadiusKm } = baseDisplay;
  
  const truckData = resourceSummary.byType['TRUCK' as keyof typeof resourceSummary.byType];
  const aircraftData = resourceSummary.byType['AIRCRAFT' as keyof typeof resourceSummary.byType];
  const brigadeData = resourceSummary.byType['BRIGADE' as keyof typeof resourceSummary.byType];
  const vehicleData = resourceSummary.byType['VEHICLE_4X4' as keyof typeof resourceSummary.byType];
  
  const availabilityPercentage = resourceSummary.total > 0 
    ? Math.round((resourceSummary.available / resourceSummary.total) * 100)
    : 0;

  const statusColor = availabilityPercentage >= 70 ? '#4ADE80' : 
                      availabilityPercentage >= 40 ? '#FFE60A' : '#FF740A';

  return (
    <div className="absolute top-1/2 right-0 -translate-y-1/2 bg-[#374357] rounded-l-2xl shadow-xl max-w-sm z-10 overflow-hidden">
      <div className="px-6 py-4 text-center bg-[#2C3E50]/90">
        <h2 className="text-white text-xl font-semibold">
          {base.name || `Base ${base.id}`}
        </h2>
        <p className="text-gray-300 text-sm mt-1">{region}</p>
      </div>

      <div className="p-6 space-y-4">
        {/* Status de Disponibilidade */}
        <div className="bg-[#2C3949] rounded-lg p-4">
          <div className="flex items-center justify-between mb-2">
            <span className="text-gray-300 text-sm font-medium">Disponibilidade</span>
            <span className="text-white font-bold text-lg" style={{ color: statusColor }}>
              {availabilityPercentage}%
            </span>
          </div>
          <div className="w-full bg-gray-700 rounded-full h-2">
            <div 
              className="h-2 rounded-full transition-all"
              style={{ 
                width: `${availabilityPercentage}%`,
                backgroundColor: statusColor 
              }}
            />
          </div>
          <div className="flex justify-between text-xs text-gray-400 mt-2">
            <span>{resourceSummary.available} disponíveis</span>
            <span>{resourceSummary.inUse} em uso</span>
          </div>
        </div>

        {/* Recursos por Tipo */}
        <div>
          <h3 className="text-[#4ADE80] font-semibold mb-3 text-base">Recursos da Base</h3>
          <div className="space-y-3">
            {/* Caminhões-Pipa */}
            {truckData.total > 0 && (
              <div className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2 text-white">
                  <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M20 8h-3V4H3c-1.1 0-2 .9-2 2v11h2c0 1.66 1.34 3 3 3s3-1.34 3-3h6c0 1.66 1.34 3 3 3s3-1.34 3-3h2v-5l-3-4zM6 18.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm13.5-9l1.96 2.5H17V9.5h2.5zm-1.5 9c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"/>
                  </svg>
                  <span>Caminhões-Pipa</span>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-green-400 font-medium">
                    {truckData.available}
                  </span>
                  <span className="text-gray-400">/</span>
                  <span className="text-white font-medium">
                    {truckData.total}
                  </span>
                </div>
              </div>
            )}

            {/* Aeronaves */}
            {aircraftData.total > 0 && (
              <div className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2 text-white">
                  <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z"/>
                  </svg>
                  <span>Aeronaves</span>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-green-400 font-medium">
                    {aircraftData.available}
                  </span>
                  <span className="text-gray-400">/</span>
                  <span className="text-white font-medium">
                    {aircraftData.total}
                  </span>
                </div>
              </div>
            )}

            {/* Brigadas */}
            {brigadeData.total > 0 && (
              <div className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2 text-white">
                  <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/>
                  </svg>
                  <span>Brigadas</span>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-green-400 font-medium">
                    {brigadeData.available}
                  </span>
                  <span className="text-gray-400">/</span>
                  <span className="text-white font-medium">
                    {brigadeData.total}
                  </span>
                </div>
              </div>
            )}

            {/* Veículos 4x4 */}
            {vehicleData.total > 0 && (
              <div className="flex items-center justify-between text-sm">
                <div className="flex items-center gap-2 text-white">
                  <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z"/>
                  </svg>
                  <span>Veículos 4x4</span>
                </div>
                <div className="flex items-center gap-2">
                  <span className="text-green-400 font-medium">
                    {vehicleData.available}
                  </span>
                  <span className="text-gray-400">/</span>
                  <span className="text-white font-medium">
                    {vehicleData.total}
                  </span>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Informações Operacionais */}
        <div className="border-t border-gray-600 pt-4">
          <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
            <div className="text-gray-300">Raio de Cobertura</div>
            <div className="text-white font-medium">{coverageRadiusKm} km</div>
            
            <div className="text-gray-300">Total de Recursos</div>
            <div className="text-white font-medium">{resourceSummary.total}</div>
          </div>
        </div>

        {/* Botão Fechar */}
        <button 
          onClick={onClose}
          className="w-full bg-gray-600 hover:bg-gray-700 text-white font-medium px-6 py-2 rounded-lg transition-colors text-sm mt-2"
        >
          Fechar
        </button>
      </div>
    </div>
  );
};
