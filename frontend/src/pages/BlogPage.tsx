import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { Eye, Newspaper } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { BlogPost, PostCategory } from "../lib/types";
import { formatDate, POST_CATEGORY_LABEL } from "../lib/format";
import { EmptyState, Loading, SectionHeader } from "../components/SectionHeader";

const CATS: { value: "" | PostCategory; label: string; emoji: string }[] = [
  { value: "", label: "Tất cả", emoji: "📚" },
  { value: "PROMOTION", label: "Khuyến mãi", emoji: "🎉" },
  { value: "CARE", label: "Kiến thức chăm sóc", emoji: "🩺" },
  { value: "NEWS", label: "Tin tức", emoji: "📰" },
];

const GRADIENTS: Record<PostCategory, string> = {
  PROMOTION: "from-brand to-brand-light",
  CARE: "from-emerald-500 to-teal-400",
  NEWS: "from-orange-500 to-amber-400",
};

export default function BlogPage() {
  const [posts, setPosts] = useState<BlogPost[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [category, setCategory] = useState<"" | PostCategory>("");

  useEffect(() => {
    setLoading(true);
    api
      .get<BlogPost[]>("/posts", { params: category ? { category } : {} })
      .then(({ data }) => {
        setPosts(data);
        setError("");
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [category]);

  const featured = posts[0];

  return (
    <div className="container-page py-6">
      <SectionHeader
        title="PawMart's Magazine"
        subtitle="Cẩm nang chăm sóc Boss và tin tức khuyến mãi"
        icon={<Newspaper className="h-5 w-5 text-brand" />}
      />

      <div className="mb-5 flex flex-wrap gap-2">
        {CATS.map((c) => (
          <button
            key={c.value}
            onClick={() => setCategory(c.value)}
            className={`rounded-full border px-4 py-2 text-sm font-semibold transition ${
              category === c.value
                ? "border-brand bg-brand text-white"
                : "border-line bg-white text-ink-muted hover:border-brand hover:text-brand"
            }`}
          >
            {c.emoji} {c.label}
          </button>
        ))}
      </div>

      {loading ? (
        <Loading />
      ) : error ? (
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700">{error}</div>
      ) : posts.length === 0 ? (
        <EmptyState title="Chưa có bài viết" description="Nội dung đang được cập nhật." />
      ) : (
        <>
          {featured && (
            <Link
              to={`/blog/${featured.slug}`}
              className="group mb-6 grid overflow-hidden rounded-2xl border border-line bg-white md:grid-cols-2"
            >
              <div className={`flex min-h-[220px] items-center justify-center bg-gradient-to-br ${GRADIENTS[featured.category]} p-8 text-6xl text-white`}>
                {featured.category === "PROMOTION" ? "🎁" : featured.category === "CARE" ? "🐾" : "📢"}
              </div>
              <div className="flex flex-col justify-center p-6">
                <span className="text-xs font-bold uppercase tracking-wide text-brand">
                  {POST_CATEGORY_LABEL[featured.category]}
                </span>
                <h2 className="mt-2 text-xl font-bold leading-snug group-hover:text-brand sm:text-2xl">
                  {featured.title}
                </h2>
                <p className="mt-2 line-clamp-3 text-sm text-ink-muted">{featured.excerpt}</p>
                <div className="mt-4 flex items-center gap-4 text-xs text-ink-light">
                  <span>{formatDate(featured.publishedAt)}</span>
                  <span className="flex items-center gap-1"><Eye className="h-3.5 w-3.5" /> {featured.views}</span>
                  <span>{featured.author}</span>
                </div>
              </div>
            </Link>
          )}

          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {posts.slice(1).map((p) => (
              <Link key={p.id} to={`/blog/${p.slug}`} className="card group overflow-hidden transition hover:-translate-y-0.5 hover:shadow-md">
                <div className={`flex h-28 items-center justify-between bg-gradient-to-r ${GRADIENTS[p.category]} px-4 text-white`}>
                  <span className="text-xs font-bold uppercase tracking-wide">{POST_CATEGORY_LABEL[p.category]}</span>
                  <span className="text-3xl">{p.category === "PROMOTION" ? "🎉" : p.category === "CARE" ? "🩺" : "📰"}</span>
                </div>
                <div className="p-4">
                  <h3 className="line-clamp-2 text-sm font-bold leading-snug group-hover:text-brand">{p.title}</h3>
                  <p className="mt-2 line-clamp-2 text-xs text-ink-muted">{p.excerpt}</p>
                  <div className="mt-3 flex items-center gap-3 text-[11px] text-ink-light">
                    <span>{formatDate(p.publishedAt)}</span>
                    <span className="flex items-center gap-1"><Eye className="h-3 w-3" /> {p.views}</span>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        </>
      )}
    </div>
  );
}
