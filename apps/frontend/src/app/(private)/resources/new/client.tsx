"use client";

import Link from "next/link";
import { useState } from "react";
import { statusBadges, typeBadges } from "../typesBadge";
import { resourceStatuses, resourceTypeLabels, resourceTypes, ufs, type Resource } from "../types";

type NewResourceClientProps = {
  baseOptions: string[];
};

const initialResource: Resource = {
  id: "PLN-021",
  type: resourceTypes[0],
  uf: "SP",
  baseName: "",
  status: resourceStatuses[1],
};

export default function NewResourceClient({ baseOptions }: NewResourceClientProps) {
  const [previewResource, setPreviewResource] = useState<Resource>({
    ...initialResource,
    baseName: baseOptions[0] ?? "",
  });
  const [notes, setNotes] = useState("");

  function updatePreview<K extends keyof Resource>(field: K, value: Resource[K]) {
    setPreviewResource((current) => ({
      ...current,
      [field]: value,
    }));
  }

  return (
    <>
      <section className="rounded-[15px] border border-white/50 bg-[#2A3B54] p-6 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
        <div className="grid gap-5 md:grid-cols-2">
          <div className="flex flex-col gap-2">
            <label className="text-sm font-semibold text-gray-300">
              Identificador
            </label>
            <input
              type="text"
              value={previewResource.id}
              onChange={(event) => updatePreview("id", event.target.value)}
              placeholder="Ex: PLN-021"
              className="rounded-lg border border-gray-700/50 bg-[#202C3F] p-3 text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none"
            />
          </div>

          <div className="flex flex-col gap-2">
            <label className="text-sm font-semibold text-gray-300">Tipo</label>
            <select
              value={previewResource.type}
              onChange={(event) => updatePreview("type", event.target.value as Resource["type"])}
              className="rounded-lg border border-gray-700/50 bg-[#202C3F] p-3 text-gray-200 focus:border-emerald-500/50 focus:outline-none"
            >
              {resourceTypes.map((type) => (
                <option key={type} value={type}>
                  {resourceTypeLabels[type]}
                </option>
              ))}
            </select>
          </div>

          <div className="flex flex-col gap-2">
            <label className="text-sm font-semibold text-gray-300">UF</label>
            <select
              value={previewResource.uf}
              onChange={(event) => updatePreview("uf", event.target.value as Resource["uf"])}
              className="rounded-lg border border-gray-700/50 bg-[#202C3F] p-3 text-gray-200 focus:border-emerald-500/50 focus:outline-none"
            >
              {ufs.map((uf) => (
                <option key={uf} value={uf}>
                  {uf}
                </option>
              ))}
            </select>
          </div>

          <div className="flex flex-col gap-2">
            <label className="text-sm font-semibold text-gray-300">Base</label>
            <select
              value={previewResource.baseName}
              onChange={(event) => updatePreview("baseName", event.target.value)}
              className="rounded-lg border border-gray-700/50 bg-[#202C3F] p-3 text-gray-200 focus:border-emerald-500/50 focus:outline-none"
            >
              {baseOptions.map((base) => (
                <option key={base} value={base}>
                  {base}
                </option>
              ))}
            </select>
          </div>

          <div className="flex flex-col gap-2 md:col-span-2">
            <label className="text-sm font-semibold text-gray-300">Status inicial</label>
            <div className="grid gap-3 md:grid-cols-3">
              {resourceStatuses.map((status) => (
                <label
                  key={status}
                  className="flex cursor-pointer items-center gap-3 rounded-[15px] border border-white/10 bg-[#202C3F] px-4 py-3 text-white transition-colors hover:border-emerald-500/40"
                >
                  <input
                    type="radio"
                    name="status"
                    value={status}
                    checked={status === previewResource.status}
                    onChange={() => updatePreview("status", status)}
                    className="h-4 w-4 accent-emerald-500"
                  />
                  <span className="flex flex-wrap items-center gap-2">
                    {statusBadges[status]}
                  </span>
                </label>
              ))}
            </div>
          </div>

          <div className="flex flex-col gap-2 md:col-span-2">
            <label className="text-sm font-semibold text-gray-300">Observações</label>
            <textarea
              rows={4}
              value={notes}
              onChange={(event) => setNotes(event.target.value)}
              placeholder="Informações adicionais sobre o recurso, disponibilidade ou restrições operacionais."
              className="resize-none rounded-lg border border-gray-700/50 bg-[#202C3F] p-3 text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none"
            />
          </div>
        </div>

        <div className="mt-6 flex flex-wrap justify-end gap-3 border-t border-white/10 pt-5">
          <Link
            href="/resources"
            className="rounded-lg px-5 py-3 text-sm font-semibold text-gray-300 transition-colors hover:text-white"> Cancelar
          </Link>
          <button
            type="button"
            className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"> Salvar recurso
          </button>
        </div>
      </section>

      <aside className="space-y-6">
        <section className="rounded-[15px] border border-white/50 bg-[#2A3B54] p-6 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-white/50">
            Preview
          </p>
          <div className="mt-4 space-y-4 rounded-[15px] border border-white/10 bg-[#202C3F] p-4">
            <div className="flex flex-wrap items-center gap-2">
              {typeBadges[previewResource.type]}
              {statusBadges[previewResource.status]}
            </div>
            <div className="space-y-2 text-sm text-white/75">
              <p>
                <span className="text-white/45">ID</span>
                <br />
                <span className="text-base font-semibold text-white">
                  {previewResource.id}
                </span>
              </p>
              <p>
                <span className="text-white/45">UF</span>
                <br />
                <span className="text-base font-semibold text-white">
                  {previewResource.uf}
                </span>
              </p>
              <p>
                <span className="text-white/45">Base</span>
                <br />
                <span className="text-base font-semibold text-white">
                  {previewResource.baseName}
                </span>
              </p>
            </div>
          </div>
        </section>
      </aside>
    </>
  );
}
