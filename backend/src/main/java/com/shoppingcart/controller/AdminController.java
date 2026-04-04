package com.shoppingcart.controller;

import com.shoppingcart.dto.request.*;
import com.shoppingcart.dto.response.*;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.*;
import com.shoppingcart.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Consolidated admin controller — all endpoints under /api/v1/admin/**
 * secured with ROLE_ADM.
 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADM')")
public class AdminController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final SaleRepository saleRepository;
    private final RoleRepository roleRepository;
    private final UserTypeRepository userTypeRepository;
    private final CountryRepository countryRepository;
    private final TownRepository townRepository;
    private final MenuRepository menuRepository;
    private final CarouselRepository carouselRepository;
    private final AdminMiscRepository adminMiscRepository;

    public AdminController(ProductRepository productRepository,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository,
                           OrderRepository orderRepository,
                           SaleRepository saleRepository,
                           RoleRepository roleRepository,
                           UserTypeRepository userTypeRepository,
                           CountryRepository countryRepository,
                           TownRepository townRepository,
                           MenuRepository menuRepository,
                           CarouselRepository carouselRepository,
                           AdminMiscRepository adminMiscRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.saleRepository = saleRepository;
        this.roleRepository = roleRepository;
        this.userTypeRepository = userTypeRepository;
        this.countryRepository = countryRepository;
        this.townRepository = townRepository;
        this.menuRepository = menuRepository;
        this.carouselRepository = carouselRepository;
        this.adminMiscRepository = adminMiscRepository;
    }

    // ======================== PRODUCTS ========================

    @GetMapping("/products")
    public List<Product> listProducts() { return productRepository.findAll(); }

    @PostMapping("/products")
    public ResponseEntity<Void> createProduct(@Valid @RequestBody AdminProductRequest req) {
        productRepository.create(req);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Void> updateProduct(@PathVariable UUID id, @Valid @RequestBody AdminProductRequest req) {
        productRepository.update(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productRepository.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ======================== CATEGORIES ========================

    @GetMapping("/categories")
    public List<Category> listCategories() { return categoryRepository.findAllActive(); }

    @PostMapping("/categories")
    public ResponseEntity<Void> createCategory(@Valid @RequestBody AdminCategoryRequest req) {
        categoryRepository.create(req);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<Void> updateCategory(@PathVariable String id, @Valid @RequestBody AdminCategoryRequest req) {
        categoryRepository.update(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id) {
        categoryRepository.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ======================== USERS ========================

    @GetMapping("/users")
    public List<AdminUserResponse> listUsers() { return userRepository.findAllForAdmin(); }

    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable UUID id, @Valid @RequestBody AdminUserRequest req) {
        userRepository.updateUserAdmin(id, req.active(), UUID.fromString(req.userTypeId()));
        return ResponseEntity.noContent().build();
    }

    // ======================== ORDERS ========================

    @GetMapping("/orders")
    public List<OrderResponse> listOrders() { return orderRepository.findAll(); }

    @GetMapping("/orders/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return orderRepository.findAll().stream()
                .filter(o -> o.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable UUID id, @Valid @RequestBody AdminOrderStatusRequest req) {
        orderRepository.updateStatus(id, req.status());
        return ResponseEntity.noContent().build();
    }

    // ======================== SALES ========================

    @GetMapping("/sales")
    public List<Sale> listSales() { return saleRepository.findAll(); }

    @GetMapping("/sales/{id}")
    public Sale getSale(@PathVariable UUID id) {
        return saleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + id));
    }

    @PostMapping("/sales")
    public ResponseEntity<Void> createSale(@Valid @RequestBody AdminSaleRequest req) {
        saleRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/sales/{id}")
    public ResponseEntity<Void> updateSale(@PathVariable UUID id, @Valid @RequestBody AdminSaleRequest req) {
        saleRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/sales/{id}")
    public ResponseEntity<Void> deleteSale(@PathVariable UUID id) {
        saleRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== ROLES ========================

    @GetMapping("/roles")
    public List<Role> listRoles() { return roleRepository.findAll(); }

    @GetMapping("/roles/{id}")
    public Role getRole(@PathVariable UUID id) {
        return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found: " + id));
    }

    @PostMapping("/roles")
    public ResponseEntity<Void> createRole(@Valid @RequestBody AdminRoleRequest req) {
        roleRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<Void> updateRole(@PathVariable UUID id, @Valid @RequestBody AdminRoleRequest req) {
        roleRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable UUID id) {
        roleRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== USER TYPES ========================

    @GetMapping("/user-types")
    public List<UserType> listUserTypes() { return userTypeRepository.findAll(); }

    @PostMapping("/user-types")
    public ResponseEntity<Void> createUserType(@Valid @RequestBody AdminUserTypeRequest req) {
        userTypeRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/user-types/{id}")
    public ResponseEntity<Void> updateUserType(@PathVariable UUID id, @Valid @RequestBody AdminUserTypeRequest req) {
        userTypeRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/user-types/{id}")
    public ResponseEntity<Void> deleteUserType(@PathVariable UUID id) {
        userTypeRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== COUNTRIES ========================

    @GetMapping("/countries")
    public List<Country> listCountries() { return countryRepository.findAll(); }

    @PostMapping("/countries")
    public ResponseEntity<Void> createCountry(@Valid @RequestBody AdminCountryRequest req) {
        countryRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/countries/{id}")
    public ResponseEntity<Void> updateCountry(@PathVariable UUID id, @Valid @RequestBody AdminCountryRequest req) {
        countryRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/countries/{id}")
    public ResponseEntity<Void> deleteCountry(@PathVariable UUID id) {
        countryRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== TOWNS ========================

    @GetMapping("/towns")
    public List<Town> listTowns() { return townRepository.findAll(); }

    @PostMapping("/towns")
    public ResponseEntity<Void> createTown(@Valid @RequestBody AdminTownRequest req) {
        townRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/towns/{id}")
    public ResponseEntity<Void> updateTown(@PathVariable UUID id, @Valid @RequestBody AdminTownRequest req) {
        townRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/towns/{id}")
    public ResponseEntity<Void> deleteTown(@PathVariable UUID id) {
        townRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== MENUS ========================

    @GetMapping("/menus")
    public List<Menu> listMenus() { return menuRepository.findAll(); }

    @PostMapping("/menus")
    public ResponseEntity<Void> createMenu(@Valid @RequestBody AdminMenuRequest req) {
        menuRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/menus/{id}")
    public ResponseEntity<Void> updateMenu(@PathVariable String id, @Valid @RequestBody AdminMenuRequest req) {
        menuRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/menus/{id}")
    public ResponseEntity<Void> deleteMenu(@PathVariable String id) {
        menuRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== CAROUSEL ========================

    @GetMapping("/carousel")
    public List<CarouselItem> listCarousel() { return carouselRepository.findAll(); }

    @PostMapping("/carousel")
    public ResponseEntity<Void> createCarousel(@Valid @RequestBody AdminCarouselRequest req) {
        carouselRepository.create(req); return ResponseEntity.noContent().build();
    }

    @PutMapping("/carousel/{id}")
    public ResponseEntity<Void> updateCarousel(@PathVariable UUID id, @Valid @RequestBody AdminCarouselRequest req) {
        carouselRepository.update(id, req); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/carousel/{id}")
    public ResponseEntity<Void> deleteCarousel(@PathVariable UUID id) {
        carouselRepository.delete(id); return ResponseEntity.noContent().build();
    }

    // ======================== REVIEWS ========================

    @GetMapping("/reviews")
    public List<Review> listReviews() { return adminMiscRepository.findAllReviews(); }

    @PutMapping("/reviews/{id}/active")
    public ResponseEntity<Void> setReviewActive(@PathVariable UUID id, @RequestBody AdminActiveRequest req) {
        adminMiscRepository.setReviewActive(id, req.active()); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        adminMiscRepository.deleteReview(id); return ResponseEntity.noContent().build();
    }

    // ======================== AUDITS ========================

    @GetMapping("/audits")
    public List<Audit> listAudits() { return adminMiscRepository.findAllAudits(); }
}
