import Link from "next/link";
import type { Metadata } from "next";
import { Icon } from "@/components/ui/icon";
import { mockResources } from "../mockresources";
import NewResourceClient from "./client";

export const metadata: Metadata = {
  title: "Cadastro de recurso",
};

const baseOptions = [...new Set(mockResources.map((resource) => resource.baseName))]
  .sort((a, b) => a.localeCompare(b));

type NewResourcePageProps = {
  searchParams?: Promise<{
    edit?: string;
  }>;
};

export default async function NewResourcePage({ searchParams }: NewResourcePageProps) {
  const params = await searchParams;
  const initialEditId = params?.edit ?? "";

  return (
    <main className="mx-auto w-full max-w-6xl px-6 py-8">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="space-y-3">
          <Link
            href="/resources"
            className="inline-flex items-center gap-2 text-sm text-white/65 transition-colors hover:text-white">
            <Icon name="ChevronDownOutlined" size={16} className="rotate-90" /> Voltar para recursos
          </Link>
          <div>
            <h1 className="text-4xl font-semibold tracking-tight text-white">
              Cadastrar recurso
            </h1>
          </div>
        </div>
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-[minmax(0,1.5fr)_320px]">
        <NewResourceClient baseOptions={baseOptions} initialEditId={initialEditId} />
      </div>
    </main>
  );
}
