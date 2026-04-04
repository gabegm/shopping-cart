package com.shoppingcart.service;

import com.shoppingcart.dto.response.MenuTreeResponse;
import com.shoppingcart.model.Menu;
import com.shoppingcart.repository.MenuRepository;
import com.shoppingcart.service.MenuService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock MenuRepository menuRepository;
    @InjectMocks MenuService menuService;

    @Test
    void getMenuTree_buildsNestedTreeFromFlatList() {
        var parent  = new Menu("electronics", "Electronics", true, "Index", "Products", null);
        var child1  = new Menu("phones",      "Phones",      true, "ByCategory", "Products", "electronics");
        var child2  = new Menu("laptops",     "Laptops",     true, "ByCategory", "Products", "electronics");
        var topLevel2 = new Menu("clothing",  "Clothing",    true, "Index", "Products", null);

        when(menuRepository.findAllActive()).thenReturn(List.of(parent, child1, child2, topLevel2));

        List<MenuTreeResponse> tree = menuService.getMenuTree();

        assertThat(tree).hasSize(2);

        MenuTreeResponse electronicsNode = tree.stream()
                .filter(n -> n.id().equals("electronics")).findFirst().orElseThrow();
        assertThat(electronicsNode.children()).hasSize(2);
        assertThat(electronicsNode.children())
                .extracting(MenuTreeResponse::id)
                .containsExactlyInAnyOrder("phones", "laptops");

        MenuTreeResponse clothingNode = tree.stream()
                .filter(n -> n.id().equals("clothing")).findFirst().orElseThrow();
        assertThat(clothingNode.children()).isEmpty();
    }

    @Test
    void getMenuTree_withNoMenus_returnsEmptyList() {
        when(menuRepository.findAllActive()).thenReturn(List.of());
        assertThat(menuService.getMenuTree()).isEmpty();
    }

    @Test
    void getMenuTree_withOnlyTopLevel_returnsFlat() {
        when(menuRepository.findAllActive()).thenReturn(List.of(
                new Menu("a", "A", true, "action", "ctrl", null),
                new Menu("b", "B", true, "action", "ctrl", null)
        ));
        List<MenuTreeResponse> tree = menuService.getMenuTree();
        assertThat(tree).hasSize(2);
        tree.forEach(n -> assertThat(n.children()).isEmpty());
    }
}
