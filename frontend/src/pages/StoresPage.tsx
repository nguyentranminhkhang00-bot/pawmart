import { useEffect, useState } from "react";
import { Clock3, MapPin, Navigation, Phone, Store as StoreIcon } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Store } from "../lib/types";
import { SectionHeader, Loading } from "../components/SectionHeader";

export default function StoresPage() {
  const [stores, setStores] = useState<Store[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    api
      .get<Store[]>("/stores")
      .then(({ data }) => setStores(data))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="container-page py-6">
      <SectionHeader
        title="Hệ thống cửa hàng PawMart"
        subtitle="Ghé thăm để trải nghiệm sản phẩm và nhận tư vấn trực tiếp"
        icon={<StoreIcon className="h-5 w-5 text-brand" />}
      />

      {loading ? (
        <Loading />
      ) : error ? (
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700">{error}</div>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {stores.map((s) => (
            <div key={s.id} className="card overflow-hidden">
              <div className="flex h-24 items-center justify-between bg-gradient-to-r from-brand to-brand-light px-4 text-white">
                <span className="text-sm font-bold">{s.district}</span>
                <span className="text-3xl">🏬</span>
              </div>
              <div className="space-y-2 p-4">
                <h3 className="text-base font-bold text-brand">{s.name}</h3>
                <p className="flex items-start gap-2 text-xs text-ink-muted">
                  <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0 text-brand" /> {s.address}, {s.city}
                </p>
                <p className="flex items-center gap-2 text-xs text-ink-muted">
                  <Phone className="h-3.5 w-3.5 text-brand" /> {s.phone}
                </p>
                <p className="flex items-center gap-2 text-xs text-ink-muted">
                  <Clock3 className="h-3.5 w-3.5 text-brand" /> {s.openHours} (T2 - CN)
                </p>
                <a
                  href={`https://www.google.com/maps/search/${encodeURIComponent(s.address + ", " + s.city)}`}
                  target="_blank"
                  rel="noreferrer"
                  className="btn-outline btn-sm mt-2 w-full"
                >
                  <Navigation className="h-4 w-4" /> Chỉ đường
                </a>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
