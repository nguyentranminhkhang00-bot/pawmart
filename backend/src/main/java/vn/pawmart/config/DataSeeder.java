package vn.pawmart.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.pawmart.entity.*;
import vn.pawmart.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final BrandRepository brands;
    private final ProductRepository products;
    private final ReviewRepository reviews;
    private final VoucherRepository vouchers;
    private final BlogPostRepository posts;
    private final StoreRepository stores;
    private final OrderRepository orders;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, CategoryRepository categories, BrandRepository brands,
                      ProductRepository products, ReviewRepository reviews, VoucherRepository vouchers,
                      BlogPostRepository posts, StoreRepository stores, OrderRepository orders,
                      PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.brands = brands;
        this.products = products;
        this.reviews = reviews;
        this.vouchers = vouchers;
        this.posts = posts;
        this.stores = stores;
        this.orders = orders;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (products.count() > 0) return;
        seedUsers();
        seedCatalog();
        seedProducts();
        seedReviews();
        seedVouchers();
        seedPosts();
        seedStores();
        seedOrders();
    }

    private void seedUsers() {
        AppUser admin = new AppUser();
        admin.setFullName("Quản trị viên PawMart");
        admin.setEmail("admin@pawmart.vn");
        admin.setPhone("0901234567");
        admin.setPasswordHash(encoder.encode("Admin@123"));
        admin.setRole(Role.ADMIN);
        admin.setPoints(0);
        users.save(admin);

        AppUser demo = new AppUser();
        demo.setFullName("Nguyễn Minh Anh");
        demo.setEmail("demo@pawmart.vn");
        demo.setPhone("0912345678");
        demo.setPasswordHash(encoder.encode("Demo@123"));
        demo.setRole(Role.CUSTOMER);
        demo.setPoints(320);
        users.save(demo);
    }

    private void seedCatalog() {
        cat("Thức ăn hạt cho mèo", "hat-cho-meo", PetType.CAT, "🐟", 1,
                "Hạt khô dinh dưỡng cho mèo mọi lứa tuổi");
        cat("Pate & thức ăn ướt cho mèo", "pate-cho-meo", PetType.CAT, "🥫", 2,
                "Pate, súp thưởng giàu nước cho mèo");
        cat("Thức ăn hạt cho chó", "hat-cho-cho", PetType.DOG, "🦴", 3,
                "Hạt khô cho chó con, chó trưởng thành và chó lớn");
        cat("Pate & thức ăn ướt cho chó", "pate-cho-cho", PetType.DOG, "🍖", 4,
                "Pate lon, xúc xích thưởng cho cún");
        cat("Sữa tắm & vệ sinh", "sua-tam-ve-sinh", PetType.ALL, "🧴", 5,
                "Sữa tắm, khăn ướt, nước hoa cho thú cưng");
        cat("Phụ kiện & đồ chơi", "phu-kien-do-choi", PetType.ALL, "🎾", 6,
                "Dây dắt, đồ chơi, cần cào móng");
        cat("Nhà & đệm nằm", "nha-dem", PetType.ALL, "🏠", 7,
                "Đệm êm, nhà ngủ cho chó mèo");
        cat("Sức khỏe & vitamin", "suc-khoe-vitamin", PetType.ALL, "💊", 8,
                "Vitamin, thực phẩm bổ sung, chăm sóc sức khỏe");

        brand("Royal Canin", "royal-canin", "Pháp", "Thức ăn cao cấp theo từng giống và độ tuổi");
        brand("Whiskas", "whiskas", "Mỹ", "Thương hiệu thức ăn mèo quen thuộc toàn cầu");
        brand("Pedigree", "pedigree", "Mỹ", "Dinh dưỡng cho chó khỏe mạnh, lông mượt");
        brand("Me-O", "me-o", "Thái Lan", "Thức ăn cho mèo với hương vị cá biển");
        brand("Minino", "minino", "Việt Nam", "Hạt mèo nội địa, giá tốt cho mọi nhà");
        brand("Catsrang", "catsrang", "Hàn Quốc", "Hạt mèo phổ thông được yêu thích");
        brand("Nekko", "nekko", "Việt Nam", "Pate sốt cho mèo kén ăn");
        brand("Kit Cat", "kit-cat", "Singapore", "Sản phẩm vệ sinh và phụ kiện cho mèo");
        brand("SmartHeart", "smartheart", "Thái Lan", "Thức ăn cho chó mèo giá hợp lý");
        brand("Alpha Pet", "alpha-pet", "Việt Nam", "Pate và hạt cho chó mèo");
    }

    private void seedProducts() {
        // ===== Mèo - hạt =====
        product("Hạt Whiskas Adult Cho Mèo Trưởng Thành 1.1kg", "hat-cho-meo", "whiskas",
                165000, 145000L, 120, "Túi 1.1kg", 1710, 4.9, 210, true, "p1.svg",
                "Vị cá ngừ và thịt gà, giàu protein, giúp mèo khỏe mạnh và lông mượt.",
                "Công thức đặc biệt với Omega 3 & 6 và kẽm giúp da khỏe, lông bóng. Hạt nhỏ vừa miệng, phù hợp mèo trên 1 tuổi.");
        product("Hạt Me-O Vị Cá Thu Cho Mèo 1.2kg", "hat-cho-meo", "me-o",
                155000, 139000L, 150, "Túi 1.2kg", 1520, 4.8, 180, true, "p2.svg",
                "Hương cá thu biển tự nhiên, bổ sung taurine cho mắt sáng.",
                "Me-O cung cấp đầy đủ dưỡng chất thiết yếu, hỗ trợ tiêu hóa và tăng đề kháng cho mèo ở mọi lứa tuổi.");
        product("Hạt Royal Canin Indoor 27 Cho Mèo Trong Nhà 2kg", "hat-cho-meo", "royal-canin",
                520000, 485000L, 60, "Túi 2kg", 640, 4.9, 96, true, "p3.svg",
                "Dành riêng cho mèo sống trong nhà, giảm rụng lông và kiểm soát búi lông.",
                "Công thức Indoor 27 giúp kiểm soát mùi phân, hỗ trợ tiêu hóa và giảm thiểu búi lông nhờ hàm lượng chất xơ phù hợp.");
        product("Hạt Minino YUM Vị Hải Sản 400g", "hat-cho-meo", "minino",
                92000, 82000L, 200, "Gói 400g", 880, 4.7, 120, false, "p4.svg",
                "Hạt mèo vị hải sản, hạt nhỏ dễ ăn, giá tiết kiệm.",
                "Minino YUM phù hợp mèo từ 2 tháng tuổi, bổ sung vitamin và khoáng chất giúp mèo phát triển toàn diện.");
        product("Hạt Catsrang Mọi Lứa Tuổi 500g", "hat-cho-meo", "catsrang",
                78000, 71000L, 180, "Gói 500g", 760, 4.6, 88, false, "p5.svg",
                "Thức ăn hạt cân bằng dinh dưỡng cho mèo mọi lứa tuổi.",
                "Catsrang kết hợp cá biển và thịt gà, giúp mèo ăn ngon miệng và duy trì cân nặng hợp lý.");
        product("Hạt PetQ Macaron Topping Thịt Sấy 200g", "hat-cho-meo", "me-o",
                125000, 108000L, 90, "Gói 200g", 410, 4.8, 64, false, "p6.svg",
                "Hạt mèo dạng macaron kèm topping thịt sấy hấp dẫn.",
                "Thiết kế viên hạt mềm, thơm mùi thịt sấy, phù hợp cả mèo kén ăn và mèo con đang tập ăn hạt.");

        // ===== Mèo - pate =====
        product("Pate Mèo Dạng Sốt Nekko Gravy 70g", "pate-cho-meo", "nekko",
                12000, 10500L, 500, "Gói 70g", 2310, 5.0, 1851, true, "p7.svg",
                "Pate dạng sốt mịn, thơm vị cá ngừ, mèo kén ăn cũng mê.",
                "Nekko Gravy bổ sung độ ẩm giúp mèo lười uống nước vẫn đủ nước mỗi ngày. Dùng trực tiếp hoặc trộn với hạt.");
        product("Pate Cho Mèo Me-O Wet Giàu Dinh Dưỡng 80g", "pate-cho-meo", "me-o",
                15000, 13000L, 450, "Gói 80g", 1551, 4.9, 240, true, "p8.svg",
                "Pate mèo vị cá biển, giàu protein và nước.",
                "Me-O Wet dạng pate mịn, dễ tiêu hóa, phù hợp bữa phụ hằng ngày cho mèo từ 3 tháng tuổi.");
        product("Pate Cho Mèo Mr Vet 70g", "pate-cho-meo", "nekko",
                12000, 10000L, 400, "Gói 70g", 433, 4.8, 120, false, "p9.svg",
                "Pate mèo thơm ngon, bổ sung vitamin và khoáng chất.",
                "Mr Vet với thành phần thịt thật, không chất bảo quản tổng hợp, an toàn cho mèo mọi lứa tuổi.");
        product("Pate Cho Chó Mèo Alpha Pet Lon 400g", "pate-cho-meo", "alpha-pet",
                45000, 38000L, 200, "Lon 400g", 510, 4.7, 98, false, "p10.svg",
                "Pate lon cỡ lớn dùng cho cả chó và mèo, tiết kiệm.",
                "Alpha Pet dạng pate đặc, giàu dinh dưỡng, phù hợp trộn cơm hoặc ăn trực tiếp cho thú cưng từ 4 tháng tuổi.");

        // ===== Chó - hạt =====
        product("Hạt Pedigree Adult Cho Chó Trưởng Thành 1.5kg", "hat-cho-cho", "pedigree",
                195000, 172000L, 110, "Túi 1.5kg", 980, 4.9, 205, true, "p11.svg",
                "Hạt vị bò và rau củ, giúp chó khỏe xương và tiêu hóa tốt.",
                "Pedigree bổ sung canxi và photpho theo tỷ lệ chuẩn, hỗ trợ xương chắc khỏe cho chó trưởng thành từ 1 tuổi.");
        product("Hạt Royal Canin Mini Adult 2kg", "hat-cho-cho", "royal-canin",
                610000, 565000L, 50, "Túi 2kg", 420, 4.9, 78, true, "p12.svg",
                "Dành cho chó nhỏ dưới 10kg, hạt nhỏ vừa miệng.",
                "Công thức Mini Adult hỗ trợ năng lượng cho chó năng động, bổ sung Omega 6 và biotin cho lông mượt.");
        product("Hạt SmartHeart Cho Chó 1kg", "hat-cho-cho", "smartheart",
                135000, 119000L, 160, "Túi 1kg", 690, 4.6, 85, false, "p13.svg",
                "Hạt chó vị gà, giá hợp lý cho chó mọi giống.",
                "SmartHeart cung cấp protein chất lượng cao, vitamin E và selen giúp tăng đề kháng cho chó.");
        product("Hạt Alpha Pet Cho Chó 1.5kg", "hat-cho-cho", "alpha-pet",
                149000, 129000L, 140, "Túi 1.5kg", 520, 4.5, 70, false, "p14.svg",
                "Hạt chó vị thịt bò, phù hợp chó trưởng thành.",
                "Alpha Pet kết hợp thịt bò và rau xanh, giúp chó ăn ngon và duy trì cân nặng ổn định.");

        // ===== Chó - pate =====
        product("Pate Cho Chó Pedigree Lon 400g", "pate-cho-cho", "pedigree",
                42000, 36000L, 220, "Lon 400g", 870, 4.8, 150, false, "p15.svg",
                "Pate chó vị bò và gan, mềm mịn, thơm ngon.",
                "Pedigree Wet bổ sung độ ẩm, dùng làm bữa chính hoặc trộn hạt cho chó từ 1 tuổi.");
        product("Pate Cho Chó SmartHeart Lon 400g", "pate-cho-cho", "smartheart",
                38000, 33000L, 240, "Lon 400g", 610, 4.6, 92, false, "p16.svg",
                "Pate chó vị gà, giàu dinh dưỡng, dễ tiêu hóa.",
                "SmartHeart Wet phù hợp chó kén ăn, giúp bổ sung nước và năng lượng cho bữa ăn hằng ngày.");
        product("Xúc Xích Thưởng Pedigree Cho Chó 15g x 12", "pate-cho-cho", "pedigree",
                48000, 42000L, 300, "Gói 12 thanh", 1240, 4.9, 210, false, "p17.svg",
                "Snack thưởng huấn luyện, thơm mùi thịt, chó cực thích.",
                "Xúc xích Pedigree dùng làm phần thưởng khi huấn luyện, dễ chia nhỏ và tiện mang theo.");

        // ===== Vệ sinh =====
        product("Sữa Tắm Kit Cat Cho Mèo 500ml", "sua-tam-ve-sinh", "kit-cat",
                165000, 145000L, 100, "Chai 500ml", 380, 4.8, 64, false, "p18.svg",
                "Sữa tắm dịu nhẹ, khử mùi, không gây kích ứng da mèo.",
                "Kit Cat với chiết xuất thiên nhiên, pH cân bằng, giúp lông mèo mềm mượt và thơm lâu.");
        product("Khăn Giấy Ướt Kit Cat 80 Miếng", "sua-tam-ve-sinh", "kit-cat",
                65000, 55000L, 200, "Hộp 80 miếng", 920, 4.7, 110, false, "p19.svg",
                "Khăn ướt tắm khô, làm sạch nhanh cho chó mèo.",
                "Tiện lợi cho những ngày bận rộn hoặc khi thú cưng chưa thể tắm nước. Không cần xả lại.");
        product("Nước Hoa Cho Thú Cưng 100ml", "sua-tam-ve-sinh", "kit-cat",
                120000, 99000L, 80, "Chai 100ml", 260, 4.5, 42, false, "p20.svg",
                "Hương thơm dịu, giúp thú cưng thơm mát cả ngày.",
                "Xịt trực tiếp lên lông, tránh vùng mắt và miệng. An toàn cho chó mèo trên 3 tháng tuổi.");

        // ===== Phụ kiện =====
        product("Đồ Chơi Chuột Bông Cho Mèo", "phu-kien-do-choi", "kit-cat",
                45000, 39000L, 250, "Cái", 1340, 4.7, 160, false, "p21.svg",
                "Đồ chơi chuột bông có tiếng kêu, kích thích bản năng săn mồi.",
                "Chất liệu vải mềm an toàn, có chuông nhỏ thu hút sự chú ý của mèo.");
        product("Dây Dắt Chó Chống Giật Size M", "phu-kien-do-choi", "alpha-pet",
                185000, 159000L, 70, "Cái", 210, 4.6, 38, false, "p22.svg",
                "Dây dắt bản to, chống giật, an toàn khi đi dạo.",
                "Khóa kim loại chắc chắn, dây dù bền, phù hợp chó 10-25kg.");
        product("Cần Cào Móng Cho Mèo 3 Tầng", "phu-kien-do-choi", "kit-cat",
                320000, 289000L, 45, "Cái", 175, 4.8, 52, false, "p23.svg",
                "Cần cào 3 tầng giúp mèo mài móng, bảo vệ sofa.",
                "Bề mặt sisal bền bỉ, kèm bóng treo và đế chống trượt, tiết kiệm diện tích.");

        // ===== Nhà & đệm =====
        product("Đệm Nằm Cho Chó Mèo Size M", "nha-dem", "alpha-pet",
                260000, 229000L, 55, "Cái", 240, 4.7, 46, false, "p24.svg",
                "Đệm êm, vỏ tháo giặt được, phù hợp chó mèo dưới 10kg.",
                "Ruột bông gòn đàn hồi tốt, vỏ vải nhung mềm, có thể giặt máy ở chế độ nhẹ.");
    }

    private void seedReviews() {
        record Seed(String slug, int[] stars, String[] comments) {}
        List<Seed> data = List.of(
                new Seed("hat-whiskas-adult-cho-meo-truong-thanh-1-1kg",
                        new int[]{5, 4},
                        new String[]{"Mèo nhà mình rất thích, hạt thơm và nhỏ vừa.", "Giao nhanh, đóng gói kỹ. Sẽ mua lại."}),
                new Seed("pate-meo-dang-sot-nekko-gravy-70g",
                        new int[]{5, 5, 5},
                        new String[]{"Mèo kén ăn nhà mình cũng ăn hết sạch.", "Giá tốt, mua combo cho tiết kiệm.", "Bé nhà mình nghiện món này luôn."}),
                new Seed("hat-pedigree-adult-cho-cho-truong-thanh-1-5kg",
                        new int[]{5, 4},
                        new String[]{"Cún ăn hợp, lông mượt hơn hẳn.", "Đóng gói chắc chắn, giao trong 2h đúng như cam kết."}),
                new Seed("hat-royal-canin-indoor-27-cho-meo-trong-nha-2kg",
                        new int[]{5, 4},
                        new String[]{"Hơi đắt nhưng chất lượng xứng đáng.", "Mèo nhà mình giảm rụng lông rõ rệt."})
        );

        for (Seed seed : data) {
            Product product = products.findBySlug(seed.slug()).orElse(null);
            if (product == null) continue;
            for (int i = 0; i < seed.comments().length; i++) {
                Review r = new Review();
                r.setProduct(product);
                r.setAuthorName(i % 2 == 0 ? "Minh A." : "Thu H.");
                r.setRating(seed.stars()[i]);
                r.setComment(seed.comments()[i]);
                r.setCreatedAt(LocalDateTime.now().minusDays(3L + i * 5));
                reviews.save(r);
            }
            product.setReviewCount((int) reviews.countByProductId(product.getId()));
            product.setRating(Math.round(reviews.averageRating(product.getId()) * 10.0) / 10.0);
            products.save(product);
        }
    }

    private void seedVouchers() {
        voucher("PAW10", "Giảm 10% cho mọi đơn hàng", VoucherType.PERCENT, 10, 0, 50000L, 0);
        voucher("FREESHIP", "Miễn phí vận chuyển toàn quốc", VoucherType.FIXED, 25000, 0, null, 1);
        voucher("BOSS50K", "Giảm 50.000đ cho đơn từ 500.000đ", VoucherType.FIXED, 50000, 500000, null, 2);
        voucher("NEWBIE30", "Khách mới giảm 30.000đ từ đơn 199.000đ", VoucherType.FIXED, 30000, 199000, null, 3);
        voucher("MEOW20", "Giảm 20% tối đa 80.000đ cho đơn từ 300.000đ", VoucherType.PERCENT, 20, 300000, 80000L, 4);
    }

    private void seedPosts() {
        post("Đầu tháng cực chill – săn deal cực hời cùng PawMart",
                "dau-thang-cuc-chill-san-deal-cuc-hoi", PostCategory.PROMOTION,
                "Loạt deal đầu tháng dành cho Boss: giảm đến 25%, freeship và quà tặng kèm.",
                "Tháng mới, PawMart dành tặng loạt ưu đãi hấp dẫn cho các Sen. Giảm giá đến 25% cho thức ăn hạt, pate và phụ kiện. Đơn từ 500.000đ được miễn phí vận chuyển toàn quốc.\n\nĐặc biệt, khách hàng thành viên còn nhận thêm voucher 50.000đ cho lần mua tiếp theo. Số lượng có hạn, Sen nhanh tay nhé!");
        post("Rinh pate cho Boss khi mua Pedigree/Whiskas từ 149K",
                "rinh-pate-cho-boss-khi-mua-pedigree-whiskas-tu-149k", PostCategory.PROMOTION,
                "Mua hạt Pedigree hoặc Whiskas từ 149.000đ nhận ngay pate thưởng.",
                "Chương trình áp dụng cho đơn hàng có sản phẩm hạt Pedigree hoặc Whiskas, giá trị từ 149.000đ. Mỗi đơn được tặng 1 gói pate 70g.\n\nChương trình diễn ra đến hết tháng, áp dụng tại cửa hàng và website.");
        post("Lịch tiêm phòng cho chó mèo theo tuần tuổi và cách chăm sóc sau tiêm",
                "lich-tiem-phong-cho-cho-meo-theo-tuan-tuoi", PostCategory.CARE,
                "Hướng dẫn chi tiết lịch tiêm phòng và chăm sóc Boss sau khi tiêm.",
                "Chó mèo con cần được tiêm phòng từ 6-8 tuần tuổi. Lịch tiêm cơ bản gồm 3 mũi, mỗi mũi cách nhau 21-28 ngày, sau đó nhắc lại hằng năm.\n\nSau khi tiêm, Boss có thể mệt và bỏ ăn 1-2 ngày. Sen nên giữ ấm, cho ăn thức ăn dễ tiêu và theo dõi nhiệt độ cơ thể. Đưa đi khám ngay nếu Boss sốt cao hoặc nôn nhiều.");
        post("Khi nào nên dùng bỉm cho chó? 6 trường hợp và lưu ý khi sử dụng",
                "khi-nao-nen-dung-bim-cho-cho", PostCategory.CARE,
                "Bỉm giúp giữ vệ sinh trong nhiều tình huống, nhưng cần dùng đúng cách.",
                "Bỉm phù hợp khi chó đang ốm, sau phẫu thuật, đi du lịch, hoặc chó cái trong kỳ động dục.\n\nLưu ý chọn đúng size, thay bỉm thường xuyên và vệ sinh vùng da bên dưới để tránh viêm nhiễm.");
        post("Tuân thủ luật mới từ 1/8: dắt Boss ra ngoài an toàn và văn minh",
                "tuan-thu-luat-moi-dat-boss-ra-ngoai", PostCategory.NEWS,
                "Những điều Sen cần biết khi dắt thú cưng ra nơi công cộng.",
                "Từ ngày 1/8, việc dắt chó ra nơi công cộng cần tuân thủ quy định về rọ mõm và dây dắt. Sen nên trang bị dây dắt chắc chắn, túi đựng chất thải và luôn giữ khoảng cách an toàn với người xung quanh.");
        post("Tải app PawMart – nhận ngay combo voucher 185K",
                "tai-app-pawmart-nhan-ngay-combo-voucher-185k", PostCategory.NEWS,
                "Ưu đãi độc quyền khi đặt hàng qua ứng dụng PawMart.",
                "Tải app và đăng ký tài khoản để nhận combo voucher trị giá 185.000đ. Voucher áp dụng cho đơn hàng đầu tiên và các đơn hàng tiếp theo theo điều kiện của từng mã.\n\nNgoài ra, thành viên app được tích điểm 7.5% giá trị đơn hàng và đổi quà trong mục PawMart Club.");
    }

    private void seedStores() {
        store("PawMart Tô Hiến Thành", "17 Tô Hiến Thành, Phường 13, Quận 10", "Quận 10", "TP.HCM", "028 3862 1234");
        store("PawMart Nguyễn Thị Thập", "406 Nguyễn Thị Thập, Phường Tân Quy, Quận 7", "Quận 7", "TP.HCM", "028 3775 5678");
        store("PawMart Trần Não", "91B Trần Não, Phường Bình An, Quận 2", "Quận 2", "TP.HCM", "028 3740 2468");
        store("PawMart Trường Sa", "168 Trường Sa, Phường 12, Quận 3", "Quận 3", "TP.HCM", "028 3930 1357");
        store("PawMart Nơ Trang Long", "412 Nơ Trang Long, Phường 13, Quận Bình Thạnh", "Bình Thạnh", "TP.HCM", "028 3553 8642");
    }

    private void seedOrders() {
        AppUser demo = users.findByEmailIgnoreCase("demo@pawmart.vn").orElse(null);
        if (demo == null) return;

        OrderStatus[] statuses = {OrderStatus.COMPLETED, OrderStatus.COMPLETED, OrderStatus.SHIPPING,
                OrderStatus.CONFIRMED, OrderStatus.PENDING, OrderStatus.CANCELLED};
        int[] monthOffsets = {5, 3, 1, 0, 0, 1};
        String[][] picks = {
                {"hat-whiskas-adult-cho-meo-truong-thanh-1-1kg", "pate-meo-dang-sot-nekko-gravy-70g"},
                {"hat-pedigree-adult-cho-cho-truong-thanh-1-5kg"},
                {"sua-tam-kit-cat-cho-meo-500ml", "khan-giay-uot-kit-cat-80-mieng"},
                {"hat-royal-canin-indoor-27-cho-meo-trong-nha-2kg"},
                {"pate-cho-meo-me-o-wet-giau-dinh-duong-80g"},
                {"do-choi-chuot-bong-cho-meo"}
        };

        for (int i = 0; i < statuses.length; i++) {
            Order order = new Order();
            order.setCode("PM" + (20251200 + i * 7 + 11));
            order.setUser(demo);
            order.setCustomerName(demo.getFullName());
            order.setCustomerEmail(demo.getEmail());
            order.setReceiverName(demo.getFullName());
            order.setPhone(demo.getPhone() != null ? demo.getPhone() : "0912345678");
            order.setAddress("123 Nguyễn Văn Cừ, Phường 4, Quận 5, TP.HCM");
            order.setStatus(statuses[i]);
            order.setPaymentMethod(i % 2 == 0 ? PaymentMethod.COD : PaymentMethod.BANK_TRANSFER);
            order.setCreatedAt(LocalDateTime.now().minusMonths(monthOffsets[i]).minusDays(i));

            long subtotal = 0;
            for (String slug : picks[i]) {
                Product p = products.findBySlug(slug).orElse(null);
                if (p == null) continue;
                long price = p.getSalePrice() != null ? p.getSalePrice() : p.getPrice();
                int qty = i == 0 ? 2 : 1;
                OrderItem item = new OrderItem();
                item.setProductId(p.getId());
                item.setProductName(p.getName());
                item.setImage(p.getImage());
                item.setUnit(p.getUnit());
                item.setUnitPrice(price);
                item.setQuantity(qty);
                item.setLineTotal(price * qty);
                subtotal += price * qty;
                order.addItem(item);
            }
            long shipping = subtotal >= 500000 ? 0 : 25000;
            order.setSubtotal(subtotal);
            order.setDiscount(0);
            order.setShippingFee(shipping);
            order.setTotal(subtotal + shipping);
            orders.save(order);
        }
    }

    // ---------- helpers ----------

    private void cat(String name, String slug, PetType petType, String icon, int order, String desc) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setPetType(petType);
        c.setIcon(icon);
        c.setSortOrder(order);
        c.setDescription(desc);
        categories.save(c);
    }

    private void brand(String name, String slug, String origin, String desc) {
        Brand b = new Brand();
        b.setName(name);
        b.setSlug(slug);
        b.setOrigin(origin);
        b.setDescription(desc);
        brands.save(b);
    }

    private void product(String name, String categorySlug, String brandSlug, long price, Long salePrice,
                         int stock, String unit, int sold, double rating, int reviewCount,
                         boolean featured, String image, String shortDesc, String detail) {
        Product p = new Product();
        p.setName(name);
        p.setSlug(vn.pawmart.util.Slugify.slugify(name));
        p.setSku("PM-" + String.format("%05d", products.count() + 1));
        p.setPrice(price);
        p.setSalePrice(salePrice);
        p.setStock(stock);
        p.setUnit(unit);
        p.setSoldCount(sold);
        p.setRating(rating);
        p.setReviewCount(reviewCount);
        p.setFeatured(featured);
        p.setImage("/images/products/" + image);
        p.setShortDescription(shortDesc);
        p.setDescription(name + " – " + shortDesc
                + "\n\n" + detail
                + "\n\nHướng dẫn bảo quản: để nơi khô ráo, thoáng mát, tránh ánh nắng trực tiếp. Đậy kín sau khi mở bao bì."
                + "\n\nXuất xứ thương hiệu: " + brandSlug + ". Sản phẩm dành cho thú cưng, không dùng cho người.");
        categories.findBySlug(categorySlug).ifPresent(p::setCategory);
        brands.findBySlug(brandSlug).ifPresent(p::setBrand);
        p.getImages().add(p.getImage());
        products.save(p);
    }

    private void voucher(String code, String title, VoucherType type, long value,
                         long minOrder, Long maxDiscount, int index) {
        Voucher v = new Voucher();
        v.setCode(code);
        v.setTitle(title);
        v.setType(type);
        v.setValue(value);
        v.setMinOrder(minOrder);
        v.setMaxDiscount(maxDiscount);
        v.setStartAt(LocalDateTime.now().minusDays(10));
        v.setEndAt(LocalDateTime.now().plusMonths(2));
        v.setUsageLimit(1000);
        v.setUsedCount(index * 37);
        vouchers.save(v);
    }

    private void post(String title, String slug, PostCategory category, String excerpt, String content) {
        BlogPost p = new BlogPost();
        p.setTitle(title);
        p.setSlug(slug);
        p.setCategory(category);
        p.setExcerpt(excerpt);
        p.setContent(content);
        p.setAuthor("PawMart");
        p.setPublishedAt(LocalDateTime.now().minusDays(posts.count() * 3 + 1));
        p.setViews(120 + (int) (posts.count() * 45));
        posts.save(p);
    }

    private void store(String name, String address, String district, String city, String phone) {
        Store s = new Store();
        s.setName(name);
        s.setAddress(address);
        s.setDistrict(district);
        s.setCity(city);
        s.setPhone(phone);
        stores.save(s);
    }
}
