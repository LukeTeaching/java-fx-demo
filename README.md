# demo-1

# Lập trình Trực quan với JavaFX (Demo & Tài liệu thực hành)

Repository lưu trữ mã nguồn demo theo từng buổi học cho môn **Lập trình Trực quan với JavaFX**.

## 1. Yêu cầu môi trường
Sinh viên cần cài đặt đồng bộ các công cụ sau để tránh lỗi biên dịch:
* **JDK:** Phiên bản 21 (LTS) — *khuyến nghị Eclipse Temurin hoặc Oracle JDK*.
* **Build Tool:** Apache Maven 3.9+ (hoặc dùng Maven tích hợp sẵn trong IntelliJ).
* **IDE:** IntelliJ IDEA (Community hoặc Ultimate).
* **UI Designer:** Gluon Scene Builder.
* **Version Control:** Git.

## 2. Danh sách các bài Demo

| Thư mục | Chủ đề | Nội dung trọng tâm |
| :--- | :--- | :--- |
| `01-stage-scene-maven` | Kiến trúc JavaFX & Maven | `Stage`, `Scene`, `Scene Graph`, cấu hình `pom.xml` |
| `02-layouts-controls-events` | Bố cục & Sự kiện | `VBox`, `HBox`, `GridPane`, `BorderPane`, Event Handling |
| `03-fxml-scenebuilder` | Thiết kế UI với FXML | Tách giao diện FXML, Controller, `@FXML`, Scene Builder |
| `04-mvc-tableview-navigation` | Ứng dụng nhiều màn hình | `TableView`, `ObservableList`, chuyển Scene, truyền dữ liệu |
| `05-database-jdbc-crud` | Kết nối CSDL | JDBC, mô hình DAO, thao tác CRUD (SQLite / MySQL) |
| `06-packaging-release` | Đóng gói ứng dụng | Tạo Fat JAR hoặc bộ cài đặt với `jpackage` |

## 3. Hướng dẫn lấy và cập nhật code

**Lần đầu tiên (đầu môn học):**
```bash
git clone <URL-REPO-CUA-BAN>
cd javafx-visual-programming-demos
```

**Các buổi học tiếp theo (chỉ cần kéo bài mới về):**
```bash
git pull origin main
```
> **Lưu ý:** Không sửa trực tiếp trên code demo nếu bạn muốn `git pull` không bị lỗi conflict. Hãy copy thư mục buổi học ra ngoài hoặc tạo một nhánh riêng (`git checkout -b thuc-hanh-buoi-01`) để tự code lại.

## 4. Cách mở và chạy một bài Demo



### Cách 1: Chạy trên IntelliJ IDEA (Khuyên dùng)
1. Mở IntelliJ IDEA -> chọn **File** -> **Open...**
2. Trỏ trực tiếp vào file `pom.xml` bên trong thư mục buổi học (ví dụ: `01-stage-scene-maven/pom.xml`) -> chọn **Open as Project**.
3. Chờ Maven tải xong thư viện JavaFX.
4. Mở tab **Maven** (cạnh phải màn hình) -> chọn **Plugins** -> **javafx** -> nhấp đúp **`javafx:run`**.

### Cách 2: Chạy bằng Terminal
Di chuyển vào đúng thư mục của buổi học và chạy lệnh:
```bash
cd 01-stage-scene-maven
mvn clean javafx:run
```

## 5. Xử lý lỗi thường gặp
* **Lỗi `JavaFX runtime components are missing`:** Xảy ra khi bấm trực tiếp nút Run (mũi tên xanh) ở file `Main.java` thay vì chạy qua Maven. Hãy chạy bằng lệnh `mvn clean javafx:run` hoặc plugin `javafx:run` ở tab Maven.
* **Lỗi `'mvn' is not recognized` trong Terminal của IntelliJ:** Kiểm tra lại biến môi trường `PATH` của Maven và khởi động lại IntelliJ IDEA để IDE nhận biến môi trường mới.

* **Lỗi `javafx.fxml.LoadException` :** Xảy ra khi sai đường dẫn file `.fxml` trong `getResource()`, sai tên class ở thuộc tính `fx:controller`, hoặc khai báo `onAction="#tenHam"` trong Scene Builder nhưng chưa tạo hàm tương ứng trong Controller.

* **Lỗi phân quyền `module-info.java` (InaccessibleObjectException / @FXML bị null):** Xảy ra khi tách Controller sang package mới nhưng quên mở quyền phản chiếu (reflection). Cách sửa: thêm dòng `opens <ten.package.controller> to javafx.fxml;` vào `module-info.java`.