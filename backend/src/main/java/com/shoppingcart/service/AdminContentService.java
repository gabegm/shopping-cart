package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminCarouselRequest;
import com.shoppingcart.dto.request.AdminMenuRequest;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.CarouselItem;
import com.shoppingcart.model.Menu;
import com.shoppingcart.repository.CarouselRepository;
import com.shoppingcart.repository.MenuRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminContentService {
    private final MenuRepository menuRepository;
    private final CarouselRepository carouselRepository;

    public AdminContentService(MenuRepository menuRepository, CarouselRepository carouselRepository) {
        this.menuRepository = menuRepository;
        this.carouselRepository = carouselRepository;
    }

    public List<Menu> getAllMenus() { return menuRepository.findAll(); }
    public Menu getMenuById(String id) { return menuRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Menu not found: " + id)); }
    public void createMenu(AdminMenuRequest req) { menuRepository.create(req); }
    public void updateMenu(String id, AdminMenuRequest req) { getMenuById(id); menuRepository.update(id, req); }
    public void deleteMenu(String id) { getMenuById(id); menuRepository.delete(id); }

    public List<CarouselItem> getAllCarouselItems() { return carouselRepository.findAll(); }
    public CarouselItem getCarouselItemById(UUID id) { return carouselRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Carousel item not found: " + id)); }
    public UUID createCarouselItem(AdminCarouselRequest req) { return carouselRepository.create(req); }
    public void updateCarouselItem(UUID id, AdminCarouselRequest req) { getCarouselItemById(id); carouselRepository.update(id, req); }
    public void deleteCarouselItem(UUID id) { getCarouselItemById(id); carouselRepository.delete(id); }
}
