package org.example.events;


import org.example.model.entity.Product;
import org.example.model.entity.User;

public interface EventListener {
    void update(String eventType, Product product, User user);
}