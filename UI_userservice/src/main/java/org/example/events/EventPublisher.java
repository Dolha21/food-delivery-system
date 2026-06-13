package org.example.events;


import org.example.model.entity.Product;

public interface EventPublisher {
    void subscribe(EventListener listener);
    void unsubscribe(EventListener listener);
    void notifyListeners(String eventType, Product product);
}