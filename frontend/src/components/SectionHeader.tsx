import { Link } from "react-router-dom";
import { ArrowRight, PawPrint } from "lucide-react";
import type { ReactNode } from "react";

export function SectionHeader({
  title,
  subtitle,
  to,
  toLabel = "Xem tất cả",
  icon,
  children,
}: {
  title: string;
  subtitle?: string;
  to?: string;
  toLabel?: string;
  icon?: ReactNode;
  children?: ReactNode;
}) {
  return (
    <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
      <div>
        <h2 className="flex items-center gap-2 text-xl font-bold text-ink sm:text-2xl">
          {icon ?? <PawPrint className="h-5 w-5 text-brand" />}
          <span className="relative">
            <span className="relative z-10">{title}</span>
            <span className="absolute inset-x-0 bottom-0.5 z-0 h-2.5 rounded-sm bg-gold/60" />
          </span>
        </h2>
        {subtitle && <p className="mt-1 text-sm text-ink-muted">{subtitle}</p>}
      </div>
      <div className="flex items-center gap-2">
        {children}
        {to && (
          <Link to={to} className="inline-flex items-center gap-1 text-sm font-semibold text-brand hover:underline">
            {toLabel} <ArrowRight className="h-4 w-4" />
          </Link>
        )}
      </div>
    </div>
  );
}

export function EmptyState({
  title,
  description,
  action,
}: {
  title: string;
  description?: string;
  action?: ReactNode;
}) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 rounded-2xl border border-dashed border-line bg-surface/60 px-6 py-14 text-center">
      <div className="flex h-14 w-14 items-center justify-center rounded-full bg-white text-2xl shadow-card">🐾</div>
      <h3 className="text-lg font-bold">{title}</h3>
      {description && <p className="max-w-md text-sm text-ink-muted">{description}</p>}
      {action}
    </div>
  );
}

export function Loading({ label = "Đang tải..." }: { label?: string }) {
  return (
    <div className="flex flex-col items-center justify-center gap-3 py-20 text-ink-muted">
      <span className="h-9 w-9 animate-spin rounded-full border-[3px] border-brand/20 border-t-brand" />
      <span className="text-sm">{label}</span>
    </div>
  );
}
