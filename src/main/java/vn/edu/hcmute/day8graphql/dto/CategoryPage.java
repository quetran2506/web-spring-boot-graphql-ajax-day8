package vn.edu.hcmute.day8graphql.dto;

import java.util.List;

public record CategoryPage(List<CategoryView> content, int page, int size, long totalElements, int totalPages) { }
