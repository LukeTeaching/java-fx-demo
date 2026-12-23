package org.example.demo1.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.example.demo1.dao.Database;
import org.example.demo1.dao.StudentDAO;
import org.example.demo1.models.Student;
import org.example.demo1.services.StudentService;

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

    private final ObservableList<Student> studentList = FXCollections.observableArrayList();

    // Thêm biến lưu bản sao để rollback nếu người dùng xóa trắng tên
    private String backupName;
    private StudentService studentService;

    @FXML
    protected void initialize() {
        Database.initialize();
        this.studentService = new StudentService(new StudentDAO());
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

        try {
            studentList.setAll(studentService.getAllStudents());
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }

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

        // Khóa trạng thái các control bằng Property Binding
        var selectedItem = tblStudent.getSelectionModel().selectedItemProperty();
        btnDelete.disableProperty().bind(selectedItem.isNull());
        btnClear.disableProperty().bind(selectedItem.isNull());
        txtId.disableProperty().bind(selectedItem.isNotNull());
        btnSave.disableProperty().bind(selectedItem.isNotNull());

        // Quản lý vòng đời bindBidirectional + Rollback khi bỏ trống tên
        selectedItem.addListener((obs, oldStudent, newStudent) -> {
            if (oldStudent != null) {
                txtName.textProperty().unbindBidirectional(oldStudent.nameProperty());
                if (oldStudent.getName() == null || oldStudent.getName().isBlank()) {
                    oldStudent.setName(backupName);
                }
            }

            if (newStudent != null) {
                backupName = newStudent.getName();
                txtId.setText(newStudent.getId());
                txtName.textProperty().bindBidirectional(newStudent.nameProperty());
            } else {
                backupName = null;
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
        try {
            Student student = studentService.addStudent(txtId.getText(), txtName.getText());
            studentList.add(student);

            txtId.clear();
            txtName.clear();
            txtId.requestFocus();
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.WARNING, "Lỗi nhập liệu", e.getMessage());
            txtId.requestFocus();
        } catch (RuntimeException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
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
            try {
                studentService.deleteStudent(selectedStudent.getId());
                studentList.remove(selectedStudent);
                tblStudent.getSelectionModel().clearSelection();
            } catch (RuntimeException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
            }
        }
    }

    @FXML
    protected void handleClear() {
        tblStudent.getSelectionModel().clearSelection();
        txtId.requestFocus();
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