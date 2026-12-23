# Java: annotation (`@...`)

Annotation là gì, ai đọc nó, gắn vào đâu.

Mỗi mục là một câu hỏi phát sinh trong lúc học, ghi rõ hỏi ở bài nào. Mục lục chung: [common_knowledge.md](../common_knowledge.md).

## Những thứ bắt đầu bằng dấu `@` (như `@Service`, `@Getter`) gọi là gì?

> Hỏi ở: [Bài 17 — Bước 2: `@Slf4j`](../study/archived/17-lombok-slf4j-getter-setter.md#bước-2--slf4j-bỏ-dòng-khai-báo-logger), khi xem `ProductStatsService` (annotation đã xuất hiện từ bài 01 với `@SpringBootApplication`)

### Tên gọi: **annotation**

`@` + một cái tên, ví dụ `@Service`, `@Entity`, `@Getter`, `@Override`, gọi là **annotation**. Tiếng Việt đôi khi dịch là "chú thích" hay "chú giải", nhưng dễ nhầm với comment (`//`), nên tài liệu và người làm Java thường giữ nguyên chữ *annotation*.

Annotation là **nhãn dán** (metadata, tức "dữ liệu mô tả code") gắn lên một phần của code. **Tự nó không chạy gì cả.** Nó chỉ có tác dụng khi có một công cụ khác đọc nhãn đó rồi làm việc.

```java
@Slf4j          // nhãn cho Lombok: "sinh biến log cho class này"
@Service        // nhãn cho Spring: "tạo một bean từ class này"
public class ProductStatsService { ... }
```

### Ai đọc annotation, và đọc lúc nào

| Lúc | Ai đọc | Ví dụ trong project | Kết quả |
|---|---|---|---|
| **Biên dịch** | Trình biên dịch `javac` | `@Override` | Báo lỗi nếu method không thật sự ghi đè method nào ([giải thích](java-ham-method.md#override-là-gì-bỏ-đi-có-sao-không-khác-gì-nạp-chồng-overloading)) |
| **Biên dịch** | Annotation processor (Lombok) | `@Getter`, `@Setter`, `@Slf4j` | Sinh thêm code vào file `.class` ([lombok.md](../cong-nghe/lombok.md)) |
| **Chạy** | Spring | `@Service`, `@Controller`, `@GetMapping`, `@Configuration` | Tạo bean, nối URL tới method |
| **Chạy** | Hibernate (JPA) | `@Entity`, `@Table`, `@Column`, `@ManyToOne` | Ánh xạ class thành bảng, trường thành cột |
| **Chạy** | Jackson | `@JsonIgnore` | Bỏ trường đó khi chuyển object sang JSON |

Các thư viện đọc annotation lúc chạy bằng **reflection**: cơ chế của Java cho phép chương trình tự "soi" class của chính nó (có những method nào, gắn annotation gì).

### Gắn được vào đâu

Không chỉ đặt trước class và method, annotation còn gắn được vào **trường**, **tham số**, constructor...:

```java
@Entity                                   // trên class
public class Product {
    @Column(nullable = false)             // trên trường
    private String name;
}

@GetMapping("/products/{id}")             // trên method
public String detail(@PathVariable long id) { ... }   // trên tham số
```

Mỗi annotation tự quy định nó được gắn vào đâu. Ví dụ `@Entity` chỉ gắn được trên class; gắn lên method thì báo lỗi biên dịch.

### Annotation có thể nhận tham số

```java
@Table(name = "Product")                  // tham số có tên
@Column(nullable = false, length = 2000)  // nhiều tham số
@GetMapping("/products")                  // viết tắt khi chỉ có tham số tên "value"
@Getter                                   // không tham số
```

### Vài điều cần biết thêm

- Annotation cũng phải **`import`** như class: `import lombok.Getter;`, `import jakarta.persistence.Entity;`. Trong VSCode, `Ctrl` + click vào tên annotation để xem nó thuộc thư viện nào.
- Nhiều annotation trên cùng một chỗ: **thứ tự không quan trọng**, có thể viết mỗi cái một dòng hoặc cùng một dòng (`@Getter @Setter`).
- Annotation được định nghĩa bằng từ khoá `@interface` (ví dụ `public @interface Getter { ... }`). Người học thường chỉ **dùng**, hiếm khi phải tự định nghĩa.

### So với ngôn ngữ khác

| Ngôn ngữ | Cú pháp | Giống Java annotation? |
|---|---|---|
| PHP 8+ | **Attribute** `#[Route('/products')]` | Giống: cũng là nhãn, được framework (Symfony, Laravel) đọc qua reflection |
| PHP cũ (Doctrine, Symfony) | `@Route("/products")` nằm **trong comment** `/** ... */` | Cùng ý tưởng, nhưng chỉ là chữ trong comment, thư viện phải tự đọc và phân tích |
| Python, TypeScript | **Decorator** `@something` | **Khác**: decorator là một hàm thật, chạy và bọc lấy hàm/class. Java annotation chỉ là nhãn, không tự chạy |

## Có tài liệu nào quy định mỗi annotation làm gì, của thư viện nào không?

> Hỏi ở: [Bài 17 — Bước 2: `@Slf4j`](../study/archived/17-lombok-slf4j-getter-setter.md#bước-2--slf4j-bỏ-dòng-khai-báo-logger), tiếp câu hỏi trên: "`@Slf4j` là nhãn cho Lombok sinh biến `log`, vậy bộ quy định đó nằm ở đâu?"

### Không có một danh sách chung: thư viện nào viết thì thư viện đó quy định

Annotation do thư viện nào định nghĩa thì **chính thư viện đó** viết tài liệu, giống như hàm có sẵn ([cách tra hàm có sẵn](doc-bai-hoc-va-tra-cuu.md#hàm-có-sẵn-của-thư-viện-ví-dụ-opsforzset-ở-đâu-ra-làm-sao-biết-nó-làm-gì)). Quy định thường nằm ở 2 chỗ:

| Chỗ | Là gì | Trả lời được |
|---|---|---|
| **Javadoc** | Đoạn mô tả viết ngay trên khai báo annotation, có trang web riêng | Annotation làm gì, gắn được vào đâu, có những tham số nào, mặc định ra sao |
| **Reference guide** (hướng dẫn) | Tài liệu dài, có ví dụ | Dùng khi nào, kết hợp với thứ khác ra sao |

### Bước 1: nhìn dòng `import` để biết annotation của thư viện nào

```java
import lombok.extern.slf4j.Slf4j;               // → Lombok
import org.springframework.stereotype.Service;  // → Spring Framework
import jakarta.persistence.Column;              // → Jakarta Persistence (JPA)
```

### Bước 2: mở tài liệu của thư viện đó

| Package trong `import` | Thư viện | Ví dụ trong project | Tài liệu |
|---|---|---|---|
| `java.lang` (không cần import) | Java | `@Override` | [Javadoc `@Override` (JDK 25)](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Override.html), [Java Tutorial: Annotations](https://docs.oracle.com/javase/tutorial/java/annotations/) (giải thích annotation nói chung) |
| `lombok...` | Lombok | `@Getter`, `@Setter`, `@Slf4j` | [Danh sách mọi annotation](https://projectlombok.org/features/), [`@Slf4j` và các anh em](https://projectlombok.org/features/log), [`@Getter` / `@Setter`](https://projectlombok.org/features/GetterSetter) |
| `org.springframework.stereotype`, `...context.annotation`, `...web.bind.annotation` | Spring Framework | `@Service`, `@Controller`, `@Configuration`, `@GetMapping`, `@PathVariable` | [Hướng dẫn: `@Component`, `@Service`... và quét class](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html), [Hướng dẫn: `@GetMapping`, `@RequestMapping`](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html), [Javadoc `@Service`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/stereotype/Service.html) |
| `org.springframework.boot...` | Spring Boot | `@SpringBootApplication` | [Javadoc Spring Boot](https://docs.spring.io/spring-boot/api/java/) |
| `jakarta.persistence` | Jakarta Persistence (JPA) | `@Entity`, `@Table`, `@Column`, `@ManyToOne` | [Javadoc Jakarta Persistence 3.2](https://jakarta.ee/specifications/persistence/3.2/apidocs/), ví dụ [`@Column`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/Column.html); [tài liệu Hibernate](https://hibernate.org/orm/documentation/) |
| `com.fasterxml.jackson.annotation` | Jackson | `@JsonIgnore` | [Javadoc jackson-annotations](https://javadoc.io/doc/com.fasterxml.jackson.core/jackson-annotations/latest/index.html) |

Riêng **JPA** có hai lớp: `jakarta.persistence` là **bản đặc tả** (specification, bộ quy định chung), còn **Hibernate** là thư viện **thực hiện** bản đặc tả đó. Vì vậy `@Entity`, `@Column` được quy định ở Javadoc của Jakarta Persistence, còn chi tiết Hibernate xử lý thế nào thì nằm ở tài liệu Hibernate.

### Ví dụ đọc tài liệu

- **`@Slf4j`**: trang [projectlombok.org/features/log](https://projectlombok.org/features/log) liệt kê từng annotation log và đúng dòng code nó sinh ra, với `@Slf4j` là `private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(...)`. Mỗi trang tính năng của Lombok đều đặt code "With Lombok" (có annotation) cạnh code "Vanilla Java" (viết tay tương đương).
- **`@Column`**: [Javadoc của `@Column`](https://jakarta.ee/specifications/persistence/3.2/apidocs/jakarta.persistence/jakarta/persistence/Column.html) liệt kê các tham số (`name`, `nullable`, `length`, `unique`...) và giá trị mặc định của từng cái, ví dụ `length` mặc định là 255. Vì thế `Product.description` phải ghi `@Column(length = 2000)`.

### Không cần lên mạng: rê chuột trong VSCode

Javadoc được đóng gói cùng thư viện, nên trong VSCode:

1. **Rê chuột** lên tên annotation (ví dụ `@Slf4j`): hiện đoạn mô tả Javadoc.
2. **Ctrl + click**: mở mã nguồn của annotation. Đoạn comment `/** ... */` phía trên là Javadoc. Hai dòng `@Target(...)` (gắn được vào đâu) và `@Retention(...)` (giữ đến lúc biên dịch hay đến lúc chạy) cũng nằm ở đó.
3. Tra trên mạng theo dạng `tên thư viện + tên annotation`, ví dụ `lombok Slf4j`, `jakarta persistence Column`. Kết quả đầu thường là trang chính thức.
