package vn.iotstar.model;

import java.util.List;

import vn.iotstar.entity.Category;

public record CategoryPage(List<Category> content, int totalPages, long totalElements, int currentPage) {}