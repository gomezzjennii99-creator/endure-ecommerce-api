package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import org.yearup.models.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;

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


    //spring gives the repositories and services what is needed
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

    //if checkout fails, undo the database changes
    @Transactional
    public Order checkout(int userId)
    {
        //gets the shopping cart that belongs to this user
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        //prevent checkout if the cart has no products
        if (cart.getItems().isEmpty())
        {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Shopping cart is empty");
        }

        //get the user's profile for their shipping information
        Profile profile = profileService.getByUserId(userId);

        //creates an order using the user's ID and shipping information
        Order order = new Order();
        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());

        //saves the order so MySQL generates an order ID
        Order savedOrder = orderRepository.save(order);

        //values() gives all the items stored in the cart's map
        for (ShoppingCartItem item : cart.getItems().values())
        {
            OrderLineItem lineItem = new OrderLineItem();

            //connects each purchased product to the same order
            lineItem.setOrderId(savedOrder.getOrderId());

            //copies the product's information from the cart
            lineItem.setProductId(item.getProductId());
            lineItem.setSalesPrice(item.getProduct().getPrice());
            lineItem.setQuantity(item.getQuantity());
            lineItem.setDiscount(item.getDiscountPercent());

            //saves each purchased product in the database
            orderLineItemRepository.save(lineItem);
        }

        //clear the cart after saving the order and its products
        shoppingCartService.clearCart(userId);

        return savedOrder;
    }

}