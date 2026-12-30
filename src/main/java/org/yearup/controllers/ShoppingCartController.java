package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

import org.springframework.web.bind.annotation.*;

// convert this class to a REST controller
// only logged in users should have access to these actions
@RestController
@RequestMapping("/cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{
    // a shopping cart controller depends on the service layer
    private ShoppingCartService shoppingCartService;
    private UserService userService;

    //constructor :
    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
    }



    // each method in this controller requires a Principal object as a parameter
    @GetMapping
    public ShoppingCart getCart(Principal principal)
    {
        // get the currently logged in username
        String userName = principal.getName();
        // find database user by username
        User user = userService.getByUserName(userName);
        int userId = user.getId();

        // use the shoppingCartService to get all items in the cart and return the cart
        // Get and return the user's shopping cart
        return shoppingCartService.getByUserId(userId);
    }

    // add a POST method to add a product to the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be added)
    // return the updated cart with status 201 Created

    //adds a product to the logged-in user's cart
    @PostMapping("/products/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ShoppingCart addProduct(@PathVariable int productId, Principal principal)
    {
        // Find the logged-in user
        User user = userService.getByUserName(principal.getName());

        // Add the product and return the updated cart
        return shoppingCartService.addProduct(user.getId(), productId);
    }


    // add a PUT method to update an existing product in the cart - the url should be
    // https://localhost:8080/cart/products/15  (15 is the productId to be updated)
    // the BODY should be a ShoppingCartItem - quantity is the only value that will be updated; return the cart (200 OK)
    //updates the quantity of a product in the user's cart
    @PutMapping("/products/{productId}")
    public ShoppingCart updateQuantity(@PathVariable int productId,
                                       @RequestBody ShoppingCartItem item,
                                       Principal principal)
    {
        User user = userService.getByUserName(principal.getName());

        return shoppingCartService.updateQuantity(
                user.getId(), productId, item.getQuantity());
    }


    // add a DELETE method to clear all products from the current users cart
    // https://localhost:8080/cart  - return the (now empty) cart so the front end can refresh it (200 OK)
    //handles the DELETE request to clear the shopping cart
    @DeleteMapping
    public ShoppingCart clearCart(Principal principal)
    {
        //gets the username of the currently logged-in user
        String userName = principal.getName();

        //finds the user in the database using their username
        User user = userService.getByUserName(userName);

        //gets the user's ID so we know which cart to clear
        int userId = user.getId();

        //calls the service to remove all items and return the empty cart
        return shoppingCartService.clearCart(userId);
    }

}
