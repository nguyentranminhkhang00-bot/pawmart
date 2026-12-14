import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Loader2, Lock, Mail, PawPrint } from "lucide-react";
import { errorMessage } from "../lib/api";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";

export default function LoginPage() {
  const { login } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const from = (location.state as { from?: string } | null)?.from ?? "/";

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const user = await login(email, password);
      toast(`Chào mừng ${user.fullName}!`, "success");
      navigate(user.role === "ADMIN" ? "/admin" : from, { replace: true });
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container-page py-10">
      <div className="mx-auto grid max-w-4xl overflow-hidden rounded-3xl border border-line bg-white shadow-card md:grid-cols-2">
        <div className="hidden flex-col justify-between bg-gradient-to-br from-brand to-brand-light p-8 text-white md:flex">
          <div>
            <div className="flex items-center gap-2">
              <span className="flex h-10 w-10 items-center justify-center rounded-2xl bg-white/15">
                <PawPrint className="h-6 w-6" />
              </span>
              <span className="text-2xl font-bold">pawmart</span>
            </div>
            <h2 className="mt-8 text-2xl font-bold leading-snug">Chào mừng Sen trở lại!</h2>
            <p className="mt-2 text-sm text-white/80">
              Đăng nhập để theo dõi đơn hàng, tích điểm PawMart Club và nhận ưu đãi riêng cho Boss.
            </p>
          </div>
          <div className="space-y-3 text-sm">
            <p className="rounded-xl bg-white/10 p-3">
              <b>Tài khoản demo:</b> demo@pawmart.vn / Demo@123
            </p>
            <p className="rounded-xl bg-white/10 p-3">
              <b>Tài khoản admin:</b> admin@pawmart.vn / Admin@123
            </p>
          </div>
        </div>

        <div className="p-6 sm:p-8">
          <h1 className="text-2xl font-bold">Đăng nhập</h1>
          <p className="mt-1 text-sm text-ink-muted">Nhập email và mật khẩu để tiếp tục.</p>

          <form onSubmit={submit} className="mt-6 space-y-4">
            <div>
              <label className="label">Email</label>
              <div className="relative">
                <Mail className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
                <input
                  type="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="input pl-9"
                  placeholder="email@example.com"
                />
              </div>
            </div>
            <div>
              <label className="label">Mật khẩu</label>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
                <input
                  type="password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="input pl-9"
                  placeholder="••••••••"
                />
              </div>
            </div>

            <button disabled={loading} className="btn-primary btn-lg w-full">
              {loading ? <><Loader2 className="h-4 w-4 animate-spin" /> Đang đăng nhập...</> : "Đăng nhập"}
            </button>
          </form>

          <div className="mt-4 flex flex-wrap gap-2 text-xs">
            <button
              type="button"
              onClick={() => { setEmail("demo@pawmart.vn"); setPassword("Demo@123"); }}
              className="rounded-full border border-line px-3 py-1.5 font-semibold text-ink-muted hover:border-brand hover:text-brand"
            >
              Điền tài khoản khách
            </button>
            <button
              type="button"
              onClick={() => { setEmail("admin@pawmart.vn"); setPassword("Admin@123"); }}
              className="rounded-full border border-line px-3 py-1.5 font-semibold text-ink-muted hover:border-brand hover:text-brand"
            >
              Điền tài khoản admin
            </button>
          </div>

          <p className="mt-6 text-center text-sm text-ink-muted">
            Chưa có tài khoản?{" "}
            <Link to="/register" className="font-semibold text-brand hover:underline">Đăng ký ngay</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
