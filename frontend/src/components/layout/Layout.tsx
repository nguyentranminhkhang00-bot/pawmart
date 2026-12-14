import { Outlet } from "react-router-dom";
import { MessageCircle } from "lucide-react";
import Header from "./Header";
import Footer from "./Footer";

export default function Layout() {
  return (
    <div className="flex min-h-screen flex-col">
      <Header />
      <main className="flex-1">
        <Outlet />
      </main>
      <Footer />
      <button
        className="fixed bottom-6 right-5 z-40 flex h-12 w-12 items-center justify-center rounded-full bg-brand text-white shadow-float transition hover:bg-brand-dark"
        aria-label="Hỗ trợ trực tuyến"
        onClick={() => window.open("https://zalo.me", "_blank")}
      >
        <MessageCircle className="h-6 w-6" />
      </button>
    </div>
  );
}
