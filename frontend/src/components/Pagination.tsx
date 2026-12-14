interface Props {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}

export default function Pagination({ page, totalPages, onChange }: Props) {
  if (totalPages <= 1) return null;
  const pages: (number | "...")[] = [];
  const push = (p: number | "...") => pages.push(p);

  const start = Math.max(0, page - 2);
  const end = Math.min(totalPages - 1, page + 2);
  if (start > 0) {
    push(0);
    if (start > 1) push("...");
  }
  for (let i = start; i <= end; i++) push(i);
  if (end < totalPages - 1) {
    if (end < totalPages - 2) push("...");
    push(totalPages - 1);
  }

  return (
    <nav className="flex items-center justify-center gap-1.5 py-6">
      <button
        onClick={() => onChange(Math.max(page - 1, 0))}
        disabled={page === 0}
        className="flex h-9 w-9 items-center justify-center rounded-full border border-line text-ink-muted disabled:opacity-40"
        aria-label="Trang trước"
      >
        ‹
      </button>
      {pages.map((p, i) =>
        p === "..." ? (
          <span key={`dots-${i}`} className="px-1 text-ink-light">
            …
          </span>
        ) : (
          <button
            key={p}
            onClick={() => onChange(p)}
            className={`h-9 w-9 rounded-full text-sm font-semibold transition ${
              p === page ? "bg-brand text-white" : "border border-line text-ink hover:border-brand hover:text-brand"
            }`}
          >
            {p + 1}
          </button>
        ),
      )}
      <button
        onClick={() => onChange(Math.min(page + 1, totalPages - 1))}
        disabled={page >= totalPages - 1}
        className="flex h-9 w-9 items-center justify-center rounded-full border border-line text-ink-muted disabled:opacity-40"
        aria-label="Trang sau"
      >
        ›
      </button>
    </nav>
  );
}
