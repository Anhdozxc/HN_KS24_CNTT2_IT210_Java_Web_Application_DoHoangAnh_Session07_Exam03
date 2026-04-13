package com.rikkei.session07_03.service;

import com.rikkei.session07_03.model.Food;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class FoodStore {

    private static final List<Food> FOODS = new ArrayList<>();

    public void addFood(Food food) {
        FOODS.add(food);
    }

    public List<Food> getFoods() {
        return Collections.unmodifiableList(FOODS);
    }

    public int size() {
        return FOODS.size();
    }
}

