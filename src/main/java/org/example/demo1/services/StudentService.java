package org.example.demo1.services;

import org.example.demo1.dao.StudentDAO;
import org.example.demo1.dto.StudentDTO;
import org.example.demo1.models.Student;

import java.util.List;

public class StudentService {
    private final StudentDAO studentDao;

    public StudentService(StudentDAO studentDao) {
        this.studentDao = studentDao;
    }

    public List<Student> getAllStudents() {
        return studentDao.findAll().stream()
                .map(this::toModel) // equal .map(value -> this.toModel(value))
                .toList();
    }

    public Student addStudent(String id, String fullName) {
        StudentDTO dto = new StudentDTO(id, fullName);

        if (studentDao.findById(dto.id()).isPresent()) {
            throw new IllegalArgumentException("Mã sinh viên đã tồn tại: " + dto.id());
        }

        studentDao.insert(dto);
        return toModel(dto);
    }

    public void deleteStudent(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID không hợp lệ.");
        }
        studentDao.deleteById(id.trim());
    }

    private Student toModel(StudentDTO dto) {
        return new Student(dto.id(), dto.name());
    }
}
