package com.shoppingcart.controller;

import com.shoppingcart.model.CarouselItem;
import com.shoppingcart.repository.CarouselRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/carousel")
public class CarouselController {

    private final CarouselRepository carouselRepository;

    public CarouselController(CarouselRepository carouselRepository) {
        this.carouselRepository = carouselRepository;
    }

    @GetMapping
    public List<CarouselItem> getActiveItems() {
        return carouselRepository.findActive();
    }
}
