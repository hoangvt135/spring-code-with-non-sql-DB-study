# Java: `import`

Dòng `import` làm gì, lúc nào nó có tác dụng.

Mỗi mục là một câu hỏi phát sinh trong lúc học, ghi rõ hỏi ở bài nào. Mục lục chung: [common_knowledge.md](../common_knowledge.md).

## Import thừa (import mà không dùng) có làm hệ thống chạy chậm đi không?

> Hỏi ở: [Bài 17 — Bước 2: `@Slf4j`](../study/archived/17-lombok-slf4j-getter-setter.md#bước-2--slf4j-bỏ-dòng-khai-báo-logger), khi dọn các dòng `import org.slf4j.Logger` / `LoggerFactory` không còn dùng

### Trả lời ngắn: **không**

Import thừa không làm app chạy chậm hơn, không tốn thêm RAM, không làm file `.jar` to hơn.

### Vì sao: `import` chỉ có tác dụng lúc biên dịch

`import` chỉ là **cách viết tắt tên class** cho trình biên dịch (`javac`). Viết `import org.slf4j.Logger;` thì trong file chỉ cần gõ `Logger` thay vì cả tên đầy đủ `org.slf4j.Logger`.

Khi biên dịch, `javac` thay mọi tên ngắn bằng tên đầy đủ rồi ghi vào file `.class`. **File `.class` không còn dòng `import` nào.** Import không dùng tới thì `javac` bỏ qua luôn, nên file `.class` sinh ra giống hệt như khi không có dòng import đó.

Lúc app chạy, JVM chỉ nạp một class khi code **thật sự dùng** class đó. JVM không biết file nguồn từng có dòng import nào.

| Lúc | Import thừa có ảnh hưởng không? |
|---|---|
| Biên dịch (`./gradlew build`, hot reload) | Gần như không: `javac` mất thêm thời gian không đáng kể để tra tên |
| Chạy app | Không |

### Vậy vì sao vẫn nên xoá?

- **Người đọc bị hiểu nhầm.** Thấy `import org.springframework.beans.factory.annotation.Value;` thì người đọc tưởng class có dùng `@Value` (cách mà project này đã chọn bỏ, xem [CLAUDE.md](../../CLAUDE.md)).
- **Có thể làm hỏng build về sau.** Import một class không còn tồn tại thì **biên dịch lỗi**, dù không dùng class đó. Ví dụ sau này gỡ một thư viện khỏi `build.gradle` mà còn sót dòng import của thư viện đó thì sẽ báo `package ... does not exist`.
- **IDE báo cảnh báo** (dòng import bị làm mờ), làm khó thấy các cảnh báo quan trọng khác.

### Import trùng 2 lần có sao không?

Import **cùng một class** 2 lần (ví dụ `import org.slf4j.Logger;` xuất hiện 2 lần trong `ProductService`) **vẫn biên dịch được**: theo đặc tả Java, dòng lặp lại bị bỏ qua. Nhưng import **2 class khác nhau trùng tên ngắn** (ví dụ `java.util.Date` và `java.sql.Date`) thì biên dịch lỗi.

### Dọn nhanh trong VSCode

`Shift + Alt + O` (lệnh **Organize Imports** của extension Java): xoá import thừa, xoá dòng trùng, sắp xếp lại các import còn lại.
