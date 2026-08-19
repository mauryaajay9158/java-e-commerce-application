package com.example.demo;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public HomeController(
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }


    // =====================================================
    // HOME PAGE
    // =====================================================

    @GetMapping("/")
    public String home(
            Model model,
            HttpSession session) {

        model.addAttribute(
                "products",
                productRepository.findAll()
        );

        model.addAttribute(
                "username",
                session.getAttribute("username")
        );

        return "home";
    }


    // =====================================================
    // CATEGORY PAGE
    // =====================================================

    @GetMapping("/category/{category}")
    public String category(
            @PathVariable String category,
            Model model,
            HttpSession session) {

        String actualCategory;

        if (category.equalsIgnoreCase("electronics")) {

            actualCategory = "Electronics";

        } else if (category.equalsIgnoreCase("clothing")) {

            actualCategory = "Clothing";

        } else if (category.equalsIgnoreCase("home-kitchen")) {

            actualCategory = "Home & Kitchen";

        } else if (category.equalsIgnoreCase("sports")) {

            actualCategory = "Sports";

        } else {

            return "redirect:/";
        }


        List<Product> products =
                productRepository.findAll()
                        .stream()
                        .filter(p ->
                                p.getCategory()
                                 .equalsIgnoreCase(actualCategory))
                        .toList();


        model.addAttribute(
                "products",
                products
        );

        model.addAttribute(
                "category",
                actualCategory
        );

        model.addAttribute(
                "username",
                session.getAttribute("username")
        );

        return "category";
    }


    // =====================================================
    // PRODUCT DETAILS
    // =====================================================

    @GetMapping("/product/{id}")
    public String product(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        Product product =
                productRepository
                        .findById(id)
                        .orElseThrow();

        model.addAttribute(
                "product",
                product
        );

        model.addAttribute(
                "username",
                session.getAttribute("username")
        );

        return "product";
    }


    // =====================================================
    // REGISTER PAGE
    // =====================================================

    @GetMapping("/register")
    public String registerPage() {

        return "register";
    }


    // =====================================================
    // REGISTER
    // =====================================================

    @PostMapping("/register")
    public String register(
            User user,
            Model model) {

        Optional<User> existing =
                userRepository.findByUsername(
                        user.getUsername()
                );

        if (existing.isPresent()) {

            model.addAttribute(
                    "error",
                    "Username already exists"
            );

            return "register";
        }

        userRepository.save(user);

        return "redirect:/login";
    }


    // =====================================================
    // LOGIN PAGE
    // =====================================================

    @GetMapping("/login")
    public String loginPage() {

        return "login";
    }


    // =====================================================
    // LOGIN
    // =====================================================

    @PostMapping("/login")
    public String login(
            String username,
            String password,
            HttpSession session,
            Model model) {

        Optional<User> user =
                userRepository.findByUsername(username);

        if (user.isPresent()
                && user.get()
                        .getPassword()
                        .equals(password)) {

            session.setAttribute(
                    "username",
                    username
            );

            session.setAttribute(
                    "cart",
                    new ArrayList<Long>()
            );

            return "redirect:/";
        }

        model.addAttribute(
                "error",
                "Invalid username or password"
        );

        return "login";
    }


    // =====================================================
    // ADD TO CART
    // =====================================================

    @PostMapping("/cart/add/{id}")
    public String addToCart(
            @PathVariable Long id,
            HttpSession session) {

        getCart(session).add(id);

        return "redirect:/cart";
    }


    // =====================================================
    // CART PAGE
    // =====================================================
@GetMapping("/cart")
public String cart(
        HttpSession session,
        Model model) {

    List<Long> ids = getCart(session);

    List<Product> cart =
            ids.stream()
                    .map(productRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();

    double total =
            cart.stream()
                    .mapToDouble(Product::getPrice)
                    .sum();

    model.addAttribute("cart", cart);

    model.addAttribute("total", total);

    model.addAttribute(
            "username",
            session.getAttribute("username")
    );

    return "cart";
}

    // =====================================================
    // REMOVE FROM CART
    // =====================================================

    @PostMapping("/cart/remove/{id}")
    public String removeFromCart(
            @PathVariable Long id,
            HttpSession session) {

        getCart(session).remove(id);

        return "redirect:/cart";
    }


    // =====================================================
    // BUY NOW
    // =====================================================

// BUY ALL ITEMS IN CART
// BUY ALL ITEMS IN CART
@GetMapping("/buy-cart")
public String buyCart(
        HttpSession session,
        Model model) {

    String username =
            (String) session.getAttribute("username");

    // User must login
    if (username == null) {
        return "redirect:/login";
    }

    // Get cart items
    List<Long> ids = getCart(session);

    List<Product> cart =
            ids.stream()
                    .map(productRepository::findById)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .toList();

    // If cart is empty
    if (cart.isEmpty()) {

        return "redirect:/cart";
    }

    // Save each product as an order
    for (Product product : cart) {

        Order order =
                new Order(
                        username,
                        product.getName(),
                        product.getPrice()
                );

        orderRepository.save(order);
    }

    // Calculate total
    double total =
            cart.stream()
                    .mapToDouble(Product::getPrice)
                    .sum();

    // Keep ordered products for displaying
    model.addAttribute(
            "orderedItems",
            cart
    );

    model.addAttribute(
            "orderedTotal",
            total
    );

    model.addAttribute(
            "orderSuccess",
            true
    );

    // Empty cart
    session.setAttribute(
            "cart",
            new ArrayList<Long>()
    );

    model.addAttribute(
            "cart",
            new ArrayList<Product>()
    );

    model.addAttribute(
            "total",
            0
    );

    model.addAttribute(
            "username",
            username
    );

    return "cart";
}
    // =====================================================
    // ORDERS
    // =====================================================

    @GetMapping("/orders")
    public String orders(
            HttpSession session,
            Model model) {

        String username =
                (String) session.getAttribute("username");

        if (username == null) {

            return "redirect:/login";
        }

        model.addAttribute(
                "orders",
                orderRepository
                        .findByUsername(username)
        );

        model.addAttribute(
                "username",
                username
        );

        return "orders";
    }


    // =====================================================
    // LOGOUT
    // =====================================================

    @GetMapping("/logout")
    public String logout(
            HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }


    // =====================================================
    // CART HELPER
    // =====================================================

    @SuppressWarnings("unchecked")
    private List<Long> getCart(
            HttpSession session) {

        List<Long> cart =
                (List<Long>)
                        session.getAttribute("cart");

        if (cart == null) {

            cart = new ArrayList<>();

            session.setAttribute(
                    "cart",
                    cart
            );
        }

        return cart;
    }
}