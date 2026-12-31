# ENDURE | Endurance Sports Gear

**Built for the Long Run.**

## Project Overview

ENDURE is an e-commerce application designed for endurance athletes. Customers can browse and purchase products for running, cycling, swimming, and triathlon training.

This project was developed as my third capstone for the Year Up United Software Development pathway. The application builds upon an existing e-commerce starter project using Java, Spring Boot, and MySQL.

My goal was to create a functional online store while improving my understanding of REST APIs, database relationships, authentication, unit testing, and backend development.

## Technologies Used

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- MySQL
- Maven
- JWT Authentication
- JUnit 5
- Mockito
- HTML, CSS, and JavaScript
- IntelliJ IDEA
- Insomnia
- Git and GitHub

## Application Features

### Authentication and Authorization

- User registration and login
- JWT-based authentication
- Role-based access for customers and administrators
- Secure logout
- Protected API endpoints

### Category Management

- View all categories
- View a category by ID
- View products within a category
- Create, update, and delete categories
- Restrict category modifications to administrators

### Product Management

- Browse available products
- Search and filter products by category, price, and subcategory
- Retrieve individual products
- Manage product information and inventory

### Shopping Cart

- Add products to a shopping cart
- Increase product quantities
- Update existing product quantities
- View saved shopping cart items
- Clear the shopping cart
- Store shopping cart information in the database

### User Profile

- View personal profile information
- Update contact and shipping information
- Save profile changes in the database

### Checkout

- Convert a shopping cart into an order
- Retrieve shipping information from the user's profile
- Save orders and individual order line items
- Prevent checkout when the cart is empty
- Clear the shopping cart after successful checkout

## Store Customization

I customized the original storefront to create ENDURE, an online store focused on endurance sports.

The store includes four main categories:

- Running
- Cycling
- Swimming
- Triathlon Accessories

I also added custom products, product images, updated branding, and a black, white, and lime green color scheme.

## Bug Fixes

### Bug 1: Product Search and Filtering

I corrected the product filtering logic to ensure that products are returned based on the selected search criteria.

I created unit tests to verify:

- Minimum price filtering
- Maximum price filtering
- Subcategory filtering
- Multiple filters applied together

### Bug 2: Product Update

The original product update method did not update the stock quantity.

I fixed this issue by adding:

```java
existing.setStock(product.getStock());
```

This allows changes to product inventory to be saved correctly.

### Additional Bug Fixes

- Corrected the logout functionality to remove the previous authorization token.
- Fixed product prices being cut off on the storefront.
- Corrected missing product images.
- Fixed image paths in the shopping cart.
- Improved error handling for nonexistent categories.

## Application Screenshots

### Homepage

The homepage displays the ENDURE product catalog and available shopping categories.

![Homepage](screenshots/homepage.png)

### Category Filtering

Customers can filter products based on their selected sport and other search criteria.

![Category Filtering](screenshots/category-filter.png)

### Shopping Cart

Customers can view their selected products, quantities, and prices before checking out.

![Shopping Cart](screenshots/shopping-cart.png)

### User Profile

Customers can view and update their personal and shipping information.

![User Profile](screenshots/profile.png)

### Successful Checkout

After an order is successfully placed, the shopping cart is cleared.

![Successful Checkout](screenshots/checkout.png)

## Interesting Piece of Code

One of the most interesting parts of this project was implementing the checkout functionality in `OrderService.java`.

```java
@Transactional
public Order checkout(int userId)
{
    ShoppingCart cart = shoppingCartService.getByUserId(userId);

    if (cart.getItems().isEmpty())
    {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Shopping cart is empty");
    }

    Profile profile = profileService.getByUserId(userId);

    Order order = new Order();
    order.setUserId(userId);
    order.setDate(LocalDateTime.now());
    order.setAddress(profile.getAddress());
    order.setCity(profile.getCity());
    order.setState(profile.getState());
    order.setZip(profile.getZip());

    Order savedOrder = orderRepository.save(order);

    for (ShoppingCartItem item : cart.getItems().values())
    {
        OrderLineItem lineItem = new OrderLineItem();

        lineItem.setOrderId(savedOrder.getOrderId());
        lineItem.setProductId(item.getProductId());
        lineItem.setSalesPrice(item.getProduct().getPrice());
        lineItem.setQuantity(item.getQuantity());
        lineItem.setDiscount(item.getDiscountPercent());

        orderLineItemRepository.save(lineItem);
    }

    shoppingCartService.clearCart(userId);

    return savedOrder;
}
```

I chose this piece of code because it helped me understand how different parts of an application work together.

The checkout method retrieves the user's shopping cart, validates that it contains products, retrieves shipping information, and creates an order.

After saving the order, a loop creates an individual order line item for every product in the cart. Each line item is connected to the same order ID.

Once the order and its products are saved, the shopping cart is cleared.

The `@Transactional` annotation is important because it allows the database operations to be treated as one transaction. If an operation fails with a runtime exception, the database changes can be rolled back instead of leaving an incomplete order.

This feature helped me better understand dependency injection, database relationships, transactions, and how to reuse existing services.

## Application Architecture

The application follows a layered architecture:

- Controller: Receives HTTP requests and returns responses.
- Service: Contains the application's business logic.
- Repository: Communicates with the database.
- Model: Represents application data and database entities.
- Database: Stores users, products, categories, shopping carts, profiles, and orders.

Separating these responsibilities makes the application easier to maintain, test, and debug.

## API Endpoints

### Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /categories | Get all categories |
| GET | /categories/{id} | Get a category by ID |
| GET | /categories/{id}/products | Get products by category |
| POST | /categories | Create a category (Admin) |
| PUT | /categories/{id} | Update a category (Admin) |
| DELETE | /categories/{id} | Delete a category (Admin) |

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /products | Search and filter products |
| GET | /products/{id} | Get a product by ID |
| POST | /products | Create a product (Admin) |
| PUT | /products/{id} | Update a product (Admin) |
| DELETE | /products/{id} | Delete a product (Admin) |

### Shopping Cart

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /cart | View shopping cart |
| POST | /cart/products/{id} | Add a product |
| PUT | /cart/products/{id} | Update product quantity |
| DELETE | /cart | Clear shopping cart |

### User Profile and Checkout

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /profile | View user profile |
| PUT | /profile | Update user profile |
| POST | /orders | Create an order |

## Testing and Quality Assurance

Throughout development, I used Insomnia, MySQL Workbench, and the frontend website to test application functionality.

### Unit Testing

I used JUnit and Mockito to test the product filtering logic independently from the database.

### Manual Testing

I tested:

- Category CRUD operations
- Product filtering
- Administrator permissions
- Shopping cart functionality
- User profile functionality
- Successful checkout
- Empty shopping cart validation
- Unauthorized access after logout
- Order and order line item persistence

I also used SQL queries in MySQL Workbench to verify that orders and their corresponding line items were saved correctly.

## How to Run the Application

### Prerequisites

- Java JDK compatible with the project's pom.xml
- IntelliJ IDEA
- MySQL Server
- MySQL Workbench
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/gomezzjennii99-creator/endure-ecommerce-api.git
```

### 2. Set Up the Database

Open MySQL Workbench and execute:

`database/create_database_easyshop.sql`

This creates the database and loads the sample data, including the ENDURE categories and products.

Note: Running the database creation script may reset existing EasyShop data.

### 3. Configure the Database Connection

Set the following environment variables in the IntelliJ run configuration:

- `DB_NAME=easyshop`
- `DB_USERNAME=your_mysql_username`
- `DB_PASSWORD=your_mysql_password`

### 4. Run the Backend

Open the project in IntelliJ IDEA and run:

`ECommerceApplication.java`

The API runs at:

`http://localhost:8080`

### 5. Run the Frontend

Open `frontend/index.html` in your browser through IntelliJ while the backend is running.

### Demo Accounts

| Username | Password | Role |
|----------|----------|------|
| user | password | Customer |
| admin | password | Administrator |

These accounts are intended for local demonstration purposes only.

## Project Management

I used a GitHub Project board to organize user stories, track progress, and manage development tasks.

I also used Git commits throughout the project to document individual features, bug fixes, testing, and improvements.

## Future Improvements

In future versions, I would like to implement the following features in order of priority:

1. Inventory validation and automatic stock updates during checkout.
2. Customer order history and order tracking.
3. Secure payment processing.
4. Product reviews and ratings.
5. Product wishlists.

These features would require additional API endpoints, business logic, database changes, and frontend updates.

## What I Learned

This project helped me develop a stronger understanding of:

- Building REST APIs with Spring Boot
- Implementing CRUD operations
- Working with relational databases
- Understanding HTTP status codes
- Authentication and authorization
- Dependency injection
- Unit testing with JUnit and Mockito
- Debugging backend and frontend issues
- Managing a project with Git and GitHub

One of my biggest takeaways was learning how to break a large project into smaller tasks, test each feature, and understand why the code works rather than simply getting it to work.

## Author

Jennifer Gomez

Year Up United | Software Development

Capstone 3 - E-Commerce API