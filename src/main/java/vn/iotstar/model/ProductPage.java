package vn.iotstar.model;

import java.util.List;

import vn.iotstar.entity.Product;

public record ProductPage(List<Product> content, int totalPages, long totalElements, int currentPage) {}