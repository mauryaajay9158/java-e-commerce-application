I developed a simple Online Store or E-Commerce web application using Java Spring Boot. The main purpose of this application is to allow users to register, login, browse products by category, view product details, add products in cart, and place an order.

For the backend, I used Spring Boot with Spring MVC and Spring Data JPA. I used Thymeleaf for the frontend and H2 as a file-based database. The database stores user details, products and orders.

I implemented the application using controller, repository and entity structure. The controller handles the HTTP requests, repository communicates with the database using JPA, and entity classes represents the database tables.

For the cart, I used HTTP session to temporarily store the product IDs. When user clicks on Buy Now, the application gets the products from cart, saves them as orders in H2 database, calculates the total amount, clears the cart and shows order success message.

I also implemented category-wise product filtering, login and registration, product details, cart management and order storage. The application runs on embedded Tomcat server which is provided by Spring Boot.
