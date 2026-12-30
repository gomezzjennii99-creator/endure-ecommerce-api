package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.repository.ShoppingCartRepository;
import org.springframework.transaction.annotation.Transactional;

import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.Product;
import java.util.List;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    //method retrieves and builds the shopping cart for a specific user
    public ShoppingCart getByUserId(int userId) {

        //creates an empty shopping cart
        ShoppingCart cart = new ShoppingCart();

        //gets all the cart items that belong to this user
        List<CartItem> cartItems = shoppingCartRepository.findByUserId(userId);

        //for loop goes through each item in the user's cart to get its full product information
        for (CartItem cartItem : cartItems)
        {
            //gets the full product information using the ID
            Product product = productService.getById(cartItem.getProductId());

            //creates a shopping cart item
            ShoppingCartItem item = new ShoppingCartItem();

            //sets the product and quantity - both setters come from ShoppingCartItem.java
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());

            // Add the item to the shopping cart
            cart.add(item);

        }


        // Return the user's shopping cart
        return cart;
    }

    // add additional methods here:

    //method adds a product to the user's cart
    public ShoppingCart addProduct(int userId, int productId)
    {
        //makes sure the product exists
        productService.getById(productId);

        //checks if the product is already in the cart
        CartItem item = shoppingCartRepository
                .findByUserIdAndProductId(userId, productId);

        if (item == null)
        {
            //adds a new product with a quantity of 1
            item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(1);
        }
        else
        {
            //increases the existing quantity by 1
            item.setQuantity(item.getQuantity() + 1);
        }

        //saves changes to the database
        shoppingCartRepository.save(item);

        return getByUserId(userId);
    }

    //method updates the quantity of an existing cart item
    public ShoppingCart updateQuantity(int userId, int productId, int quantity)
    {
        //finds the product in the user's cart
        CartItem item = shoppingCartRepository
                .findByUserIdAndProductId(userId, productId);

        //returns 404 if the item is not in the cart
        if (item == null)
        {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }

        //makes sure the quantity is valid
        if (quantity < 1)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid quantity");
        }

        //updates and save the new quantity
        item.setQuantity(quantity);
        shoppingCartRepository.save(item);

        return getByUserId(userId);
    }

    //method removes all items from a specific user's shopping cart
    @Transactional
    public ShoppingCart clearCart(int userId)
    {
        //uses the user's ID to delete only their cart items from the database
        shoppingCartRepository.deleteByUserId(userId);

        //gets the updated cart, which should now be empty
        return getByUserId(userId);
    }


}
