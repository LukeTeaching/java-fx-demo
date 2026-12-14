# Sổ tay Xử lý Lỗi Thường Gặp (JavaFX & Maven)

> **Quy tắc tra cứu:** Nhấn `Ctrl + F` (hoặc `Cmd + F`), dán **từ khóa chính** trong dòng thông báo lỗi màu đỏ vào ô tìm kiếm. Không copy cả đường dẫn ổ đĩa cá nhân (ví dụ `C:\Users\TenBan\...`).

---
## Vài lỗi thường gặp
* **Lỗi `JavaFX runtime components are missing`:** Xảy ra khi bấm trực tiếp nút Run (mũi tên xanh) ở file `Main.java` thay vì chạy qua Maven. Hãy chạy bằng lệnh `mvn clean javafx:run` hoặc plugin `javafx:run` ở tab Maven.
* **Lỗi `'mvn' is not recognized` trong Terminal của IntelliJ:** Kiểm tra lại biến môi trường `PATH` của Maven và khởi động lại IntelliJ IDEA để IDE nhận biến môi trường mới.

* **Lỗi `javafx.fxml.LoadException` :** Xảy ra khi sai đường dẫn file `.fxml` trong `getResource()`, sai tên class ở thuộc tính `fx:controller`, hoặc khai báo `onAction="#tenHam"` trong Scene Builder nhưng chưa tạo hàm tương ứng trong Controller.

* **Lỗi phân quyền `module-info.java` (InaccessibleObjectException / @FXML bị null):** Xảy ra khi tách Controller sang package mới nhưng quên mở quyền phản chiếu (reflection). Cách sửa: thêm dòng `opens <ten.package.controller> to javafx.fxml;` vào `module-info.java`.

---

## 1. Lỗi Môi trường & Build (JDK / Maven)

### ❌ `'mvn' is not recognized as an internal or external command`
* **Triệu chứng:** Gõ lệnh `mvn clean javafx:run` trong Terminal của IntelliJ hoặc CMD thì báo không nhận diện được lệnh.
* **Nguyên nhân:** Máy chưa cài Maven độc lập hoặc chưa khai báo biến môi trường `PATH`.
* **Cách khắc phục:**
  1. **Cách nhanh nhất (Khuyên dùng):** Mở tab **Maven** ở cạnh phải IntelliJ IDEA → chọn `Plugins` → `javafx` → nhấp đúp `javafx:run` (dùng Maven Wrapper tích hợp sẵn của IDE).
  2. **Cách sửa triệt để:** Thêm đường dẫn thư mục `bin` của Maven (ví dụ `C:\apache-maven-3.9.x\bin`) vào System Environment Variables (`Path`), sau đó khởi động lại IntelliJ.

---

### ❌ `Error: JavaFX runtime components are missing, and are required to run this application`
* **Triệu chứng:** Bấm nút Play xanh lá trực tiếp tại hàm `main()` trong `App.java` thì chương trình crash ngay lập tức.
* **Nguyên nhân:** Từ JDK 11 trở đi, JavaFX không còn nằm sẵn trong JDK. Chạy trực tiếp `App.main()` bỏ qua cấu hình module-path của Maven.
* **Cách khắc phục:**
  * Không chạy trực tiếp file `App.java` nếu chưa cấu hình VM Options. Luôn chạy thông qua goal `javafx:run` của Maven.
  * Hoặc tạo một class trung gian `Launcher.java` chứa hàm `main` gọi ngược lại `App.main(args)` để chạy trực tiếp bằng nút Play của IDE.

---

## 2. Lỗi Cấu trúc Code & FXML

### ❌ `javafx.fxml.LoadException` hoặc `Location is not set`
* **Triệu chứng:** Chuyển Scene hoặc khởi động app bị văng lỗi `NullPointerException: Location is required` hoặc `LoadException` tại dòng `FXMLLoader.load(...)`.
* **Nguyên nhân:** 
  * Đổi tên thư mục/package chứa file `.fxml` hoặc Controller nhưng chưa cập nhật đường dẫn tương ứng
  * Sai thuộc tính `fx:controller` bên trong file FXML.
* **Cách khắc phục:**
  1. Kiểm tra đường dẫn trong `getResource("/com/example/view/ten-file.fxml")` — bắt buộc phải có dấu `/` ở đầu nếu tính từ gốc `src/main/resources`.
  2. Mở file `.fxml` bằng tab **Text**, kiểm tra dòng đầu tiên xem `fx:controller="package.hien.tai.TenController"` đã khớp chính xác với package mới chưa.
  3. Chạy `mvn clean` để xóa file build cũ còn sót lại trong thư mục `target/`.