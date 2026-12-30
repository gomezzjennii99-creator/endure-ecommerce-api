package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

@Service
public class OrderService
{
    //saves the customer's order in the orders table
    private final OrderRepository orderRepository;

    //saves each purchased product in the order_line_items table
    private final OrderLineItemRepository orderLineItemRepository;

    //reuses existing methods to retrieve and clear the user's cart
    private final ShoppingCartService shoppingCartService;

    //retrieves the user's shipping information from their profile
    private final ProfileService profileService;


    // pring gives the repositories and services what is needed
    //constructor stores them to be able to use their methods during checkout
    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService)
    {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }
}