package org.example.demo1.controllers;

import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.example.demo1.models.Student;

public class ResponsiveController extends BaseController {
    @FXML
    private TextField txtId, txtSearch;
    @FXML
    private TextField txtName;
    @FXML
    private TableView<Student> tblStudent;
    @FXML
    private TableColumn<Student, String> colId;
    @FXML
    private TableColumn<Student, String> colName;
    @FXML
    private Button btnDelete, btnSave, btnClear;

    private ObservableList<Student> studentList;

    @FXML
    protected void initialize() {


        colId.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        colName.setCellValueFactory(cellData -> cellData.getValue().nameProperty());

        colId.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle(""); // BẮT BUỘC reset style để chống lỗi cell virtualization khi scroll
                } else {
                    setText("[#" + item + "]");
                    setStyle(item.startsWith("00") ? "-fx-text-fill: #1a73e8; -fx-font-weight: bold;" : "");
                }
            }
        });

        studentList = FXCollections.observableArrayList(
                new Student("001", "Luke"),
                new Student("002", "Loc")
        );


        // Bọc danh sách gốc vào FilteredList (mặc định p -> true là hiển thị tất cả)
        FilteredList<Student> filteredData = new FilteredList<>(studentList, p -> true);

        // 3. Lắng nghe thay đổi trên ô tìm kiếm để cập nhật điều kiện lọc (Predicate)
        txtSearch.textProperty().addListener((observable, oldValue, newValue) ->
                filteredData.setPredicate(student -> {
                    // Nếu ô tìm kiếm trống -> hiển thị toàn bộ
                    if (newValue == null || newValue.isBlank()) {
                        return true;
                    }

                    String keyword = newValue.trim().toLowerCase();

                    // Khớp theo ID hoặc Tên (không phân biệt hoa thường)
                    return student.getId().toLowerCase().contains(keyword)
                            || student.getName().toLowerCase().contains(keyword);
                }));

        // 4. Bọc FilteredList vào SortedList để giữ tính năng bấm tiêu đề cột sắp xếp
        SortedList<Student> sortedData = new SortedList<>(filteredData);

        // 5. Ràng buộc bộ so sánh sắp xếp của SortedList với TableView
        sortedData.comparatorProperty().bind(tblStudent.comparatorProperty());


        // 6. Gắn lớp ngoài cùng (sortedData) vào TableView
        tblStudent.setItems(sortedData);

        // Tự động bật/tắt nút Xóa mỗi khi vùng chọn thay đổi (chuột, phím mũi tên, hoặc khi bảng rỗng)
        btnDelete.disableProperty().bind(
                tblStudent.getSelectionModel().selectedItemProperty().isNull()
        );
        btnClear.disableProperty().bind(
                tblStudent.getSelectionModel().selectedItemProperty().isNull()
        );
        var selectedItem = tblStudent.getSelectionModel().selectedItemProperty();
        txtId.disableProperty().bind(selectedItem.isNotNull());
        btnSave.textProperty().bind(
                Bindings.when(selectedItem.isNotNull()).then("Cập nhật").otherwise("Thêm")
        );
        // 2. Dùng listener để đổ dữ liệu lên form khi đổi dòng (an toàn cả khi Ctrl+Click bỏ chọn)
        selectedItem.addListener((obs, oldStudent, newStudent) -> {
            if (newStudent != null) {
                txtId.setText(newStudent.getId());
                txtName.setText(newStudent.getName());
            } else {
                txtId.clear();
                txtName.clear();
            }
        });
    }

    @FXML
    protected void handleTableClick(MouseEvent event) {
        // Xác minh người dùng thực sự double-click vào một dòng dữ liệu (tránh click nhầm header hoặc khoảng trống)
        if (event.getButton() != MouseButton.PRIMARY || event.getClickCount() != 2 || !isClickOnValidRow(event)) {
            return;
        }
        Student selectedStudent = tblStudent.getSelectionModel().getSelectedItem();
        if (selectedStudent != null) {
            switchScene(event, "detail-view.fxml", (DetailController controller) -> controller.initData(selectedStudent));
        }

    }

    @FXML
    protected void handleSaveAction(ActionEvent event) {
        String id = txtId.getText() == null ? "" : txtId.getText().trim();
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        if (id.isEmpty() || name.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Lỗi nhập liệu", "Vui lòng nhập đầy đủ ID và Tên sinh viên.");
            return;
        }
        Student selectedItem = tblStudent.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            boolean isDuplicateId = studentList.stream()
                    .anyMatch(s -> s.getId().equalsIgnoreCase(id));
            if (isDuplicateId) {
                showAlert(Alert.AlertType.WARNING, "Trùng mã sinh viên", "ID '" + id + "' đã tồn tại trong danh sách.");
                txtId.requestFocus();
                return;
            }
            studentList.add(new Student(id, name));
        } else {
            selectedItem.setName(name);
            tblStudent.getSelectionModel().clearSelection();
        }
        txtId.clear();
        txtName.clear();
        txtId.requestFocus();
    }

    @FXML
    protected void handleDelete() {
        Student selectedStudent = tblStudent.getSelectionModel().getSelectedItem();
        if (selectedStudent == null) {
            return;
        }

        boolean confirmed = showConfirmation(
                "Xác nhận xóa",
                "Bạn có chắc chắn muốn xóa sinh viên có ID: " + selectedStudent.getId() + "?"
        );

        if (confirmed) {
            studentList.remove(selectedStudent);
            tblStudent.getSelectionModel().clearSelection();
        }
    }

    @FXML
    protected void handleClear() {
        txtId.clear();
        txtName.clear();
        txtId.requestFocus();
        tblStudent.getSelectionModel().clearSelection();

    }

    @FXML
    public void switchToHomeScene(ActionEvent event) {
        switchScene(event, "hello-view.fxml");
    }

    /**
     * Leo ngược cây Node từ điểm click để kiểm tra xem có nằm trong TableRow không rỗng hay không.
     */
    private boolean isClickOnValidRow(MouseEvent event) {
        Node target = (Node) event.getTarget();
        while (target != null && target != tblStudent) {
            if (target instanceof TableRow<?> row) {
                return !row.isEmpty();
            }
            target = target.getParent();
        }
        return false;
    }
}