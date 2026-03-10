import { type SearchLocation } from '@/contexts/map-search-context';

interface SearchLocationInfoWindowProps {
  location: SearchLocation;
  onClose: () => void;
}

export const SearchLocationInfoWindow = ({ 
  location, 
  onClose 
}: SearchLocationInfoWindowProps) => {
  return (
    <div className="absolute top-1/2 right-0 -translate-y-1/2 bg-[#374357] rounded-l-2xl shadow-xl w-112.5 z-10 overflow-hidden">
      <div className="px-6 py-5 text-center bg-[#4ADE80]/90">
        <h2 className="text-white text-xl font-semibold">
          {location.name}
        </h2>
      </div>

      <div className="p-6 space-y-5">
        {/* Informações básicas */}
        <div className="space-y-3">
          <div className="text-sm">
            <div className="text-gray-300 mb-1">Endereço</div>
            <div className="text-white">{location.address}</div>
          </div>

          <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
            <div className="text-gray-300">Latitude</div>
            <div className="text-white font-mono">{location.location.lat.toFixed(6)}</div>
            
            <div className="text-gray-300">Longitude</div>
            <div className="text-white font-mono">{location.location.lng.toFixed(6)}</div>
          </div>

          {location.types && location.types.length > 0 && (
            <div className="text-sm">
              <div className="text-gray-300 mb-2">Tipo de local</div>
              <div className="flex flex-wrap gap-2">
                {location.types.slice(0, 3).map((type, index) => (
                  <span 
                    key={index}
                    className="px-2 py-1 bg-[#2C3949] text-gray-200 text-xs rounded-md"
                  >
                    {type.replace(/_/g, ' ')}
                  </span>
                ))}
              </div>
            </div>
          )}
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
