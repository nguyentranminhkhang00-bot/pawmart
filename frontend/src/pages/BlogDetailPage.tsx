import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft, Calendar, Eye, User } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { BlogPost } from "../lib/types";
import { formatDate, POST_CATEGORY_LABEL } from "../lib/format";
import { Loading } from "../components/SectionHeader";

export default function BlogDetailPage() {
  const { slug } = useParams();
  const [post, setPost] = useState<BlogPost | null>(null);
  const [latest, setLatest] = useState<BlogPost[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!slug) return;
    setLoading(true);
    api
      .get<BlogPost>(`/posts/${slug}`)
      .then(({ data }) => {
        setPost(data);
        setError("");
        return api.get<BlogPost[]>("/posts");
      })
      .then(({ data }) => setLatest(data.filter((p) => p.slug !== slug).slice(0, 5)))
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [slug]);

  if (loading) return <Loading />;
  if (error || !post) {
    return (
      <div className="container-page py-20 text-center">
        <p className="text-4xl">📰</p>
        <h1 className="mt-3 text-xl font-bold">Không tìm thấy bài viết</h1>
        <p className="text-sm text-ink-muted">{error}</p>
        <Link to="/blog" className="btn-primary btn-md mt-5">Về trang blog</Link>
      </div>
    );
  }

  return (
    <div className="container-page py-6">
      <Link to="/blog" className="mb-4 inline-flex items-center gap-1 text-sm font-semibold text-brand hover:underline">
        <ArrowLeft className="h-4 w-4" /> Tất cả bài viết
      </Link>

      <div className="grid gap-6 lg:grid-cols-[1fr_300px]">
        <article className="card overflow-hidden">
          <div className="flex h-40 items-center justify-between bg-gradient-to-r from-brand to-brand-light px-6 text-white">
            <span className="text-xs font-bold uppercase tracking-widest">{POST_CATEGORY_LABEL[post.category]}</span>
            <span className="text-5xl">{post.category === "PROMOTION" ? "🎉" : post.category === "CARE" ? "🩺" : "📰"}</span>
          </div>
          <div className="p-6">
            <h1 className="text-2xl font-bold leading-snug sm:text-3xl">{post.title}</h1>
            <div className="mt-3 flex flex-wrap items-center gap-4 text-xs text-ink-muted">
              <span className="flex items-center gap-1"><User className="h-3.5 w-3.5" /> {post.author}</span>
              <span className="flex items-center gap-1"><Calendar className="h-3.5 w-3.5" /> {formatDate(post.publishedAt)}</span>
              <span className="flex items-center gap-1"><Eye className="h-3.5 w-3.5" /> {post.views} lượt xem</span>
            </div>

            {post.excerpt && (
              <p className="mt-4 rounded-xl border-l-4 border-brand bg-brand-soft/40 p-3 text-sm font-medium text-ink">
                {post.excerpt}
              </p>
            )}

            <div className="mt-5 space-y-3 text-sm leading-relaxed text-ink-muted">
              {(post.content ?? "").split("\n").filter(Boolean).map((line, i) => (
                <p key={i}>{line}</p>
              ))}
            </div>

            <div className="mt-8 rounded-xl bg-surface p-4 text-sm">
              <p className="font-semibold text-ink">Cần tư vấn thêm?</p>
              <p className="mt-1 text-ink-muted">
                Gọi hotline <b className="text-brand">1900 1234</b> hoặc ghé cửa hàng PawMart gần nhất để được nhân viên
                tư vấn dinh dưỡng miễn phí cho Boss.
              </p>
            </div>
          </div>
        </article>

        <aside className="space-y-3">
          <div className="card p-4">
            <h2 className="text-sm font-bold uppercase tracking-wide">Bài viết mới</h2>
            <ul className="mt-3 space-y-3">
              {latest.map((p) => (
                <li key={p.id}>
                  <Link to={`/blog/${p.slug}`} className="group flex gap-3">
                    <span className="flex h-12 w-12 shrink-0 items-center justify-center rounded-lg bg-brand-soft text-xl">
                      {p.category === "PROMOTION" ? "🎉" : p.category === "CARE" ? "🩺" : "📰"}
                    </span>
                    <span>
                      <span className="line-clamp-2 text-xs font-semibold group-hover:text-brand">{p.title}</span>
                      <span className="mt-0.5 block text-[11px] text-ink-light">{formatDate(p.publishedAt)}</span>
                    </span>
                  </Link>
                </li>
              ))}
            </ul>
          </div>
          <Link to="/products" className="block rounded-2xl bg-gradient-to-br from-brand to-brand-light p-5 text-white">
            <p className="text-xs font-bold uppercase tracking-widest text-gold">Mua sắm</p>
            <p className="mt-2 text-lg font-bold">Ưu đãi hôm nay cho Boss</p>
            <p className="mt-1 text-sm text-white/85">Hàng chính hãng, giao nhanh 2 giờ.</p>
          </Link>
        </aside>
      </div>
    </div>
  );
}
