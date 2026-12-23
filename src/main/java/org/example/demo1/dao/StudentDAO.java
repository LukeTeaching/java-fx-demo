package org.example.demo1.dao;

import org.example.demo1.dto.StudentDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {

    public List<StudentDTO> findAll() {
        List<StudentDTO> list = new ArrayList<>();
        String sql = "SELECT id, name FROM students";
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new StudentDTO(
                        rs.getString("id"),
                        rs.getString("name")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi đọc danh sách sinh viên", e);
        }
        return list;
    }

    public Optional<StudentDTO> findById(String id) {
        String sql = "SELECT id, name FROM students WHERE LOWER(id) = LOWER(?)";
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new StudentDTO(
                            rs.getString("id"),
                            rs.getString("name")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi tìm sinh viên ID: " + id, e);
        }
        return Optional.empty();
    }

    public void insert(StudentDTO dto) {
        String sql = "INSERT INTO students (id, name) VALUES (?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dto.id());
            ps.setString(2, dto.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thêm sinh viên: " + dto.id(), e);
        }
    }

    public void deleteById(String id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi xóa sinh viên ID: " + id, e);
        }
    }
}
