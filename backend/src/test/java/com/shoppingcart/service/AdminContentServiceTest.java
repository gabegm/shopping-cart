package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminCarouselRequest;
import com.shoppingcart.dto.request.AdminMenuRequest;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.CarouselItem;
import com.shoppingcart.model.Menu;
import com.shoppingcart.repository.CarouselRepository;
import com.shoppingcart.repository.MenuRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminContentServiceTest {

    @Mock MenuRepository     menuRepository;
    @Mock CarouselRepository carouselRepository;
    @InjectMocks AdminContentService service;

    // ── Menus ────────────────────────────────────────────────────────────────

    private Menu stubMenu() {
        return new Menu("shop", "Shop", true, "Index", "Products", null);
    }

    @Test
    void getAllMenus_delegatesToRepository() {
        when(menuRepository.findAll()).thenReturn(List.of(stubMenu()));
        assertThat(service.getAllMenus()).hasSize(1);
    }

    @Test
    void getMenuById_whenFound_returnsMenu() {
        when(menuRepository.findById("shop")).thenReturn(Optional.of(stubMenu()));
        assertThat(service.getMenuById("shop").id()).isEqualTo("shop");
    }

    @Test
    void getMenuById_whenNotFound_throws() {
        when(menuRepository.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getMenuById("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createMenu_delegatesToRepository() {
        var req = mock(AdminMenuRequest.class);
        service.createMenu(req);
        verify(menuRepository).create(req);
    }

    @Test
    void updateMenu_whenFound_callsUpdate() {
        when(menuRepository.findById("shop")).thenReturn(Optional.of(stubMenu()));
        var req = mock(AdminMenuRequest.class);
        service.updateMenu("shop", req);
        verify(menuRepository).update("shop", req);
    }

    @Test
    void updateMenu_whenNotFound_throws() {
        when(menuRepository.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateMenu("missing", mock(AdminMenuRequest.class)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteMenu_whenFound_callsDelete() {
        when(menuRepository.findById("shop")).thenReturn(Optional.of(stubMenu()));
        service.deleteMenu("shop");
        verify(menuRepository).delete("shop");
    }

    @Test
    void deleteMenu_whenNotFound_throws() {
        when(menuRepository.findById("missing")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteMenu("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── Carousel ─────────────────────────────────────────────────────────────

    private UUID carouselId = UUID.randomUUID();

    private CarouselItem stubCarousel() {
        return new CarouselItem(carouselId, "https://example.com/img.jpg", "Big sale", true);
    }

    @Test
    void getAllCarouselItems_delegatesToRepository() {
        when(carouselRepository.findAll()).thenReturn(List.of(stubCarousel()));
        assertThat(service.getAllCarouselItems()).hasSize(1);
    }

    @Test
    void getCarouselItemById_whenFound_returnsItem() {
        when(carouselRepository.findById(carouselId)).thenReturn(Optional.of(stubCarousel()));
        assertThat(service.getCarouselItemById(carouselId).id()).isEqualTo(carouselId);
    }

    @Test
    void getCarouselItemById_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(carouselRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getCarouselItemById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createCarouselItem_delegatesToRepository() {
        var req   = mock(AdminCarouselRequest.class);
        var newId = UUID.randomUUID();
        when(carouselRepository.create(req)).thenReturn(newId);
        assertThat(service.createCarouselItem(req)).isEqualTo(newId);
    }

    @Test
    void updateCarouselItem_whenFound_callsUpdate() {
        when(carouselRepository.findById(carouselId)).thenReturn(Optional.of(stubCarousel()));
        var req = mock(AdminCarouselRequest.class);
        service.updateCarouselItem(carouselId, req);
        verify(carouselRepository).update(carouselId, req);
    }

    @Test
    void updateCarouselItem_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(carouselRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateCarouselItem(id, mock(AdminCarouselRequest.class)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteCarouselItem_whenFound_callsDelete() {
        when(carouselRepository.findById(carouselId)).thenReturn(Optional.of(stubCarousel()));
        service.deleteCarouselItem(carouselId);
        verify(carouselRepository).delete(carouselId);
    }

    @Test
    void deleteCarouselItem_whenNotFound_throws() {
        UUID id = UUID.randomUUID();
        when(carouselRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteCarouselItem(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
