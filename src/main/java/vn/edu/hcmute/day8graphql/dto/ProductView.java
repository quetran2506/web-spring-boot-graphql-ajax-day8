package vn.edu.hcmute.day8graphql.dto;

public record ProductView(
        Long id,
        String name,
        String description,
        Double price,
        int stock,
        Long categoryId,
        String categoryName,
        String imageUrl,
        String createdAt) { }
