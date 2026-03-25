'use client';

interface AccountFieldCardProps {
  title: string;
  description: string;
  children: React.ReactNode;
}

export function AccountFieldCard({ title, description, children }: AccountFieldCardProps) {
  return (
    <article className="rounded-xl bg-[var(--color-dark-secondary)] p-6 md:p-8 border border-[var(--color-dark-secondary)]">
      <header className="mb-6">
        <h3 className="text-lg font-semibold text-[var(--color-light)] mb-2">
          {title}
        </h3>
        <p className="text-sm text-[var(--color-light)]/85 max-w-2xl leading-relaxed">
          {description}
        </p>
      </header>
      {children}
    </article>
  );
}
