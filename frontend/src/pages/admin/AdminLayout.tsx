import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { BarChart3, LayoutDashboard, LogOut, Package, PawPrint, ShoppingBag, Tags, Store } from "lucide-react";
import { useAuth } from "../../context/AuthContext";

const MENU = [
  { to: "/admin", label: "Tổng quan", icon: LayoutDashboard, end: true },
  { to: "/admin/products", label: "Sản phẩm", icon: Package },
  { to: "/admin/orders", label: "Đơn hàng", icon: ShoppingBag },
  { to: "/admin/catalog", label: "Danh mục & Nội dung", icon: Tags },
];

export default function AdminLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-surface">
      <header className="sticky top-0 z-40 border-b border-line bg-white">
        <div className="mx-auto flex h-16 max-w-[1400px] items-center gap-4 px-4 lg:px-6">
          <Link to="/admin" className="flex items-center gap-2">
            <span className="flex h-9 w-9 items-center justify-center rounded-xl bg-brand text-white">
              <PawPrint className="h-5 w-5" />
            </span>
            <span className="text-lg font-bold text-brand">
              paw<span className="text-ink">mart</span>
            </span>
            <span className="ml-1 rounded-md bg-brand-soft px-2 py-0.5 text-xs font-bold text-brand">Admin</span>
          </Link>

          <div className="ml-auto flex items-center gap-2">
            <Link to="/" className="btn-ghost btn-sm">
              <Store className="h-4 w-4" /> Về cửa hàng
            </Link>
            <div className="hidden items-center gap-2 border-l border-line pl-3 sm:flex">
              <span className="flex h-8 w-8 items-center justify-center rounded-full bg-brand-soft text-sm font-bold text-brand">
                {user?.fullName.charAt(0)}
              </span>
              <div className="leading-tight">
                <p className="text-xs font-bold">{user?.fullName}</p>
                <p className="text-[11px] text-ink-muted">Quản trị viên</p>
              </div>
            </div>
            <button
              onClick={() => {
                logout();
                navigate("/");
              }}
              className="flex h-9 w-9 items-center justify-center rounded-full text-ink-muted hover:bg-rose-50 hover:text-rose-600"
              title="Đăng xuất"
            >
              <LogOut className="h-4 w-4" />
            </button>
          </div>
        </div>
      </header>

      <div className="mx-auto flex max-w-[1400px]">
        <aside className="hidden w-60 shrink-0 border-r border-line bg-white py-5 lg:block">
          <p className="px-5 pb-2 text-[11px] font-bold uppercase tracking-widest text-ink-light">Quản lý</p>
          <nav className="space-y-1 px-3">
            {MENU.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-semibold transition ${
                    isActive ? "bg-brand text-white shadow-float" : "text-ink-muted hover:bg-surface hover:text-ink"
                  }`
                }
              >
                <item.icon className="h-4 w-4" />
                {item.label}
              </NavLink>
            ))}
          </nav>

          <div className="mx-4 mt-6 rounded-xl bg-gradient-to-br from-brand to-brand-light p-4 text-white">
            <BarChart3 className="h-5 w-5 text-gold" />
            <p className="mt-2 text-xs font-bold">Đồ án Java Web</p>
            <p className="mt-1 text-[11px] text-white/80">Spring Boot + React + JPA. Dữ liệu demo tự sinh.</p>
          </div>
        </aside>

        <div className="min-w-0 flex-1">
          <nav className="flex gap-1 overflow-x-auto border-b border-line bg-white px-3 py-2 lg:hidden">
            {MENU.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) =>
                  `whitespace-nowrap rounded-lg px-3 py-2 text-xs font-semibold ${
                    isActive ? "bg-brand text-white" : "text-ink-muted"
                  }`
                }
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
          <main className="p-4 lg:p-6">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
