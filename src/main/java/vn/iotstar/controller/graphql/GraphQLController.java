package vn.iotstar.controller.graphql;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.CategoryPage;
import vn.iotstar.model.ProductInput;
import vn.iotstar.model.ProductPage;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
public class GraphQLController {

    private final ICategoryService categoryService;
    private final IProductService productService;

    public GraphQLController(ICategoryService categoryService, IProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // ==================== QUERIES ====================

    @QueryMapping
    public List<Product> productsSortedByPriceAsc() {
        return productService.findAllByOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    @QueryMapping
    public List<Category> allCategories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id).orElse(null);
    }

    @QueryMapping
    public CategoryPage categoriesPage(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(p, s);
        Page<Category> result = (keyword != null && !keyword.trim().isEmpty())
                ? categoryService.findByCategoryNameContaining(keyword.trim(), pageable)
                : categoryService.findAll(pageable);
        return new CategoryPage(result.getContent(), result.getTotalPages(), result.getTotalElements(), result.getNumber());
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id).orElse(null);
    }

    @QueryMapping
    public ProductPage productsPage(@Argument String keyword, @Argument Integer page, @Argument Integer size) {
        int p = (page != null && page >= 0) ? page : 0;
        int s = (size != null && size > 0) ? size : 5;
        Pageable pageable = PageRequest.of(p, s);
        Page<Product> result = (keyword != null && !keyword.trim().isEmpty())
                ? productService.findByProductNameContaining(keyword.trim(), pageable)
                : productService.findAll(pageable);
        return new ProductPage(result.getContent(), result.getTotalPages(), result.getTotalElements(), result.getNumber());
    }

    // ==================== MUTATIONS ====================

    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category cate = new Category();
        cate.setCategoryName(input.categoryName());
        cate.setIcon(input.icon());
        return categoryService.save(cate);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category cate = categoryService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category ID: " + id));
        cate.setCategoryName(input.categoryName());
        if (input.icon() != null && !input.icon().isEmpty()) {
            cate.setIcon(input.icon());
        }
        return categoryService.save(cate);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (categoryService.findById(id).isEmpty()) return false;
        categoryService.deleteById(id);
        return true;
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category cate = categoryService.findById(input.categoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category ID: " + input.categoryId()));
        Product prod = new Product();
        prod.setProductName(input.productName());
        prod.setQuantity(input.quantity());
        prod.setUnitPrice(input.unitPrice());
        prod.setImages(input.images());
        prod.setDescription(input.description());
        prod.setDiscount(input.discount() != null ? input.discount() : 0.0);
        prod.setStatus(input.status() != null ? input.status().shortValue() : (short) 1);
        prod.setCreateDate(new Date());
        prod.setCategory(cate);
        return productService.save(prod);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product prod = productService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Product ID: " + id));
        Category cate = categoryService.findById(input.categoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category ID: " + input.categoryId()));
        prod.setProductName(input.productName());
        prod.setQuantity(input.quantity());
        prod.setUnitPrice(input.unitPrice());
        if (input.images() != null && !input.images().isEmpty()) {
            prod.setImages(input.images());
        }
        prod.setDescription(input.description());
        prod.setDiscount(input.discount() != null ? input.discount() : 0.0);
        prod.setStatus(input.status() != null ? input.status().shortValue() : (short) 1);
        prod.setCategory(cate);
        return productService.save(prod);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (productService.findById(id).isEmpty()) return false;
        productService.deleteById(id);
        return true;
    }
}