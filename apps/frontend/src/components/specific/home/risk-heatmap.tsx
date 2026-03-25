'use client';

import { useEffect, useRef, useState } from 'react';
import * as d3 from 'd3';

interface GeoFeature {
  type: string;
  properties: {
    id: string;
    name: string;
    description: string;
    risco?: number;
  };
  geometry: {
    type: string;
    coordinates: number[][][] | number[][][][];
  };
}

interface GeoJSON {
  type: string;
  features: GeoFeature[];
}

const colorScale = d3
  .scaleLinear<string>()
  .domain([0, 40, 80, 120, 160, 200])
  .range(['#2ecc71', '#f1c40f', '#e67e22', '#e74c3c', '#c0392b', '#8b0000']);

function classificarRisco(valor: number): string {
  if (valor < 40) return 'Baixo';
  if (valor < 80) return 'Moderado';
  if (valor < 120) return 'Alto';
  if (valor < 160) return 'Muito Alto';
  return 'Crítico';
}

function gerarRiscoSintetico(feature: GeoFeature): number {
  try {
    let coords = feature.geometry.coordinates;

    if (feature.geometry.type === 'MultiPolygon') {
      coords = coords[0] as number[][][];
    }

    const primeirosPontos = (coords as number[][][])[0];
    if (!primeirosPontos || primeirosPontos.length === 0) {
      return Math.floor(Math.random() * 200);
    }

    const lon = primeirosPontos[0][0];
    const lat = primeirosPontos[0][1];

    const latNorm = ((lat + 34) / 39) * 100;
    const lonNorm = Math.abs(lon + 55);
    const ajusteLon = Math.max(0, 20 - lonNorm);
    const aleatorio = (Math.random() - 0.5) * 60;

    const risco = latNorm + ajusteLon + aleatorio;
    return Math.max(0, Math.min(200, Math.floor(risco)));
  } catch {
    return Math.floor(Math.random() * 200);
  }
}

const legendItems = [
  { color: '#2ecc71', label: 'Baixo (0-40)' },
  { color: '#f1c40f', label: 'Moderado (40-80)' },
  { color: '#e67e22', label: 'Alto (80-120)' },
  { color: '#e74c3c', label: 'Muito Alto (120-160)' },
  { color: '#8b0000', label: 'Crítico (160-200)' },
];

export function RiskHeatmap() {
  const svgRef = useRef<SVGSVGElement>(null);
  const tooltipRef = useRef<HTMLDivElement>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    async function loadAndRender() {
      try {
        const response = await fetch('/brasil-geojson.json');
        if (!response.ok) throw new Error('Falha ao carregar dados do mapa');

        const geoData: GeoJSON = await response.json();

        geoData.features.forEach((feature) => {
          feature.properties.risco = gerarRiscoSintetico(feature);
        });

        if (!svgRef.current || !tooltipRef.current) return;

        const svg = d3.select(svgRef.current);
        const tooltip = d3.select(tooltipRef.current);

        svg.selectAll('*').remove();

        const width = 800;
        const height = 650;

        const projection = d3
          .geoMercator()
          .center([-55, -15])
          .scale(750)
          .translate([width / 2, height / 2]);

        const path = d3.geoPath().projection(projection);

        svg
          .selectAll('path')
          .data(geoData.features)
          .enter()
          .append('path')
          .attr('d', (d) => path(d as unknown as d3.GeoPermissibleObjects) || '')
          .attr('fill', (d) => colorScale(d.properties.risco || 0))
          .attr('stroke', '#333')
          .attr('stroke-width', 0.2)
          .style('cursor', 'pointer')
          .on('mouseover', function (event, d) {
            d3.select(this).attr('stroke', '#fff').attr('stroke-width', 1.2);

            tooltip
              .style('opacity', '1')
              .html(
                `<b>${d.properties.name}</b><br>Risco: ${d.properties.risco} (${classificarRisco(d.properties.risco || 0)})`,
              )
              .style('left', `${event.pageX + 10}px`)
              .style('top', `${event.pageY - 25}px`);
          })
          .on('mousemove', function (event) {
            tooltip
              .style('left', `${event.pageX + 10}px`)
              .style('top', `${event.pageY - 25}px`);
          })
          .on('mouseout', function () {
            d3.select(this).attr('stroke', '#333').attr('stroke-width', 0.2);
            tooltip.style('opacity', '0');
          });

        setLoading(false);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Erro ao carregar mapa');
        setLoading(false);
      }
    }

    loadAndRender();
  }, []);

  if (error) {
    return (
      <div className="dashboard-panel-soft p-8 text-center">
        <p className="text-red-400">Erro: {error}</p>
      </div>
    );
  }

  return (
    <div className="dashboard-panel-soft p-4 sm:p-6">
      {loading && (
        <div className="flex h-[650px] items-center justify-center">
          <div className="rounded-2xl bg-white/[0.03] px-5 py-4 text-gray-400">
            Carregando mapa de risco...
          </div>
        </div>
      )}

      <div className={loading ? 'hidden' : ''}>
        <div className="overflow-x-auto rounded-[1.5rem] border border-white/8 bg-[#16202C] px-3 py-4">
          <svg
            ref={svgRef}
            width="100%"
            height="650"
            viewBox="0 0 800 650"
            preserveAspectRatio="xMidYMid meet"
            className="mx-auto min-w-[720px]"
          />
        </div>

        <div
          ref={tooltipRef}
          className="pointer-events-none fixed z-50 rounded-xl border border-white/10 bg-[#111926] px-3 py-2 text-sm text-white shadow-2xl"
          style={{ opacity: 0 }}
        />

        <div className="mt-5 flex flex-wrap justify-center gap-3">
          {legendItems.map((item) => (
            <div
              key={item.label}
              className="flex items-center gap-2 rounded-full border border-white/8 bg-white/[0.03] px-3 py-2"
            >
              <div
                className="h-4 w-4 rounded-full border border-gray-600"
                style={{ backgroundColor: item.color }}
              />
              <span className="text-sm text-gray-300">{item.label}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
