# 17 — Viết code gọn hơn bằng Lombok: `@Slf4j`, `@Getter`, `@Setter`

Đến bài 16, project đã có 2 kiểu code lặp đi lặp lại:

- **Dòng khai báo logger** ở đầu 5 class: `private static final Logger log = LoggerFactory.getLogger(ProductStatsService.class);`. Copy sang file khác mà quên sửa tên class thì log ghi sai tên.
- **Getter/setter viết tay** trong 3 entity `Product`, `Category`, `User`. `Product` có 6 trường, nên có 12 method, dài hơn 50 dòng, mà chỉ toàn `return name;` với `this.name = name;`.

Bài này dùng thư viện **Lombok** để bỏ 2 kiểu code đó. Bài cũng thêm một mục ngắn về cách **dùng log cho đúng**.

> **Làm sau [bài 16.5](16.5-nang-cap-spring-boot-4.md)** (nâng cấp Spring Boot 4.1.2). Bài này dùng được trên cả 2 nền, chỉ khác số phiên bản Lombok mà Spring Boot tự chọn.

Mục tiêu khi xong bài:

- 5 class có log chỉ còn một dòng `@Slf4j`, không còn dòng khai báo `Logger` nào. Log in ra **giống hệt trước**, vẫn đúng tên class (`c.e.demo.stats.ProductStatsService`).
- 3 entity chỉ còn các trường và constructor rỗng. Getter/setter do Lombok sinh lúc biên dịch.
- **Không có gì thay đổi về hành vi**: JSON của `/api/products` giữ nguyên, form thêm/sửa sản phẩm và đăng ký user vẫn chạy.
- Hiểu vì sao **không được** dùng `@Data` cho entity, và vì sao `ModuleConfigLoader` vẫn giữ cách khai báo log cũ.

> Kiến thức mới: annotation processor (code được sinh lúc biên dịch), `compileOnly` / `annotationProcessor` trong Gradle, Lombok `@Slf4j` / `@Getter` / `@Setter`, `javap` (xem bên trong file `.class`), vì sao `@Data` / `@ToString` / `@EqualsAndHashCode` nguy hiểm với entity JPA, các mức log `trace` / `debug` / `info` / `warn` / `error`.

---

## Tư vấn trước khi code

### Sao không tạo một logger chung trong `common/` rồi import vào?

Câu này đã được trả lời trong [sổ tay kiến thức chung](../../cong-nghe/logging.md#mỗi-class-đều-phải-tự-khai-báo-logger-có-tạo-một-logger-common-rồi-import-vào-được-không). Tóm tắt:

- Tham số `ProductStatsService.class` chính là **tên của logger**, được in ra trên từng dòng log. Dùng chung một logger thì dòng nào cũng mang cùng một tên, không còn biết dòng log đến từ class nào. Cấu hình `logging.level.com.example.demo: DEBUG` cũng không bật/tắt theo package được nữa.
- Java không có cách nào "import" một biến mà biến đó **tự biết** nó đang nằm trong class nào. Vì vậy mỗi class vẫn phải có một dòng khai báo, hoặc để công cụ **sinh hộ** dòng đó.

Có 5 cách làm gọn (bảng so sánh trong sổ tay). Bài này chọn **Lombok `@Slf4j`** vì đây là cách phổ biến nhất trong các project Spring.

### Lombok là gì? Có "phép màu" lúc chạy không?

**Không.** Lombok là một **annotation processor**: một chương trình nhỏ được `javac` (trình biên dịch Java) gọi **trong lúc biên dịch**. Nó đọc các annotation như `@Getter` rồi **chèn thêm code** vào class trước khi ra file `.class`:

```
Product.java (chỉ có trường + @Getter @Setter)
      │
      ▼  javac biên dịch; Lombok chen vào giữa, thêm getName(), setName(...)...
      │
Product.class (có ĐỦ getter/setter, y như bạn tự viết)
```

Hệ quả:

- File `.class` sinh ra **giống hệt** khi bạn viết tay. Spring, Hibernate, Jackson, Thymeleaf đọc `.class` nên không biết, và cũng không cần biết, là có Lombok.
- Lúc app **chạy**, Lombok không có mặt. Vì vậy Gradle khai báo nó là `compileOnly` (chỉ dùng khi biên dịch), không phải `implementation` (Bước 1).
- Bạn không nhìn thấy code được sinh ra trong file `.java`. Muốn xem thì dùng `javap` (Bước 6).

### Đánh đổi

| Được | Mất |
|---|---|
| Entity ngắn, chỉ còn trường: đọc là thấy ngay dữ liệu gồm những gì | Code getter/setter "vô hình", người mới đọc dễ bối rối |
| Thêm trường mới không phải viết thêm 2 method | IDE phải hỗ trợ Lombok, nếu không sẽ gạch đỏ (Bước 4) |
| Không còn lỗi copy-paste tên class trong logger | Một số annotation của Lombok **gây lỗi với entity JPA** nếu dùng bừa (Bước 3) |

### Quy tắc của bài này

- Chỉ dùng **3 annotation**: `@Slf4j` (cho class có log), `@Getter` và `@Setter` (cho entity).
- **Không** dùng `@Data`, `@ToString`, `@EqualsAndHashCode`, `@Builder`, `@AllArgsConstructor` cho entity. Lý do ở cuối Bước 3.
- **Không** dùng `@RequiredArgsConstructor` để thay constructor của Service: constructor injection vẫn viết tay như cũ, cho dễ thấy class cần những gì.
- `ModuleConfigLoader` **giữ nguyên** cách khai báo log hiện tại (Bước 2 giải thích).

---

## Ý tưởng

### Các file sẽ đụng tới

| File | Thay đổi |
|---|---|
| `build.gradle` | Thêm 2 dòng Lombok |
| `nosql/NoSqlConnectionCheck.java` | `@Slf4j`, bỏ dòng khai báo `Logger` và 2 dòng `import` |
| `seed/DataSeeder.java` | Như trên |
| `product/ProductService.java` | Như trên |
| `storage/FileStorageService.java` | Như trên |
| `stats/ProductStatsService.java` | Như trên |
| `product/Product.java` | `@Getter @Setter`, bỏ 12 method getter/setter |
| `category/Category.java` | `@Getter @Setter`, bỏ 6 method |
| `user/User.java` | `@Getter @Setter`, bỏ 8 method |
| `common/ModuleConfigLoader.java` | **Không đổi** |

Không có file nào khác phải sửa: những chỗ đang gọi `product.getName()`, `user.setPassword(...)`, `log.info(...)` vẫn gọi y như cũ, vì tên method và tên biến `log` do Lombok sinh ra trùng đúng với tên đang dùng.

---

## Bước 1 — `build.gradle`: thêm Lombok

Thêm 2 dòng vào khối `dependencies`, ví dụ ngay dưới dòng `spring-boot-starter-data-redis`:

```groovy
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'

    // Lombok (bài 17): sinh code lúc biên dịch (@Slf4j, @Getter, @Setter)
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
```

Hai dòng làm 2 việc khác nhau, **thiếu dòng nào cũng lỗi**:

- `compileOnly`: cho `javac` thấy các annotation `@Getter`, `@Slf4j`... để code `import lombok.Getter;` biên dịch được. Thư viện **không** được đóng gói vào app khi chạy.
- `annotationProcessor`: bảo `javac` **chạy** Lombok trong lúc biên dịch. Thiếu dòng này thì `javac` vẫn hiểu chữ `@Getter`, nhưng không ai sinh getter cả.

Không ghi số phiên bản: plugin `io.spring.dependency-management` lấy phiên bản Lombok mà Spring Boot đã chọn sẵn (Spring Boot 4.1.2 sau [bài 16.5](16.5-nang-cap-spring-boot-4.md) chọn `1.18.48`; nếu bạn chưa làm bài 16.5 thì Spring Boot 3.4.1 chọn `1.18.36`), giống như các `spring-boot-starter-*` khác.

> Chỉ khi viết test trong `src/test/` có dùng Lombok mới cần thêm `testCompileOnly` và `testAnnotationProcessor` (cùng tên thư viện). Project hiện chưa có test nên chưa cần.

**Sửa `build.gradle` xong thì phải khởi động lại container dev.** Chế độ hot reload (bài 04) chỉ biên dịch lại file `.java`. Nó **không đọc lại** `build.gradle`, nên không biết có thư viện mới:

```bash
docker compose -f docker-compose.dev.yml restart app-dev
docker compose -f docker-compose.dev.yml logs -f app-dev    # chờ dòng "Started DemoApplication"
```

Lần đầu Gradle tải Lombok về nên khởi động lâu hơn một chút. Đến đây chưa sửa file `.java` nào, app phải chạy y như cũ.

### 📖 Tra cứu: các hàm có sẵn dùng trong bước này

| Khai báo | Của ai | Làm gì | Ghi chú |
|---|---|---|---|
| `compileOnly '...'` | Gradle (plugin `java`) | Thư viện chỉ có mặt lúc **biên dịch**, không có trong app khi chạy | Khác `implementation` (có cả lúc biên dịch lẫn lúc chạy) và `runtimeOnly` (chỉ lúc chạy, ví dụ driver MySQL) |
| `annotationProcessor '...'` | Gradle (plugin `java`) | Danh sách chương trình mà `javac` gọi để **sinh thêm code** trong lúc biên dịch | Lombok là annotation processor phổ biến nhất |

---

## Bước 2 — `@Slf4j`: bỏ dòng khai báo logger

Làm giống nhau cho cả 5 file: `NoSqlConnectionCheck`, `DataSeeder`, `ProductService`, `FileStorageService`, `ProductStatsService`. Ví dụ với `stats/ProductStatsService.java`:

**Trước:**

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
...

@Service
public class ProductStatsService {
    private static final Logger log = LoggerFactory.getLogger(ProductStatsService.class);
    private static final String VIEWS_KEY = "demo:product:views";
    ...
```

**Sau:**

```java
import org.springframework.dao.DataAccessException;
...

import lombok.extern.slf4j.Slf4j;

@Slf4j      // Lombok sinh: private static final org.slf4j.Logger log = LoggerFactory.getLogger(ProductStatsService.class);
@Service
public class ProductStatsService {
    private static final String VIEWS_KEY = "demo:product:views";
    ...
```

Ba việc trong mỗi file:

1. Thêm `@Slf4j` trên class (đứng trước hay sau `@Service` đều được) và `import lombok.extern.slf4j.Slf4j;`.
2. **Xoá** dòng `private static final Logger log = ...`.
3. Xoá 2 dòng `import org.slf4j.Logger;` và `import org.slf4j.LoggerFactory;`, vì không còn dùng. Trong VSCode có thể bấm chuột phải, chọn **Source Action → Organize Imports**.

Các dòng `log.info(...)`, `log.warn(...)` **không phải sửa gì**: Lombok đặt tên biến đúng là `log`, kiểu `org.slf4j.Logger`, và tên logger đúng là class đang chứa nó.

> `ProductService` của bạn còn một dòng thừa từ bài 15: `import org.springframework.beans.factory.annotation.Value;`. Nhân tiện xoá luôn, vì bài 16 Bước 4 đã bỏ `@Value`.

### Vì sao `ModuleConfigLoader` không dùng `@Slf4j`?

`ModuleConfigLoader` (bài 16 Bước 2 ③) là một `EnvironmentPostProcessor`. Nó chạy **rất sớm**, trước cả khi Spring Boot đọc xong cấu hình `logging.*` và bật hệ thống log. Ở thời điểm đó, một logger SLF4J bình thường (thứ mà `@Slf4j` sinh ra) chưa được cấu hình. Dòng log có thể bị mất, hoặc in ra sai định dạng, và không được ghi vào file `logs/app.log`.

Vì vậy Spring Boot đưa vào constructor một `DeferredLogFactory`: logger "hoãn", **giữ lại** các dòng log rồi in ra khi hệ thống log đã sẵn sàng. Lombok không có annotation nào sinh ra loại logger này, nên class này giữ nguyên.

Đây cũng là lý do `ModuleConfigLoader` nối chuỗi bằng `+` thay vì dùng `{}`: `Log` của `DeferredLogFactory` là logger kiểu Commons Logging, không hiểu dấu `{}` như SLF4J.

### 📖 Tra cứu: các hàm có sẵn dùng trong bước này

| Annotation / hàm | Của ai | Làm gì | Sinh ra / trả về |
|---|---|---|---|
| `@Slf4j` | Lombok (`lombok.extern.slf4j.Slf4j`) | Sinh trường logger cho class lúc biên dịch | `private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(<Class>.class);` |
| `log.info(...)`, `log.warn(...)` | SLF4J (`org.slf4j.Logger`) | Ghi log, dấu `{}` là chỗ trống ([sổ tay](../../cong-nghe/logging.md#dấu--trong-loginfo--logwarn-là-gì)) | `void` |

---

## Bước 3 — `@Getter` và `@Setter` cho entity

### `product/Product.java`

**Sau** (toàn bộ file):

```java
package com.example.demo.product;

import com.example.demo.category.Category;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter     // sinh getter cho MỌI trường: getId(), getName(), getPrice(), getDescription(), getImagePath(), getCategory()
@Setter     // sinh setter cho MỌI trường: setId(long), setName(String), ...
@Entity
@Table(name="Product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String name;

    private Double price;

    @Column(length = 2000)
    private String description;

    private String imagePath;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    public Product() {}
}
```

Xoá hết 12 method `getXxx()` / `setXxx(...)`, giữ lại các trường và constructor rỗng.

- **`id` vẫn là `long` nguyên thuỷ**, nên Lombok sinh `public long getId()`, đúng như bản viết tay. `ProductService.save()` vẫn dùng được `data.getId() == 0` (xem bài 06 và CLAUDE.md).
- **Giữ constructor rỗng `public Product() {}`.** JPA bắt buộc entity có constructor không tham số. Thật ra không viết thì Java cũng tự tạo, nhưng giữ lại cho rõ ý, và để không lỡ mất nó khi sau này có ai thêm constructor có tham số.

### `category/Category.java`

```java
@Getter
@Setter
@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "category")
    @JsonIgnore
    private List<Product> products = new ArrayList<>();

    public Category() {}
}
```

`@JsonIgnore` **vẫn đặt trên trường** như cũ và vẫn có tác dụng: Jackson đọc annotation trên trường và áp dụng cho getter tương ứng, nên `GET /api/categories` không bị vòng lặp JSON vô tận (bài 06 Bước 3). Giá trị khởi tạo `= new ArrayList<>()` cũng giữ nguyên.

### `user/User.java`

```java
@Getter
@Setter
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = true)
    private String role = "USER";

    public User() {}
}
```

`UserService` gọi `user.getUsername()`, `user.getPassword()`, `user.setPassword(...)`, `user.getRole()`. Form đăng ký `@ModelAttribute User user` dùng setter để điền dữ liệu. Cả hai đều chạy như cũ.

### Vài quy tắc đặt tên Lombok dùng

| Trường | Getter Lombok sinh | Setter |
|---|---|---|
| `String name` | `getName()` | `setName(String)` |
| `long id` | `getId()` trả `long` | `setId(long)` |
| `boolean active` (kiểu nguyên thuỷ) | `isActive()` (chữ `is`, không phải `get`) | `setActive(boolean)` |
| `Boolean active` (kiểu bọc) | `getActive()` | `setActive(Boolean)` |
| `static` (ví dụ `VIEWS_KEY`) | Không sinh | Không sinh |

- Đặt `@Getter` **trên class** thì áp dụng cho mọi trường. Đặt **trên một trường** thì chỉ sinh cho trường đó (Bài tập 1).
- Nếu bạn **vẫn viết tay** một method trùng tên, ví dụ `getName()`, thì Lombok **bỏ qua**, không sinh method đó và dùng bản của bạn. Không có lỗi hay cảnh báo nào. Quên xoá một getter cũ thì không sao, nhưng nếu getter đó có logic khác (ví dụ viết hoa tên) thì sẽ khó hiểu vì sao kết quả "lạ".

### ⚠️ Vì sao KHÔNG dùng `@Data` cho entity?

Trên mạng, bạn sẽ gặp rất nhiều ví dụ đặt một chữ `@Data` lên entity cho nhanh. `@Data` = `@Getter` + `@Setter` + **`@ToString`** + **`@EqualsAndHashCode`** + `@RequiredArgsConstructor`. Hai annotation tô đậm là thủ phạm:

- `@ToString` sinh `toString()` in ra **mọi trường**, kể cả trường quan hệ.
- `@EqualsAndHashCode` sinh `equals()` / `hashCode()` dựa trên **mọi trường**, kể cả trường quan hệ.

Với quan hệ 2 chiều `Category ↔ Product`:

```
product.toString()
  → in category → category.toString()
      → in products → products.toString() → product.toString()
          → in category → ...   (không bao giờ dừng)
```

Kết quả là `java.lang.StackOverflowError`. Lỗi này đã được **chạy thử thật** khi chuẩn bị bài: hai class có quan hệ 2 chiều, gắn `@Data`, gọi `toString()` và `hashCode()`, cả hai đều ném `StackOverflowError`. Lỗi nổ ra ở những chỗ rất khó đoán:

- Một dòng `log.debug("{}", product)` vô tình.
- Bỏ entity vào `HashSet` hoặc làm key của `HashMap` (gọi `hashCode()`).
- Debugger của IDE tự gọi `toString()` để hiển thị biến.

Ngoài ra còn 2 vấn đề khác:

- `toString()` đụng vào `category.products` là một danh sách **lazy** (Hibernate chỉ tải khi có người đọc). Ngoài transaction thì ném `LazyInitializationException`, còn trong transaction thì tự bắn thêm câu SQL mà bạn không ngờ tới.
- `@ToString` trên `User` sẽ in cả **`password`** (dù đã mã hoá) ra log mỗi khi ai đó log object `user`.

`@Getter` + `@Setter` thì không có các vấn đề này. `toString()` của entity vẫn là bản mặc định của Java, in ra dạng `com.example.demo.product.Product@56a4479a`: không đẹp, nhưng an toàn.

### 📖 Tra cứu: các hàm có sẵn dùng trong bước này

| Annotation | Của ai | Làm gì | Sinh ra |
|---|---|---|---|
| `@Getter` | Lombok (`lombok.Getter`) | Đặt trên class: sinh getter cho mọi trường không `static`. Đặt trên trường: chỉ trường đó | `public <Kiểu> getXxx()` (hoặc `isXxx()` với `boolean`) |
| `@Setter` | Lombok (`lombok.Setter`) | Như trên, cho setter. Không sinh cho trường `final` | `public void setXxx(<Kiểu> value)` |
| `@Data` | Lombok | Gộp `@Getter @Setter @ToString @EqualsAndHashCode @RequiredArgsConstructor` | **Không dùng cho entity** (xem trên) |

---

## Bước 4 — VSCode không gạch đỏ

Extension **Language Support for Java by Red Hat** (VSCode đang dùng) **đã có sẵn** hỗ trợ Lombok, không phải cài thêm gì. Nhưng VSCode chỉ biết có Lombok sau khi **đọc lại `build.gradle`**. Project đặt `"java.configuration.updateBuildConfiguration": "interactive"` trong `.vscode/settings.json`, nên sau Bước 1 VSCode chỉ **hiện thông báo hỏi** có đồng bộ không (chọn **Yes** / **Always**). Lỡ bỏ qua thông báo đó thì VSCode vẫn dùng danh sách thư viện cũ, không có Lombok.

Nếu build trong Docker chạy được (log có `Started DemoApplication`) mà VSCode **vẫn gạch đỏ** `log` hoặc `getName()`, hay báo `lombok cannot be resolved to a type` / `Slf4j cannot be resolved to a type`:

1. Mở `build.gradle`, `Ctrl+Shift+P` → **Java: Reload Projects** (hoặc chuột phải vào `build.gradle` → **Reload Projects**). Đợi thanh trạng thái phía dưới chạy xong (chữ "Java: Ready"). Thường đến đây là hết lỗi.
2. Vẫn còn lỗi thì làm mạnh tay hơn: `Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → **Reload and delete**, rồi đợi "Java: Ready".

Gạch đỏ trong VSCode và lỗi biên dịch thật là **hai chuyện khác nhau**: thứ quyết định là log của container `demo-app-dev`.

---

## Bước 5 — Dùng log cho đúng

Đã bỏ được dòng khai báo, giờ là lúc xem lại các dòng log trong project đang dùng có hợp lý không.

### 5 mức log

| Mức | Dùng khi | Ví dụ trong project |
|---|---|---|
| `error` | Có lỗi thật, một chức năng **không chạy được**, cần người vào xem | `NoSqlConnectionCheck`: `[NoSQL] không kết nối được Redis` |
| `warn` | Có chuyện bất thường nhưng app **vẫn chạy tiếp được** (có đường lui) | `ProductStatsService`: `[Stats] Redis lỗi, ...` (lượt xem hiện 0). `FileStorageService`: không xoá được file. `ProductService`: ảnh mặc định không tồn tại |
| `info` | Sự kiện bình thường, đáng biết, **ít khi** xảy ra (khởi động, cấu hình đã nạp) | `[Seed] đã tạo admin`, `[Config] đã nạp ...`, `[Upload] thư mục lưu file`, `[Stats] recent-ttl=...` |
| `debug` | Chi tiết để **gỡ lỗi**, xảy ra **thường xuyên** (mỗi request, mỗi vòng lặp) | Chưa có. Ví dụ: `log.debug("[Stats] +1 lượt xem sản phẩm {}", productId);` |
| `trace` | Còn chi tiết hơn `debug` (từng bước nhỏ) | Hầu như không cần trong project này |

Mức nào được in ra là do `application.yml` quyết định (khối `logging:` có sẵn trong file từ khi tạo project, chưa bài nào dạy riêng; chi tiết ở [tài liệu Logging](../../cong-nghe/logging.md)):

```yaml
logging:
  level:
    root: INFO               # thư viện (Spring, Hibernate...): chỉ in từ INFO trở lên
    com.example.demo: DEBUG  # code của mình: in cả DEBUG
```

Vì vậy `log.debug(...)` trong code của mình **có hiện** khi chạy dev. Đổi `com.example.demo: INFO` thì mọi dòng `debug` biến mất mà không phải sửa code (Bài tập 2). Đây là lý do nên dùng đúng mức: đừng ghi mọi thứ bằng `info` rồi sau này không tắt bớt được.

### `e.getMessage()` hay `e`?

Cách viết và sự khác nhau đã có trong [sổ tay](../../cong-nghe/logging.md#egetmessage-và-e-khác-nhau-thế-nào). Áp vào project:

- `ProductStatsService` ghi `e.getMessage()` là **đúng**: khi Redis chết thì **mỗi lần mở trang** lại có một dòng `warn`. In cả stack trace (vài chục dòng) cho mỗi request thì log ngập rất nhanh, mà nguyên nhân đã rõ ("Unable to connect to Redis").
- Lỗi **không lường trước**, cần biết xảy ra ở dòng code nào, thì truyền `e` vào **cuối** (không có `{}` cho nó) để SLF4J in cả stack trace:

```java
} catch (IOException e) {
    log.warn("[Upload] không xoá được file {}", filename, e);   // câu báo lỗi + stack trace
}
```

### 3 điều không nên

- **Không log mật khẩu và dữ liệu nhạy cảm**, kể cả mật khẩu đã mã hoá. Đừng `log.info("{}", user)` (thêm một lý do không dùng `@ToString`, xem Bước 3).
- **Không nối chuỗi bằng `+`**: dùng `{}`. Lý do trong [sổ tay](../../cong-nghe/logging.md#vì-sao-không-nối-chuỗi-bằng--cho-nhanh). Ngoại lệ duy nhất trong project là `ModuleConfigLoader` (Bước 2).
- **Không `log.error` rồi `throw` lại cùng một lỗi**: lỗi sẽ bị in 2 lần ở 2 nơi. Hoặc xử lý và ghi log, hoặc ném lên cho nơi khác xử lý.

### Gắn nhãn `[Module]` ở đầu câu log

Project đang theo một quy ước tốt: mọi câu log bắt đầu bằng nhãn module (`[Seed]`, `[Stats]`, `[Upload]`, `[NoSQL]`, `[Config]`, `[Product]`). Nhờ vậy lọc log rất nhanh:

```bash
docker compose -f docker-compose.dev.yml logs app-dev | grep "\[Stats\]"
```

Khi thêm module mới, giữ quy ước này.

---

## Bước 6 — Chạy & kiểm tra

Đảm bảo đã `restart app-dev` sau Bước 1 (lưu file `.java` thì hot reload tự lo).

**1. Log khởi động vẫn đúng tên class**

```bash
docker compose -f docker-compose.dev.yml logs --tail=100 app-dev | grep -E "\[(Config|Upload|Stats|Seed|NoSQL)\]"
```

Phải thấy các dòng như trước, với **cột tên logger** ở giữa giống hệt:

```
INFO ... c.e.demo.common.ModuleConfigLoader       : [Config] đã nạp config/stats.properties (3 key)
INFO ... c.e.demo.storage.FileStorageService      : [Upload] thư mục lưu file: /app/uploads
INFO ... c.e.demo.stats.ProductStatsService       : [Stats] recent-ttl=PT720H, recent-limit=5, top-limit=5
INFO ... com.example.demo.seed.DataSeeder         : [Seed] đã có admin
```

**2. Không còn dòng khai báo logger tay nào**

```bash
grep -rn "LoggerFactory" src/main/java
```

Không ra dòng nào. `ModuleConfigLoader` dùng `DeferredLogFactory` nên không khớp chữ `LoggerFactory`.

**3. Xem getter/setter mà Lombok đã sinh**, bằng `javap` (công cụ có sẵn trong JDK, in ra danh sách trường và method trong một file `.class`):

```bash
docker exec demo-app-dev javap -p build/classes/java/main/com/example/demo/product/Product.class
```

```
public class com.example.demo.product.Product {
  private long id;
  private java.lang.String name;
  ...
  public com.example.demo.product.Product();
  public long getId();
  public java.lang.String getName();
  ...
  public void setId(long);
  public void setName(java.lang.String);
  ...
}
```

File `.java` không có method nào, nhưng file `.class` có đủ. Thử thêm với `ProductStatsService.class`: sẽ thấy dòng `private static final org.slf4j.Logger log;`.

**4. JSON không đổi**

```bash
curl -s -u admin:admin123 http://localhost:8093/api/products
curl -s -u admin:admin123 http://localhost:8093/api/categories
```

Sản phẩm vẫn có đủ `id`, `name`, `price`, `description`, `imagePath`, `category`. Danh mục vẫn **không** có `products` (nhờ `@JsonIgnore`).

**5. Setter vẫn chạy** (form dùng setter để điền dữ liệu):

- Sửa một sản phẩm: đổi tên, mô tả, danh mục rồi Lưu. Danh sách hiện đúng giá trị mới.
- Đăng xuất, vào `/register` tạo user mới (ví dụ `user1` / `user123`), rồi đăng nhập bằng user đó.
- Mở chi tiết vài sản phẩm: lượt xem và "Bạn vừa xem" vẫn chạy (bài 16).

Toàn bộ các bước trên đã được chạy thử trên một bản sao của project trước khi viết bài (nền Spring Boot 3.4.1). Sau khi có bài 16.5, phần biên dịch, JSON và bẫy `@Data` được chạy lại trên Spring Boot 4.1.2 + Lombok 1.18.48: kết quả giống hệt, chỉ khác JSON xếp trường theo chữ cái (Jackson 3, xem bài 16.5 Bước 8).

---

## Lỗi thường gặp

| Triệu chứng | Nguyên nhân | Cách sửa |
|-------------|-------------|----------|
| Hàng chục lỗi `cannot find symbol`, kèm `symbol: variable log` và `symbol: method getId()` / `getName()` | Thiếu dòng `annotationProcessor`: `javac` hiểu chữ `@Getter` nhưng không ai sinh code. Hoặc có đủ 2 dòng nhưng **chưa restart** `app-dev` | Xem Bước 1, nhớ `restart app-dev` |
| `error: package lombok does not exist`, `cannot find symbol: class Slf4j` (hoặc `Getter`, `Setter`) | Thiếu dòng `compileOnly` | Xem Bước 1 |
| `warning: Field 'log' already exists.` (build vẫn chạy) | Có `@Slf4j` nhưng **chưa xoá** dòng `private static final Logger log = ...` cũ. Lombok thấy đã có biến `log` nên bỏ qua | Xoá dòng cũ và 2 dòng `import org.slf4j...` |
| Build chạy được, nhưng VSCode gạch đỏ `log` hoặc `getXxx()`, hoặc báo `lombok cannot be resolved to a type`, `Slf4j cannot be resolved to a type` | VSCode chưa đọc lại `build.gradle` (lỡ bỏ qua thông báo hỏi đồng bộ) | Bước 4: **Java: Reload Projects**, vẫn lỗi thì **Java: Clean Java Language Server Workspace** |
| Một getter trả kết quả "lạ", khác giá trị của trường | Còn sót một getter **viết tay** có logic riêng. Lombok thấy đã có method trùng tên nên dùng bản viết tay, không báo gì | Tìm và xoá method viết tay còn sót trong entity |
| `java.lang.StackOverflowError` khi log một entity, bỏ entity vào `HashSet`, hoặc lúc debug | Dùng `@Data`, `@ToString` hoặc `@EqualsAndHashCode` trên entity có quan hệ 2 chiều | Chỉ dùng `@Getter @Setter`. Xem cuối Bước 3 |
| `LazyInitializationException` khi log một `Category` | `@ToString` (hoặc `@Data`) đụng vào danh sách lazy `products` | Như trên |
| Form lưu sản phẩm mới mà lại thành **sửa**, hoặc NPE ở `save()` | Lỡ đổi `long id` sang `Long id` trong lúc sửa `Product` | Giữ `long` nguyên thuỷ (xem bài 06, CLAUDE.md) |
| Dùng Lombok trong `src/test/` bị lỗi `package lombok does not exist` | Test có cấu hình riêng, không dùng chung `compileOnly` / `annotationProcessor` | Thêm `testCompileOnly 'org.projectlombok:lombok'` và `testAnnotationProcessor 'org.projectlombok:lombok'` |

---

## Bài tập

1. **`@Getter` trên một trường**: `FileStorageService` có method `getRoot()` viết tay. Thay bằng `@Getter` đặt **trên trường** `root` (không đặt trên class). Chạy lại, kiểm tra `WebConfig` vẫn map được `/uploads/**`. Câu hỏi: vì sao không nên đặt `@Getter` (hay `@Setter`) **trên cả class** của một Service?
2. **Thử mức log**: thêm `log.debug("[Stats] +1 lượt xem sản phẩm {}", productId);` vào `recordView()` của `ProductStatsService`. Mở chi tiết một sản phẩm, thấy dòng `DEBUG` trong log. Đổi `com.example.demo: DEBUG` thành `INFO` trong `application.yml`, restart, mở lại: dòng đó biến mất. Trả lại `DEBUG`. Câu hỏi: dòng này có nên là `info` không? Vì sao?
3. **Thấy tận mắt bẫy `@ToString`**: tạm thêm `@ToString` vào `User`, rồi thêm `log.debug("{}", user);` vào cuối `UserService.register(...)`. Đăng ký một user mới và xem log: mật khẩu (đã mã hoá) bị in ra. Tìm hiểu `@ToString.Exclude` dùng để làm gì. Xong thì **xoá cả hai** thay đổi.
4. **Thấy tận mắt bẫy `@Data`**: tạm đổi `@Getter @Setter` thành `@Data` ở cả `Category` và `Product`, rồi thêm `log.debug("{}", product);` vào `ProductService.findById(...)`. Mở trang sửa một sản phẩm **có danh mục**. Đọc log tìm `StackOverflowError` (hoặc `LazyInitializationException`) và giải thích vì sao. Xong thì **trả lại** `@Getter @Setter` và xoá dòng log.
5. **Stack trace hay không?**: trong `FileStorageService.delete(...)`, đổi `e.getMessage()` thành truyền `e` vào cuối (xem Bước 5). Làm sao để thử được nhánh `catch` này? (Gợi ý: `Files.deleteIfExists` không xoá được một **thư mục còn chứa file**. Tạo trong `uploads/` một thư mục trùng tên với `imagePath` của một sản phẩm, bỏ vào đó một file bất kỳ, rồi xoá sản phẩm.) So sánh 2 kiểu log rồi chọn kiểu bạn thấy hợp lý, giải thích lý do.
6. **Tìm hiểu**: Lombok còn `@RequiredArgsConstructor`, sinh constructor cho mọi trường `final`, rất hay gặp trong các project Spring để bỏ constructor của Service. Bài này cố ý **không** dùng. Thử nghĩ: với người mới học, viết tay constructor có lợi gì? Bất lợi gì khi Service có 5–6 dependency?

➡️ Bài sau: **18 — Đánh giá sản phẩm bằng MongoDB** (`MongoRepository`, document lồng nhau, tính điểm trung bình).

➡️ Quay lại tổng quan: [../README.md](../../../README.md)
