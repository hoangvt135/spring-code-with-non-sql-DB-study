# Kế hoạch học tập — việc đã lên kế hoạch nhưng chưa làm

File này giữ lại những việc **đã bàn và chốt** nhưng **chưa làm xong**, để khi mở session mới vẫn làm tiếp được mà không bỏ sót.

Quy ước (xem thêm mục "Kế hoạch đang chờ" trong [CLAUDE.md](../CLAUDE.md)):

- Mỗi việc là một mục `###` nằm dưới **Đang chờ**, ghi rõ: ngày lên kế hoạch, làm khi nào (điều kiện), phạm vi đã chốt, và những gì còn phải hỏi người học.
- Làm xong việc nào thì **xoá hẳn mục đó**. Không đánh dấu ✅ rồi để lại, vì để lại sẽ dễ nhầm với kế hoạch sau này.
- Hết việc thì phần **Đang chờ** chỉ còn chữ *(Không có việc nào đang chờ)*.

---

## Lộ trình hiện tại

```
13 Seeder ✅ → 14 Mongo + Redis ✅ → 15 Ảnh & mô tả ✅ → 15.5 Reset & seeder ✅
   → 16 Redis: lượt xem ✅ → 16.5 Nâng cấp Spring Boot 4.1.2 ✅ (+ Bài tập 1: JDK 25)
   → 17 Lombok @Slf4j + @Getter/@Setter ✅ (Bài tập chưa làm)
   → 18 MongoDB: đánh giá (CHƯA VIẾT) → 19 Redis cache (CHƯA VIẾT)
```

Lộ trình 16 → 17 → 18 do người học chốt ngày 2026-10-28: Redis trước (dễ), Mongo sau, cache để cuối (vì dễ vướng lỗi serialize). Ngày 2026-11-04 người học chèn thêm bài log làm **bài 17**, nên MongoDB dời xuống **18** và cache xuống **19**.

### Tiến độ code của người học (chụp ngày 2026-12-23, sẽ cũ dần, nên kiểm tra lại code trước khi dựa vào)

Tài liệu chi tiết từng chức năng theo code thật nằm ở `docs/<module>/` (tạo ngày 2026-11-10).

- **Đã archive (`docs/study/archived/`, các lần kiểm tra sau bỏ qua):** bài 01, 02, 03, 04, 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15, 15.5, 16, 16.5, 17. Bài 01, 03, 09 là lý thuyết. Bài 06 Bước 5 (`findByCategoryId` + `GET /api/products/by-category/{categoryId}`) người học đã làm ngày 2026-12-21 (chưa commit). Câu hỏi "bỏ qua bước này hay bài nên bỏ" trong mục 3 (Sửa các sai sót) đã có câu trả lời nên đã xoá.
- Bài 12 (đã archive): Bước 9 người học **cố ý bỏ** khối `!isAuthenticated()` (trang đăng nhập không cần menu) và CSS `.nav-user`, `.alert` (chỉ là trang trí). Chốt ngày 2026-12-21, tính bài là xong.
- Bài 14, 15 (đã archive ngày 2026-12-21, chưa commit): `docker-compose.yml` chế độ thường đã có `mongo`, `redis` (bài 14 Bước 2) và volume `uploads_data` (bài 15 Bước 11). ⚠️ Khác bài: file này còn chép thừa từ bản dev biến `GRADLE_USER_HOME` và volume `gradle_cache` (không dùng, vô hại).
- Bài 15.5 (đã archive): Bước 1 chỉ 1/5 lời gọi `createProduct` có mô tả (`"test"` cho iPhone 15). Người học chốt ngày 2026-12-21: dữ liệu mẫu không cần đủ như bài, tính là xong. Cũng chốt **bỏ** việc seed thêm nhiều user thường (mục Đang chờ cũ từ 2026-10-28). Script ở `script/reset-db.sh` (bài ghi `scripts/`).
- Sót nhỏ của bài 16 (đã archive): field `productRepository` trong `ProductService` thiếu `final` (vô hại, không bài nào bắt buộc). Dòng `import ...annotation.Value` thừa đã xoá trong bài 17.
- Bài 16.5 (đã archive) có làm cả **Bài tập 1** (JDK 25). Comment trong `build.gradle` vẫn ghi "Dùng Java 21" (comment cũ).
- Bài 17 (đã archive ngày 2026-12-23, chưa commit): cả 5 class có log (`ProductStatsService`, `NoSqlConnectionCheck`, `DataSeeder`, `ProductService`, `FileStorageService`) dùng `@Slf4j`, không còn import `org.slf4j`. `ModuleConfigLoader` giữ `DeferredLogFactory` đúng bài. `Product`, `Category`, `User` dùng `@Getter @Setter`, không dùng Lombok bị cấm. Bài tập chưa làm (`FileStorageService.getRoot()` vẫn viết tay, chưa có `log.debug`).
---

## Đang chờ

### 1. Viết bài 18 — Đánh giá sản phẩm bằng MongoDB

- **Lên kế hoạch:** 2026-10-28. **Viết khi** người học làm xong [bài 17](study/archived/17-lombok-slf4j-getter-setter.md), để bám theo code thật của họ. Entity `Review` (nếu là class Java) dùng `@Getter`/`@Setter` theo quy tắc Lombok trong CLAUDE.md. (Lúc lên kế hoạch đây là bài 17. Ngày 2026-11-04 dời thành 18.)
- **Phạm vi đã chốt:** mỗi sản phẩm có danh sách đánh giá (số sao 1–5, nội dung, người viết lấy từ `Principal`, thời gian) và điểm sao trung bình. Học: `@Document`, `MongoRepository` (phải `extends MongoRepository`, xem bài 14), query method kiểu `findByProductIdOrderByCreatedAtDesc`, **document lồng nhau** (danh sách trả lời nằm bên trong đánh giá), **aggregation** để tính điểm trung bình.
- **Những điểm phải dạy:** liên kết 2 DB bằng `productId` (không có JOIN, không có khoá ngoại). Xoá sản phẩm ở MySQL thì **tự xoá** đánh giá ở Mongo, giống cách bài 16 dọn Redis. Script reset của bài 15.5 đã xoá Mongo. Seeder có thể seed vài đánh giá mẫu.
- **Nơi hiển thị:** trang chi tiết `products/detail.html` của bài 16.
- **Khuôn bài:** giống bài 15/16: Tư vấn → Ý tưởng → Các bước → Chạy & kiểm tra (có `mongosh`) → Lỗi thường gặp → Bài tập. Chạy thử toàn bộ code trên một bản sao project với DB tạm riêng **trước khi** viết bài.

### 2. Viết bài 19 — Cache danh sách sản phẩm bằng Redis

- **Lên kế hoạch:** 2026-10-28. **Viết sau** bài 18. (Lúc lên kế hoạch đây là bài 18. Ngày 2026-11-04 dời thành 19.)
- **Phạm vi:** `@EnableCaching`, `@Cacheable` cho `findAll()` / `findById()`, `@CacheEvict` khi thêm/sửa/xoá. Dạy khái niệm cache và **khi nào phải xoá cache**.
- **Rủi ro cần xử lý trong bài:** serialize `Product` (có `Category` lazy, và `Category.products` có `@JsonIgnore`) sang Redis, cấu hình serializer JSON thay cho serializer mặc định của Java, đặt TTL. Bài 14 đã hứa "bài sau sẽ dùng `@Cacheable`".


### 3. Sửa các sai sót phát hiện trong bài cũ (chờ người học đồng ý)

- **Lên kế hoạch:** 2026-11-09. Phát hiện trong lúc bổ sung phần "📖 Tra cứu: các hàm có sẵn" cho bài 02 → 15 (việc bổ sung đó **đã xong**; quy ước cho bài mới nằm trong CLAUDE.md). Chưa sửa gì, cần hỏi người học có muốn sửa không.
- **Sai sót trong tài liệu:**
  1. Bài 02 khai báo `private Long id`, nhưng bài 05 dùng `product.getId() == 0` và `${product.id == 0}`. Nếu vẫn để `Long` thì sản phẩm mới bị NPE khi lưu, và form hiện "Sửa" thay vì "Thêm". Bài 06 Bước 2 tự đổi sang `long id` mà không giải thích. (Code thật: `Product.id` là `long`, `Category.id` và `User.id` là `Long`.)
  2. Bài 11, cuối Bước 2 và bảng Lỗi thường gặp: nói quên `addAttribute("categories", ...)` thì lỗi 500. Sai: Thymeleaf 3.1 coi `null` trong `th:each` như list rỗng, nên chỉ ra dropdown trống. Trong bài có một dòng khác nói đúng, nên hai chỗ đang mâu thuẫn.
  3. Bài 13, bảng Lỗi thường gặp, dòng "Sản phẩm mẫu có cột Danh mục trống": gán `Category` chưa `save` thì nhiều khả năng Hibernate ném `TransientPropertyValueException`, chứ không phải để cột trống. **Chưa chạy thử để xác nhận.**
  4. Bài 14, mục "MongoTemplate và StringRedisTemplate là gì?": câu "Bài sau sẽ dùng `MongoRepository` … và `@Cacheable`" đã cũ, vì giờ là bài 18 và 19.
  5. Bài 03 (cheatsheet) còn ghi cổng MySQL `3307` (dòng 37 và 70), thực tế là `3313`.
  6. Lỗi nhỏ: bài 10, message ví dụ không thống nhất giữa phần Ý tưởng và Bước 3. Bài 06 ghi `@Table(name = "Product")` viết hoa, còn bài 02 ghi `"product"`. Bài 12 Bước 3, comment `SELECT COUNT(*) > 0` là cách viết đơn giản hoá (Spring Data thực tế sinh `select ... limit 1`). Bài 12 Bước 4, `.logoutSuccessUrl("/login?logout")` thừa nhưng vô hại.
  7. *(Phát hiện thêm ngày 2026-11-10 khi viết doc module)* Bài 05 dùng URL `/products/edit/{id}`, `/products/delete/{id}`. Từ bài 07, template trong bài đã dùng `/products/{id}/edit`, `/{id}/delete`, nhưng không bài nào có bước sửa mapping trong controller (code thật dùng kiểu mới).
  8. Bài 15.5 và comment trong `script/reset-db.sh` ghi `scripts/`, trong khi thư mục thật là `script/`.
  9. Bài 14: database Mongo trong bài là `demo_mongo`, nhưng `docker-compose.dev.yml` mặc định `MONGO_DB=demo_db`. Vì vậy lệnh `mongosh ... demo_mongo` trong bài trỏ vào database trống.
  10. Bài 10 ghi message `"Không tìm thấy danh mục id=..."`, code ghi `"không tìm thấy category id ..."`. Bài 12 khai báo `User.role` là `nullable = false`, code để `nullable = true`.
  11. *(Phát hiện ngày 2026-11-10 khi viết `docs/cong-nghe/`)* Bài 09 mục 3 ghi `@RequestParam` "chưa dùng trong project", nhưng `ProductViewController.save()` đã dùng từ bài 11. Bài 15 (Bước 1 và bảng lỗi) còn ghi ảnh mặc định `.svg`, code dùng `.jpg`.
  12. Bài 05 và bài 07 (bảng lỗi) ghi "thiếu `xmlns:th` / `xmlns:layout` thì thuộc tính bị in nguyên văn". Theo tài liệu Thymeleaf, khai báo `xmlns` chỉ để IDE không báo lỗi, không ảnh hưởng xử lý. Bài 07 dùng `~{layout}`, code thật dùng `~{fragments/layout}`.
  13. Bài 12 Bước 2 ghi bảng tên `users` vì "`user` trùng từ khoá MySQL". Trong MySQL 8.4, `USER` là từ khoá nhưng **không** phải từ dành riêng (`CREATE TABLE user` vẫn chạy). Lý do đúng hơn: `user` là từ dành riêng ở PostgreSQL.
  14. Chưa bài nào nhắc: với Hibernate 6.6, `POST /api/products` gửi kèm một `"id"` không tồn tại sẽ ném `OptimisticLockException` (lỗi 500).
  15. Comment trong `Dockerfile` ghi "copy build.gradle trước để tận dụng cache", nhưng giữa 2 lệnh `COPY` không có bước `RUN` tải thư viện, nên cache không có tác dụng. Image cũng không copy `gradle.properties`.
  16. *(Đã đưa vào [bài 16.5](study/archived/16.5-nang-cap-spring-boot-4.md) Bước 3, không còn chờ.)* 3 template sản phẩm gọi bean trong `th:src`, bị Thymeleaf 3.1.4+ cấm.
- **Khác biệt trong code của người học (chỉ để biết, không phải lỗi của bài):** `nosql/NoSqlConnectionCheck` gọi `opsForValue().set(key, value)` không có `Duration`, nên key `demo:last-startup` không bao giờ hết hạn. `fragments/layout.html` khác bài 12 Bước 9: không có khối `!isAuthenticated()` chứa link Đăng nhập / Đăng ký, nên nav ở `/login`, `/register` trống. `app.css` thiếu CSS của bài 12 (`.nav-user`, `.alert`...). Xoá danh mục còn sản phẩm thì ra 500 (khoá ngoại). `SecurityConfig` chưa có luật `hasRole` nào.
- **Còn hở:** các hàm chỉ xuất hiện trong phần **Bài tập** (ví dụ `#numbers.formatDecimal` và `RedirectAttributes.addFlashAttribute` ở bài 05) chưa có bảng tra cứu. Hỏi người học có cần thêm không.

---

## Ghi chú nhỏ (không phải kế hoạch đã chốt, chỉ là đề xuất)

- `README.md` mục "Bắt đầu học" mới liệt kê tới bài 08. Có thể đề nghị cập nhật tới bài mới nhất, nhưng **chỉ làm khi người học đồng ý**.
