package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import vn.iotstar.entity.Product;

public interface IProductService {
    List<Product> findAll();
    Page<Product> findAll(Pageable pageable);
    Optional<Product> findById(Long id);
    Optional<Product> findByProductName(String name);
    Product save(Product entity);
    void delete(Product entity);
    void deleteById(Long id);
    Page<Product> findByProductNameContaining(String name, Pageable pageable);
    List<Product> findAllByOrderByUnitPriceAsc();
    List<Product> findByCategoryId(Long categoryId);
}