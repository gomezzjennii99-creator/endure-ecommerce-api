package org.yearup.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.yearup.models.Order;
import org.yearup.models.User;
import org.yearup.service.OrderService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/orders")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class OrderController
{
    private final OrderService orderService;
    private final UserService userService;

    //spring provides the services so we can use their methods
    public OrderController(OrderService orderService,
                           UserService userService)
    {
        this.orderService = orderService;
        this.userService = userService;
    }

    //POST creates a new order and returns 201 when successful
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(Principal principal)
    {
        //uses the logged-in username to find the user
        User user = userService.getByUserName(principal.getName());

        //passes the user's ID to the service to complete checkout
        return orderService.checkout(user.getId());
    }
}