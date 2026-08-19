package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {

        SpringApplication.run(DemoApplication.class, args);

    }

    @Bean
    CommandLineRunner data(ProductRepository repository) {

        return args -> {

            if (repository.count() == 0) {

                // ELECTRONICS

                repository.save(
                    new Product(
                        "Laptop",
                        "Electronics",
                        55000
                    )
                );

                repository.save(
                    new Product(
                        "Headphones",
                        "Electronics",
                        1999
                    )
                );

                repository.save(
                    new Product(
                        "Smartphone",
                        "Electronics",
                        24999
                    )
                );


                // CLOTHING

                repository.save(
                    new Product(
                        "T-Shirt",
                        "Clothing",
                        999
                    )
                );

                repository.save(
                    new Product(
                        "Jeans",
                        "Clothing",
                        1499
                    )
                );

                repository.save(
                    new Product(
                        "Jacket",
                        "Clothing",
                        2499
                    )
                );


                // HOME & KITCHEN

                repository.save(
                    new Product(
                        "Coffee Maker",
                        "Home & Kitchen",
                        2999
                    )
                );

                repository.save(
                    new Product(
                        "Mixer Grinder",
                        "Home & Kitchen",
                        3499
                    )
                );

                repository.save(
                    new Product(
                        "Dinner Set",
                        "Home & Kitchen",
                        1999
                    )
                );


                // SPORTS

                repository.save(
                    new Product(
                        "Football",
                        "Sports",
                        799
                    )
                );

                repository.save(
                    new Product(
                        "Cricket Bat",
                        "Sports",
                        2499
                    )
                );

                repository.save(
                    new Product(
                        "Badminton Racket",
                        "Sports",
                        1299
                    )
                );
            }
        };
    }
}