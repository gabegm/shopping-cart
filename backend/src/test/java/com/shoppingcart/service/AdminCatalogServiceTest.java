package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.*;
import com.shoppingcart.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCatalogServiceTest {

    @Mock SaleRepository     saleRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock RoleRepository     roleRepository;
    @Mock UserTypeRepository userTypeRepository;
    @Mock CountryRepository  countryRepository;
    @Mock TownRepository     townRepository;

    @InjectMocks AdminCatalogService service;

    // ── Sales ────────────────────────────────────────────────────────────────

    @Test
    void getAllSales_delegatesToRepository() {
        var sale = new Sale(UUID.randomUUID(), 10.0, LocalDate.now(), LocalDate.now().plusDays(7), true);
        when(saleRepository.findAll()).thenReturn(List.of(sale));
        assertThat(service.getAllSales()).containsExactly(sale);
    }

    @Test
    void getSaleById_whenFound_returnsSale() {
        var id   = UUID.randomUUID();
        var sale = new Sale(id, 5.0, LocalDate.now(), LocalDate.now().plusDays(1), true);
        when(saleRepository.findById(id)).thenReturn(Optional.of(sale));
        assertThat(service.getSaleById(id)).isEqualTo(sale);
    }

    @Test
    void getSaleById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getSaleById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSale_delegatesToRepository() {
        var req  = mock(com.shoppingcart.dto.request.AdminSaleRequest.class);
        var newId = UUID.randomUUID();
        when(saleRepository.create(req)).thenReturn(newId);
        assertThat(service.createSale(req)).isEqualTo(newId);
    }

    @Test
    void updateSale_whenFound_callsUpdate() {
        var id   = UUID.randomUUID();
        var sale = new Sale(id, 5.0, LocalDate.now(), LocalDate.now().plusDays(1), true);
        var req  = mock(com.shoppingcart.dto.request.AdminSaleRequest.class);
        when(saleRepository.findById(id)).thenReturn(Optional.of(sale));
        service.updateSale(id, req);
        verify(saleRepository).update(id, req);
    }

    @Test
    void updateSale_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateSale(id, mock(com.shoppingcart.dto.request.AdminSaleRequest.class)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSale_whenFound_callsDelete() {
        var id   = UUID.randomUUID();
        var sale = new Sale(id, 5.0, LocalDate.now(), LocalDate.now().plusDays(1), true);
        when(saleRepository.findById(id)).thenReturn(Optional.of(sale));
        service.deleteSale(id);
        verify(saleRepository).delete(id);
    }

    @Test
    void deleteSale_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(saleRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteSale(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Categories ───────────────────────────────────────────────────────────

    @Test
    void getAllCategories_delegatesToRepository() {
        var cat = new Category("electronics", "Electronics", true, null);
        when(categoryRepository.findAll()).thenReturn(List.of(cat));
        assertThat(service.getAllCategories()).containsExactly(cat);
    }

    @Test
    void getCategoryById_whenNotFound_throws() {
        when(categoryRepository.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getCategoryById("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCategory_whenFound_callsDelete() {
        var cat = new Category("books", "Books", true, null);
        when(categoryRepository.findById("books")).thenReturn(Optional.of(cat));
        service.deleteCategory("books");
        verify(categoryRepository).delete("books");
    }

    // ── Roles ────────────────────────────────────────────────────────────────

    @Test
    void getAllRoles_delegatesToRepository() {
        var role = new Role(UUID.randomUUID(), "USR", "User", true);
        when(roleRepository.findAll()).thenReturn(List.of(role));
        assertThat(service.getAllRoles()).containsExactly(role);
    }

    @Test
    void getRoleById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(roleRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getRoleById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteRole_whenFound_callsDelete() {
        var id   = UUID.randomUUID();
        var role = new Role(id, "ADM", "Admin", true);
        when(roleRepository.findById(id)).thenReturn(Optional.of(role));
        service.deleteRole(id);
        verify(roleRepository).delete(id);
    }

    // ── UserTypes ────────────────────────────────────────────────────────────

    @Test
    void getUserTypeById_whenFound_returnsUserType() {
        var id = UUID.randomUUID();
        var ut = new UserType(id, "Standard", true);
        when(userTypeRepository.findById(id)).thenReturn(Optional.of(ut));
        assertThat(service.getUserTypeById(id)).isEqualTo(ut);
    }

    @Test
    void getUserTypeById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(userTypeRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getUserTypeById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteUserType_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(userTypeRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteUserType(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Countries ────────────────────────────────────────────────────────────

    @Test
    void getCountryById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(countryRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getCountryById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCountry_whenFound_callsDelete() {
        var id      = UUID.randomUUID();
        var country = new Country(id, "Malta", true);
        when(countryRepository.findById(id)).thenReturn(Optional.of(country));
        service.deleteCountry(id);
        verify(countryRepository).delete(id);
    }

    // ── Towns ────────────────────────────────────────────────────────────────

    @Test
    void getTownById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(townRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getTownById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteTown_whenFound_callsDelete() {
        var id   = UUID.randomUUID();
        var town = new Town(id, "Valletta", true, UUID.randomUUID());
        when(townRepository.findById(id)).thenReturn(Optional.of(town));
        service.deleteTown(id);
        verify(townRepository).delete(id);
    }
}
