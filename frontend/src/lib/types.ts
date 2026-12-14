export type PetType = "DOG" | "CAT" | "ALL";
export type Role = "CUSTOMER" | "ADMIN";
export type OrderStatus = "PENDING" | "CONFIRMED" | "SHIPPING" | "COMPLETED" | "CANCELLED";
export type PaymentMethod = "COD" | "BANK_TRANSFER";
export type VoucherType = "PERCENT" | "FIXED";
export type PostCategory = "PROMOTION" | "CARE" | "NEWS";

export interface Category {
  id: number;
  name: string;
  slug: string;
  petType: PetType;
  icon?: string;
  image?: string;
  description?: string;
  sortOrder: number;
}

export interface Brand {
  id: number;
  name: string;
  slug: string;
  logo?: string;
  origin?: string;
  description?: string;
}

export interface Product {
  id: number;
  name: string;
  slug: string;
  sku?: string;
  shortDescription?: string;
  description?: string;
  price: number;
  salePrice?: number | null;
  stock: number;
  unit?: string;
  image?: string;
  images: string[];
  rating: number;
  reviewCount: number;
  soldCount: number;
  featured: boolean;
  active: boolean;
  category: Category;
  brand?: Brand;
  effectivePrice: number;
  discountPercent: number;
  createdAt: string;
}

export interface Review {
  id: number;
  authorName: string;
  rating: number;
  comment?: string;
  createdAt: string;
}

export interface Voucher {
  id: number;
  code: string;
  title: string;
  description?: string;
  type: VoucherType;
  value: number;
  minOrder: number;
  maxDiscount?: number;
  startAt?: string;
  endAt?: string;
  usageLimit: number;
  usedCount: number;
  active: boolean;
}

export interface BlogPost {
  id: number;
  title: string;
  slug: string;
  excerpt?: string;
  content?: string;
  image?: string;
  author?: string;
  category: PostCategory;
  views: number;
  publishedAt: string;
}

export interface Store {
  id: number;
  name: string;
  address: string;
  district?: string;
  city?: string;
  phone?: string;
  openHours?: string;
  mapUrl?: string;
}

export interface User {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  role: Role;
  points: number;
}

export interface Address {
  id: number;
  receiverName: string;
  phone: string;
  line: string;
  ward?: string;
  district?: string;
  city: string;
  defaultAddress: boolean;
}

export interface OrderItem {
  id: number;
  productId: number;
  productName: string;
  image?: string;
  unit?: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
}

export interface Order {
  id: number;
  code: string;
  receiverName: string;
  phone: string;
  address: string;
  note?: string;
  subtotal: number;
  discount: number;
  shippingFee: number;
  total: number;
  status: OrderStatus;
  paymentMethod: PaymentMethod;
  voucherCode?: string;
  items: OrderItem[];
  createdAt: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface HomeData {
  bestSellers: Product[];
  newest: Product[];
  categories: Category[];
  brands: Brand[];
  vouchers: Voucher[];
  posts: BlogPost[];
  stores: Store[];
}

export interface CartLine {
  productId: number;
  slug: string;
  name: string;
  image?: string;
  unit?: string;
  price: number;
  quantity: number;
  stock: number;
}

export interface Stats {
  revenue: number;
  orderCount: number;
  productCount: number;
  customerCount: number;
  pendingOrders: number;
  statusCounts: { status: OrderStatus; count: number }[];
  monthlyRevenue: { month: string; revenue: number }[];
  topProducts: { id: number; name: string; image?: string; soldCount: number; price: number }[];
}
