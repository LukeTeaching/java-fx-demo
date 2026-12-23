package org.example.demo1.dto;

public record StudentDTO(String id, String name) {
    public StudentDTO {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sinh viên không được để trống.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        id = id.trim();
        name = name.trim();
    }
}
