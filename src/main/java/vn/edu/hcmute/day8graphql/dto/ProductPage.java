package vn.edu.hcmute.day8graphql.dto;

import java.util.List;

public record ProductPage(List<ProductView> content, int page, int size, long totalElements, int totalPages) { }
