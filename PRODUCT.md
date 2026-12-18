# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Primary: pet owners in Vietnam — especially Da Nang — shopping on phone or desktop for food, litter, toys, and accessories. They browse by pet type and brand, compare prices, apply vouchers, spend loyalty points, pay by COD or bank transfer, and track or cancel orders.

Secondary: the shop owner and staff, who run daily operations from `/admin` — advancing orders through the status matrix, confirming bank transfers, managing products and vouchers, adding internal notes, and reading revenue reports.

Tertiary: a course lecturer evaluating the project. PawMart is also a Java Web đồ án, and the same UI must hold up in a demo/defense where the Servlet/JSP/JDBC structure is inspected.

## Product Purpose

PawMart is the storefront and back office for a real small Vietnamese pet shop. It exists so local pet owners can order quickly and reliably, and so a small team can run the shop without a heavy platform. Success means: a real customer can complete an order end to end; staff can operate the catalog, orders, vouchers, and payments; and the implementation remains a clear, defensible Servlet/JSP/JDBC course project.

## Positioning

A local Da Nang pet shop that competes on speed and trust rather than catalog size: 2-hour delivery inside the city, free nationwide shipping over 500,000₫, loyalty points, and vouchers — run by a small shop people can reach directly. The entire store runs on plain Servlet/JSP/JDBC, so the project also serves as a transparent reference implementation a second-year student can read and defend.

## Operating Context

Customers use Vietnamese on mobile and desktop; many arrive from social links and expect fast answers. Checkout supports COD or manual bank transfer; bank transfers are confirmed by staff, not a gateway. Orders follow PENDING → CONFIRMED → SHIPPING → COMPLETED, with CANCELLED as the other terminal state; customers may cancel only while PENDING.

Staff work from `/admin` during shop hours: filter and advance orders, confirm transfers, manage products (including soft delete/restore with an audit trail), maintain vouchers, and review revenue by day/month/year (COMPLETED orders only).

Development and demo run on Maven + Tomcat 9 with an H2 file database by default (MySQL optional); first run auto-creates and seeds the schema. Demo accounts: `admin@pawmart.vn` / `Admin@123` and `demo@pawmart.vn` / `Demo@123`.

## Capabilities and Constraints

Confirmed customer capabilities: home page; catalog search, filter by category and dog/cat, sort, pagination; product detail; session cart with a free-shipping threshold; checkout with a saved address book, voucher codes, point redemption (1 point = 1,000₫), COD or bank transfer; account editing, order history, PENDING cancellation; payment history; voucher listing.

Confirmed admin capabilities: revenue dashboard (COMPLETED orders only) by day/month/year; product CRUD, stop selling, soft delete/restore with reason and audit trail; order filtering and status changes through `OrderStatusRules`; internal order notes; bank-transfer payment confirmation; full voucher management.

Technology constraints are binding: Servlet 4.0 (`javax.servlet`), JSP 2.3 + JSTL 1.2, plain JDBC with `PreparedStatement`, Apache Tomcat 9 (not 10+), Maven WAR packaging, BCrypt passwords, H2 file database by default with MySQL as an option, and vanilla CSS/JavaScript. No Spring, React, TypeScript, JPA/Hibernate, Tailwind, or CSS preprocessors.

Deliberate omissions (documented, not bugs): no product variants/SKU; the cart stays in session rather than the database; no REST API; no online payment gateway (manual transfer confirmation); no CSRF tokens; no image upload; simplified connection handling.

Undecided or missing: real product photography and real inventory (the current catalog is seed data); real bank account details (the order page still shows a placeholder MB Bank account, `0123 456 789`); production hosting and domain; whether a real connection pool is added.

## Brand Commitments

The shop name is PawMart and is real, not a placeholder. The site speaks Vietnamese with a playful, direct voice ("Boss đói rồi!", "PawMart giao ngay"), and that voice is part of the brand. Existing assets include the paw favicon and a set of SVG product illustrations; there is no logo system, photography, or testimonial library yet.

## Evidence on Hand

- `README.md`, `pawmart-jsp/README.md`, `pawmart-jsp/HUONG-DAN-CODE.md`: feature list, architecture, demo accounts, known simplifications, and a test record (115 automated HTTP checks passing; responsive checks at 320–1920px).
- `pawmart-jsp/backend/src/main/resources/sql/seed.sql`: 6 categories, 16 sample products, 3 vouchers (WELCOME15, PAW10, GIAM20), and 2 demo accounts.
- `pawmart-jsp/frontend/images/products/p1.svg`–`p24.svg`: 24 SVG product illustrations (sample art, not real product photos).
- Real customer reviews, press, real product photos, and real bank details are absent; do not fabricate them.

## Product Principles

1. **Real shop first.** The delivery, free-shipping, points, and returns promises are operating commitments; never present them as decorative marketing.
2. **Readable beats clever.** Prefer explicit Servlet/JSP/JDBC code a second-year student can trace and defend over abstraction.
3. **Complete flows over feature breadth.** A customer order and a staff order cycle must work end to end before new surface area is added.
4. **Playful, never careless.** The voice can joke; prices, stock, order states, and payment instructions must stay exact.
5. **Keep the stack honest.** No framework smuggled in; document every deliberate simplification where a reviewer will look.

## Accessibility & Inclusion

No formal accessibility standard is required. Keep good practice: semantic HTML, visible keyboard focus, readable contrast, labeled form controls, and status messages that do not rely on color alone. Do not claim WCAG conformance.
