import { Star } from "lucide-react";

export default function Rating({
  value,
  count,
  size = 14,
  showValue = true,
}: {
  value: number;
  count?: number;
  size?: number;
  showValue?: boolean;
}) {
  return (
    <span className="inline-flex items-center gap-1 text-xs text-ink-muted">
      <span className="flex items-center gap-0.5">
        {[1, 2, 3, 4, 5].map((i) => (
          <Star
            key={i}
            style={{ width: size, height: size }}
            className={
              i <= Math.round(value)
                ? "fill-gold text-gold"
                : "fill-line text-line"
            }
          />
        ))}
      </span>
      {showValue && <span className="font-semibold text-ink">{value.toFixed(1)}</span>}
      {count !== undefined && <span>({count})</span>}
    </span>
  );
}
