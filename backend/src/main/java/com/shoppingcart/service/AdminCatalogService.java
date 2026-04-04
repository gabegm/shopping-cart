package com.shoppingcart.service;

import com.shoppingcart.dto.request.*;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.*;
import com.shoppingcart.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminCatalogService {
    private final SaleRepository saleRepository;
    private final CategoryRepository categoryRepository;
    private final RoleRepository roleRepository;
    private final UserTypeRepository userTypeRepository;
    private final CountryRepository countryRepository;
    private final TownRepository townRepository;

    public AdminCatalogService(SaleRepository saleRepository,
                                CategoryRepository categoryRepository,
                                RoleRepository roleRepository,
                                UserTypeRepository userTypeRepository,
                                CountryRepository countryRepository,
                                TownRepository townRepository) {
        this.saleRepository = saleRepository;
        this.categoryRepository = categoryRepository;
        this.roleRepository = roleRepository;
        this.userTypeRepository = userTypeRepository;
        this.countryRepository = countryRepository;
        this.townRepository = townRepository;
    }

    // Sales
    public List<Sale> getAllSales() { return saleRepository.findAll(); }
    public Sale getSaleById(UUID id) { return saleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + id)); }
    public UUID createSale(AdminSaleRequest req) { return saleRepository.create(req); }
    public void updateSale(UUID id, AdminSaleRequest req) { getSaleById(id); saleRepository.update(id, req); }
    public void deleteSale(UUID id) { getSaleById(id); saleRepository.delete(id); }

    // Categories
    public List<Category> getAllCategories() { return categoryRepository.findAll(); }
    public Category getCategoryById(String id) { return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id)); }
    public void createCategory(AdminCategoryRequest req) { categoryRepository.create(req); }
    public void updateCategory(String id, AdminCategoryRequest req) { getCategoryById(id); categoryRepository.update(id, req); }
    public void deleteCategory(String id) { getCategoryById(id); categoryRepository.delete(id); }

    // Roles
    public List<Role> getAllRoles() { return roleRepository.findAll(); }
    public Role getRoleById(UUID id) { return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found: " + id)); }
    public UUID createRole(AdminRoleRequest req) { return roleRepository.create(req); }
    public void updateRole(UUID id, AdminRoleRequest req) { getRoleById(id); roleRepository.update(id, req); }
    public void deleteRole(UUID id) { getRoleById(id); roleRepository.delete(id); }

    // UserTypes
    public List<UserType> getAllUserTypes() { return userTypeRepository.findAll(); }
    public UserType getUserTypeById(UUID id) { return userTypeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("UserType not found: " + id)); }
    public UUID createUserType(AdminUserTypeRequest req) { return userTypeRepository.create(req); }
    public void updateUserType(UUID id, AdminUserTypeRequest req) { getUserTypeById(id); userTypeRepository.update(id, req); }
    public void deleteUserType(UUID id) { getUserTypeById(id); userTypeRepository.delete(id); }

    // Countries
    public List<Country> getAllCountries() { return countryRepository.findAll(); }
    public Country getCountryById(UUID id) { return countryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Country not found: " + id)); }
    public UUID createCountry(AdminCountryRequest req) { return countryRepository.create(req); }
    public void updateCountry(UUID id, AdminCountryRequest req) { getCountryById(id); countryRepository.update(id, req); }
    public void deleteCountry(UUID id) { getCountryById(id); countryRepository.delete(id); }

    // Towns
    public List<Town> getAllTowns() { return townRepository.findAll(); }
    public Town getTownById(UUID id) { return townRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Town not found: " + id)); }
    public UUID createTown(AdminTownRequest req) { return townRepository.create(req); }
    public void updateTown(UUID id, AdminTownRequest req) { getTownById(id); townRepository.update(id, req); }
    public void deleteTown(UUID id) { getTownById(id); townRepository.delete(id); }
}
