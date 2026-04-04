package com.shoppingcart.service;

import com.shoppingcart.dto.response.MenuTreeResponse;
import com.shoppingcart.model.Menu;
import com.shoppingcart.repository.MenuRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<MenuTreeResponse> getMenuTree() {
        List<Menu> all = menuRepository.findAllActive();
        // top-level items have no parent
        return all.stream()
                .filter(m -> m.parentId() == null)
                .map(parent -> toNode(parent, all))
                .collect(Collectors.toList());
    }

    private MenuTreeResponse toNode(Menu menu, List<Menu> all) {
        List<MenuTreeResponse> children = all.stream()
                .filter(m -> menu.id().equals(m.parentId()))
                .map(child -> toNode(child, all))
                .collect(Collectors.toList());
        return new MenuTreeResponse(menu.id(), menu.name(), menu.actionName(), menu.controllerName(), children);
    }
}
