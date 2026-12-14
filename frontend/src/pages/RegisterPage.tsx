import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Gift, Loader2, Lock, Mail, Phone, User } from "lucide-react";
import { errorMessage } from "../lib/api";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";

export default function RegisterPage() {
  const { register } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [phone, setPhone] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [loading, setLoading] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (password !== confirm) {
      toast("Mật khẩu nhập lại không khớp", "error");
      return;
    }
    setLoading(true);
    try {
      const user = await register({ fullName, email, phone, password });
      toast(`Chào mừng ${user.fullName} đến với PawMart!`, "success");
      navigate("/", { replace: true });
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container-page py-10">
      <div className="mx-auto max-w-lg card p-6 sm:p-8">
        <div className="text-center">
          <span className="mx-auto flex h-12 w-12 items-center justify-center rounded-2xl bg-brand-soft text-brand">
            <Gift className="h-6 w-6" />
          </span>
          <h1 className="mt-3 text-2xl font-bold">Tạo tài khoản PawMart</h1>
          <p className="mt-1 text-sm text-ink-muted">Thành viên mới nhận ngay voucher 30.000đ.</p>
        </div>

        <form onSubmit={submit} className="mt-6 space-y-4">
          <div>
            <label className="label">Họ và tên *</label>
            <div className="relative">
              <User className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
              <input required value={fullName} onChange={(e) => setFullName(e.target.value)} className="input pl-9" placeholder="Nguyễn Văn A" />
            </div>
          </div>
          <div>
            <label className="label">Email *</label>
            <div className="relative">
              <Mail className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
              <input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} className="input pl-9" placeholder="email@example.com" />
            </div>
          </div>
          <div>
            <label className="label">Số điện thoại</label>
            <div className="relative">
              <Phone className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
              <input value={phone} onChange={(e) => setPhone(e.target.value)} className="input pl-9" placeholder="0912 345 678" />
            </div>
          </div>
          <div className="grid gap-3 sm:grid-cols-2">
            <div>
              <label className="label">Mật khẩu *</label>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
                <input type="password" required minLength={6} value={password} onChange={(e) => setPassword(e.target.value)} className="input pl-9" placeholder="Tối thiểu 6 ký tự" />
              </div>
            </div>
            <div>
              <label className="label">Nhập lại mật khẩu *</label>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
                <input type="password" required minLength={6} value={confirm} onChange={(e) => setConfirm(e.target.value)} className="input pl-9" placeholder="Nhập lại" />
              </div>
            </div>
          </div>

          <button disabled={loading} className="btn-primary btn-lg w-full">
            {loading ? <><Loader2 className="h-4 w-4 animate-spin" /> Đang tạo tài khoản...</> : "Đăng ký"}
          </button>
        </form>

        <p className="mt-5 text-center text-sm text-ink-muted">
          Đã có tài khoản?{" "}
          <Link to="/login" className="font-semibold text-brand hover:underline">Đăng nhập</Link>
        </p>
      </div>
    </div>
  );
}
