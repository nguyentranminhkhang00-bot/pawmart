import { Minus, Plus } from "lucide-react";

interface Props {
  value: number;
  onChange: (value: number) => void;
  min?: number;
  max?: number;
  size?: "sm" | "md";
}

export default function QuantityStepper({ value, onChange, min = 1, max = 99, size = "md" }: Props) {
  const btn = size === "sm" ? "h-8 w-8" : "h-10 w-10";
  return (
    <div className="inline-flex items-center overflow-hidden rounded-xl border border-line bg-white">
      <button
        type="button"
        onClick={() => onChange(Math.max(min, value - 1))}
        disabled={value <= min}
        className={`${btn} flex items-center justify-center text-ink-muted transition hover:bg-surface disabled:opacity-40`}
        aria-label="Giảm số lượng"
      >
        <Minus className="h-4 w-4" />
      </button>
      <input
        value={value}
        onChange={(e) => {
          const n = Number(e.target.value.replace(/\D/g, ""));
          if (!Number.isNaN(n)) onChange(Math.min(Math.max(n || min, min), max));
        }}
        className={`${size === "sm" ? "w-10 text-sm" : "w-12 text-base"} border-x border-line bg-white py-1 text-center font-semibold outline-none`}
        inputMode="numeric"
      />
      <button
        type="button"
        onClick={() => onChange(Math.min(max, value + 1))}
        disabled={value >= max}
        className={`${btn} flex items-center justify-center text-ink-muted transition hover:bg-surface disabled:opacity-40`}
        aria-label="Tăng số lượng"
      >
        <Plus className="h-4 w-4" />
      </button>
    </div>
  );
}
