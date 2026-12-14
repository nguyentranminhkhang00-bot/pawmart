import { Link } from "react-router-dom";
import { Facebook, Instagram, Mail, MapPin, PawPrint, Phone, Youtube } from "lucide-react";

const links = {
  about: [
    { label: "Giới thiệu PawMart", to: "/blog" },
    { label: "Thành viên PawMart", to: "/account" },
    { label: "Liên hệ", to: "/stores" },
    { label: "Tuyển dụng", to: "/blog" },
  ],
  shop: [
    { label: "Dành cho chó", to: "/products?petType=DOG" },
    { label: "Dành cho mèo", to: "/products?petType=CAT" },
    { label: "Thương hiệu", to: "/products" },
    { label: "Blogs", to: "/blog" },
    { label: "Ứng dụng", to: "/blog" },
  ],
  support: [
    { label: "Chính sách đổi trả hàng", to: "/blog" },
    { label: "Phương thức thanh toán", to: "/blog" },
    { label: "Chính sách vận chuyển", to: "/blog" },
    { label: "Chính sách bảo mật", to: "/blog" },
    { label: "Câu hỏi thường gặp", to: "/blog" },
  ],
};

export default function Footer() {
  return (
    <footer className="mt-16 bg-brand-wash">
      <div className="container-page py-12">
        <div className="grid gap-10 md:grid-cols-2 lg:grid-cols-5">
          <div className="lg:col-span-2">
            <Link to="/" className="flex items-center gap-2">
              <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand text-white">
                <PawPrint className="h-5 w-5" />
              </span>
              <span className="text-xl font-bold text-brand">
                paw<span className="text-ink">mart</span>
              </span>
            </Link>
            <p className="mt-4 max-w-sm text-sm leading-relaxed text-ink-muted">
              Siêu thị thức ăn và phụ kiện thú cưng. Giao nhanh trong 2 giờ tại TP.HCM,
              freeship toàn quốc cho đơn từ 500.000đ.
            </p>
            <ul className="mt-4 space-y-2 text-sm text-ink-muted">
              <li className="flex items-start gap-2">
                <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-brand" />
                17 Tô Hiến Thành, Quận 10, TP.HCM
              </li>
              <li className="flex items-center gap-2">
                <Phone className="h-4 w-4 text-brand" /> 1900 1234
              </li>
              <li className="flex items-center gap-2">
                <Mail className="h-4 w-4 text-brand" /> hello@pawmart.vn
              </li>
            </ul>
            <div className="mt-5 flex items-center gap-3">
              {[Facebook, Instagram, Youtube].map((Icon, i) => (
                <span key={i} className="flex h-9 w-9 items-center justify-center rounded-full bg-white text-brand shadow-card">
                  <Icon className="h-4 w-4" />
                </span>
              ))}
            </div>
          </div>

          <div>
            <h3 className="mb-3 text-sm font-bold uppercase tracking-wide text-ink">Về PawMart</h3>
            <ul className="space-y-2 text-sm text-ink-muted">
              {links.about.map((l) => (
                <li key={l.label}>
                  <Link to={l.to} className="hover:text-brand">{l.label}</Link>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h3 className="mb-3 text-sm font-bold uppercase tracking-wide text-ink">Mua sắm</h3>
            <ul className="space-y-2 text-sm text-ink-muted">
              {links.shop.map((l) => (
                <li key={l.label}>
                  <Link to={l.to} className="hover:text-brand">{l.label}</Link>
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h3 className="mb-3 text-sm font-bold uppercase tracking-wide text-ink">Hỗ trợ khách hàng</h3>
            <ul className="space-y-2 text-sm text-ink-muted">
              {links.support.map((l) => (
                <li key={l.label}>
                  <Link to={l.to} className="hover:text-brand">{l.label}</Link>
                </li>
              ))}
            </ul>
          </div>
        </div>

        <div className="mt-10 border-t border-line pt-6">
          <div className="flex flex-col items-start justify-between gap-4 sm:flex-row sm:items-center">
            <p className="text-xs text-ink-muted">
              © 2026 PawMart – Đồ án Java Web. Thương hiệu và hình ảnh chỉ dùng cho mục đích học tập.
            </p>
            <div className="flex items-center gap-2">
              {["VISA", "MASTERCARD", "MOMO", "VNPAY", "COD"].map((p) => (
                <span key={p} className="rounded-md border border-line bg-white px-2 py-1 text-[10px] font-bold text-ink-muted">
                  {p}
                </span>
              ))}
            </div>
          </div>
        </div>
      </div>
    </footer>
  );
}
