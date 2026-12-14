import { Link } from "react-router-dom";

export default function NotFoundPage() {
  return (
    <div className="container-page flex flex-col items-center justify-center py-24 text-center">
      <p className="text-6xl">🐾</p>
      <h1 className="mt-4 text-4xl font-bold text-brand">404</h1>
      <p className="mt-2 text-lg font-semibold">Boss đi lạc mất rồi!</p>
      <p className="mt-1 text-sm text-ink-muted">Trang bạn tìm không tồn tại hoặc đã được di chuyển.</p>
      <div className="mt-6 flex gap-3">
        <Link to="/" className="btn-primary btn-md">Về trang chủ</Link>
        <Link to="/products" className="btn-outline btn-md">Xem sản phẩm</Link>
      </div>
    </div>
  );
}
