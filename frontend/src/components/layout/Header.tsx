import { useEffect, useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import {
  ChevronDown,
  Headphones,
  LogOut,
  MapPin,
  Menu,
  Package,
  PawPrint,
  Phone,
  Search,
  ShoppingCart,
  User as UserIcon,
  X,
} from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import { useCart } from "../../context/CartContext";

const NAV = [
  { label: "Trang chủ", to: "/" },
  { label: "Chó", to: "/products?petType=DOG" },
  { label: "Mèo", to: "/products?petType=CAT" },
  { label: "Sản phẩm", to: "/products" },
  { label: "Blog", to: "/blog" },
  { label: "Cửa hàng", to: "/stores" },
];

export default function Header() {
  const { user, logout } = useAuth();
  const { count } = useCart();
  const navigate = useNavigate();
  const [keyword, setKeyword] = useState("");
  const [openMenu, setOpenMenu] = useState(false);
  const [openUser, setOpenUser] = useState(false);

  useEffect(() => {
    setOpenMenu(false);
    setOpenUser(false);
  }, [user]);

  const submitSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const q = keyword.trim();
    navigate(q ? `/products?q=${encodeURIComponent(q)}` : "/products");
  };

  return (
    <header className="sticky top-0 z-50 bg-white shadow-[0_2px_14px_rgba(38,43,64,0.06)]">
      {/* Top bar */}
      <div className="bg-brand text-white">
        <div className="container-page flex h-9 items-center justify-between text-xs">
          <button className="flex items-center gap-1.5 text-white/90 hover:text-white">
            <MapPin className="h-3.5 w-3.5" />
            <span>Giao đến: <b className="font-semibold">TP.HCM</b></span>
            <ChevronDown className="h-3.5 w-3.5" />
          </button>
          <div className="hidden items-center gap-5 sm:flex">
            <span className="text-white/85">Tiếng Việt</span>
            <a href="tel:19001234" className="flex items-center gap-1.5 text-white/90 hover:text-white">
              <Headphones className="h-3.5 w-3.5" /> Hỗ trợ 1900 1234
            </a>
            {!user && (
              <Link to="/login" className="flex items-center gap-1.5 hover:text-white">
                <UserIcon className="h-3.5 w-3.5" /> Đăng nhập
              </Link>
            )}
            <Link to="/cart" className="flex items-center gap-1.5 hover:text-white">
              <ShoppingCart className="h-3.5 w-3.5" /> Giỏ hàng
              {count > 0 && (
                <span className="rounded-full bg-gold px-1.5 text-[10px] font-bold text-ink">{count}</span>
              )}
            </Link>
          </div>
        </div>
      </div>

      {/* Main header */}
      <div className="container-page flex items-center gap-3 py-3 lg:gap-8">
        <button
          className="flex h-10 w-10 items-center justify-center rounded-full hover:bg-surface lg:hidden"
          onClick={() => setOpenMenu((v) => !v)}
          aria-label="Mở menu"
        >
          {openMenu ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
        </button>

        <Link to="/" className="flex shrink-0 items-center gap-2">
          <span className="flex h-10 w-10 items-center justify-center rounded-2xl bg-brand text-white shadow-float">
            <PawPrint className="h-6 w-6" />
          </span>
          <span className="text-2xl font-bold leading-none tracking-tight text-brand">
            paw<span className="text-ink">mart</span>
          </span>
        </Link>

        <form onSubmit={submitSearch} className="relative hidden flex-1 sm:block">
          <input
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            placeholder="Tìm kiếm sản phẩm, thương hiệu..."
            className="w-full rounded-full border border-line bg-surface/70 py-2.5 pl-4 pr-12 text-sm outline-none transition focus:border-brand focus:bg-white focus:ring-2 focus:ring-brand/15"
          />
          <button
            type="submit"
            className="absolute right-1 top-1/2 flex h-9 w-9 -translate-y-1/2 items-center justify-center rounded-full bg-brand text-white transition hover:bg-brand-dark"
            aria-label="Tìm kiếm"
          >
            <Search className="h-4 w-4" />
          </button>
        </form>

        <div className="ml-auto flex items-center gap-2">
          <a href="tel:19001234" className="hidden items-center gap-2 rounded-xl px-2 py-1 xl:flex">
            <Phone className="h-5 w-5 text-brand" />
            <span className="leading-tight">
              <span className="block text-[11px] text-ink-muted">Hotline đặt hàng</span>
              <span className="block text-sm font-bold text-brand">1900 1234</span>
            </span>
          </a>

          <Link
            to="/cart"
            className="relative flex h-10 w-10 items-center justify-center rounded-full hover:bg-surface sm:hidden"
            aria-label="Giỏ hàng"
          >
            <ShoppingCart className="h-5 w-5" />
            {count > 0 && (
              <span className="absolute -right-0.5 -top-0.5 flex h-5 min-w-5 items-center justify-center rounded-full bg-brand px-1 text-[10px] font-bold text-white">
                {count}
              </span>
            )}
          </Link>

          {user ? (
            <div className="relative hidden sm:block">
              <button
                onClick={() => setOpenUser((v) => !v)}
                className="flex items-center gap-2 rounded-full border border-line px-2 py-1.5 pr-3 text-sm font-semibold hover:border-brand hover:text-brand"
              >
                <span className="flex h-7 w-7 items-center justify-center rounded-full bg-brand-soft text-brand">
                  {user.fullName.charAt(0).toUpperCase()}
                </span>
                <span className="max-w-[110px] truncate">
                  {user.role === "ADMIN" ? "Quản trị" : user.fullName.split(" ").slice(-1)[0]}
                </span>
                <ChevronDown className="h-4 w-4" />
              </button>
              {openUser && (
                <div className="absolute right-0 top-12 w-56 overflow-hidden rounded-xl border border-line bg-white p-1.5 shadow-lg">
                  <div className="px-3 py-2">
                    <p className="truncate text-sm font-bold">{user.fullName}</p>
                    <p className="truncate text-xs text-ink-muted">{user.email}</p>
                  </div>
                  <div className="my-1 h-px bg-line" />
                  <Link to="/account" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-surface">
                    <UserIcon className="h-4 w-4 text-ink-muted" /> Tài khoản của tôi
                  </Link>
                  <Link to="/account?tab=orders" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm hover:bg-surface">
                    <Package className="h-4 w-4 text-ink-muted" /> Đơn hàng
                  </Link>
                  {user.role === "ADMIN" && (
                    <Link to="/admin" className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-semibold text-brand hover:bg-brand-soft">
                      <PawPrint className="h-4 w-4" /> Quản trị
                    </Link>
                  )}
                  <button
                    onClick={() => {
                      logout();
                      navigate("/");
                    }}
                    className="flex w-full items-center gap-2 rounded-lg px-3 py-2 text-left text-sm text-rose-600 hover:bg-rose-50"
                  >
                    <LogOut className="h-4 w-4" /> Đăng xuất
                  </button>
                </div>
              )}
            </div>
          ) : (
            <Link to="/login" className="btn-primary btn-sm hidden sm:inline-flex">
              Đăng nhập
            </Link>
          )}
        </div>
      </div>

      {/* Search on mobile */}
      <div className="container-page pb-3 sm:hidden">
        <form onSubmit={submitSearch} className="relative">
          <input
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            placeholder="Tìm kiếm sản phẩm..."
            className="w-full rounded-full border border-line bg-surface/70 py-2.5 pl-4 pr-11 text-sm outline-none focus:border-brand focus:bg-white"
          />
          <button type="submit" className="absolute right-1 top-1/2 flex h-8 w-8 -translate-y-1/2 items-center justify-center rounded-full bg-brand text-white">
            <Search className="h-4 w-4" />
          </button>
        </form>
      </div>

      {/* Nav */}
      <nav className="hidden border-t border-line lg:block">
        <div className="container-page flex h-11 items-center justify-between">
          <div className="flex items-center gap-1">
            {NAV.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.to === "/"}
                className={({ isActive }) =>
                  `rounded-lg px-3 py-1.5 text-sm font-semibold transition hover:bg-brand-soft hover:text-brand ${
                    isActive && item.to === "/" ? "text-brand" : "text-ink"
                  }`
                }
              >
                {item.label}
              </NavLink>
            ))}
            <Link to="/products?sort=newest" className="rounded-lg px-3 py-1.5 text-sm font-semibold text-orange-600 hover:bg-orange-50">
              Khuyến mãi
            </Link>
          </div>
          <span className="text-xs font-semibold text-orange-600">
            Tiết kiệm đến 25% khi là thành viên PawMart
          </span>
        </div>
      </nav>

      {/* Mobile menu */}
      {openMenu && (
        <div className="border-t border-line bg-white px-4 py-3 lg:hidden">
          <div className="grid gap-1">
            {NAV.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className="rounded-lg px-3 py-2 text-sm font-semibold hover:bg-surface"
                onClick={() => setOpenMenu(false)}
              >
                {item.label}
              </NavLink>
            ))}
            {user ? (
              <>
                <Link to="/account" className="rounded-lg px-3 py-2 text-sm font-semibold hover:bg-surface" onClick={() => setOpenMenu(false)}>
                  Tài khoản
                </Link>
                {user.role === "ADMIN" && (
                  <Link to="/admin" className="rounded-lg px-3 py-2 text-sm font-semibold text-brand hover:bg-brand-soft" onClick={() => setOpenMenu(false)}>
                    Quản trị
                  </Link>
                )}
                <button
                  onClick={() => {
                    logout();
                    setOpenMenu(false);
                    navigate("/");
                  }}
                  className="rounded-lg px-3 py-2 text-left text-sm font-semibold text-rose-600 hover:bg-rose-50"
                >
                  Đăng xuất
                </button>
              </>
            ) : (
              <Link to="/login" className="rounded-lg bg-brand px-3 py-2 text-center text-sm font-semibold text-white" onClick={() => setOpenMenu(false)}>
                Đăng nhập
              </Link>
            )}
          </div>
        </div>
      )}
    </header>
  );
}
