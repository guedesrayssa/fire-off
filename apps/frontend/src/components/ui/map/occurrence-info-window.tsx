export type OccurrenceInfo = {
  id: number;
  estado: string;
  nivelSeveridade: number;
  fazenda: string;
  tempoAtividade: string;
  recursos: {
    caminhoes: number;
    avioes: number;
  };
  basesSugeridas: {
    nome: string;
    distancia: string;
  }[];
  lat: number;
  lng: number;
};

interface OccurrenceInfoWindowProps {
  occurrence: OccurrenceInfo;
  onClose: () => void;
  onViewDetails?: () => void;
}

export const OccurrenceInfoWindow = ({ 
  occurrence, 
  onClose, 
  onViewDetails 
}: OccurrenceInfoWindowProps) => {
  return (
    <div className="absolute top-1/2 right-0 -translate-y-1/2 bg-[#374357] rounded-2xl shadow-xl max-w-sm z-10 overflow-hidden">
      <div className="bg-[#E67E3D] px-6 py-4 text-center">
        <h2 className="text-white text-xl font-semibold">
          Ocorrência #{occurrence.id}
        </h2>
      </div>

      <div className="p-6 space-y-3">
        {/* Informações básicas */}
        <div className="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
          <div className="text-gray-300">Estado</div>
          <div className="text-white font-medium">{occurrence.estado}</div>
          
          <div className="text-gray-300">Nível de Severidade</div>
          <div className="text-white font-medium">{occurrence.nivelSeveridade}</div>
          
          <div className="text-gray-300">Fazenda</div>
          <div className="text-white font-medium">{occurrence.fazenda}</div>
          
          <div className="text-gray-300">Tempo de atividade</div>
          <div className="text-white font-medium">{occurrence.tempoAtividade}</div>
        </div>

        {/* Recursos sugeridos */}
        <div className="pt-4">
          <h3 className="text-[#4ADE80] font-semibold mb-3 text-base">Recursos sugeridos</h3>
          <div className="space-y-2">
            <div className="flex items-center gap-2 text-white text-sm">
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                <path d="M20 8h-3V4H3c-1.1 0-2 .9-2 2v11h2c0 1.66 1.34 3 3 3s3-1.34 3-3h6c0 1.66 1.34 3 3 3s3-1.34 3-3h2v-5l-3-4zM6 18.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm13.5-9l1.96 2.5H17V9.5h2.5zm-1.5 9c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"/>
              </svg>
              <span>{occurrence.recursos.caminhoes}x Caminhões</span>
            </div>
            <div className="flex items-center gap-2 text-white text-sm">
              <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                <path d="M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z"/>
              </svg>
              <span>{occurrence.recursos.avioes}x Aviões</span>
            </div>
          </div>
        </div>

        {/* Bases sugeridas */}
        <div className="pt-2">
          <h3 className="text-[#4ADE80] font-semibold mb-3 text-base">Bases Sugeridas</h3>
          <div className="space-y-2">
            {occurrence.basesSugeridas.map((base, index) => (
              <div key={index} className="flex items-center gap-2 text-white text-sm">
                <svg className="w-5 h-5" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
                </svg>
                <span>{base.nome} - {base.distancia}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Botões */}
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
