package com.Synergy.synergy.config;

import com.Synergy.synergy.entity.*;
import com.Synergy.synergy.entity.enums.*;
import com.Synergy.synergy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InvoiceRepository invoiceRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("sharanbir@gmail.com").isPresent()) {
            return;
        }

        Random rand = new Random(42);

        User user = User.builder()
                .email("sharanbir@gmail.com")
                .password(passwordEncoder.encode("Password"))
                .role(Role.USER)
                .isActive(true)
                .emailVerified(true)
                .provider(AuthProvider.LOCAL)
                .build();
        user = userRepository.save(user);

        String[] categoryNames = {"Electronics", "Clothing", "Home & Kitchen", "Books", "Sports", "Beauty"};
        List<Category> categories = new ArrayList<>();
        for (String name : categoryNames) {
            categories.add(categoryRepository.existsByName(name)
                    ? categoryRepository.findByName(name).get()
                    : categoryRepository.save(Category.builder().name(name).build()));
        }

        String[][] customerData = {
            {"Aarav", "Sharma", "aarav.s@email.com", "9812345670", "12 MG Road", "Mumbai", "India"},
            {"Priya", "Verma", "priya.v@email.com", "9823456781", "45 Green Park", "Delhi", "India"},
            {"Rohan", "Patel", "rohan.p@email.com", "9834567892", "78 Lake View", "Bangalore", "India"},
            {"Neha", "Singh", "neha.s@email.com", "9845678903", "23 Park Street", "Kolkata", "India"},
            {"Arjun", "Reddy", "arjun.r@email.com", "9856789014", "56 Jubilee Hills", "Hyderabad", "India"},
            {"Kavita", "Joshi", "kavita.j@email.com", "9867890125", "89 FC Road", "Pune", "India"},
            {"Vikram", "Malhotra", "vikram.m@email.com", "9878901236", "34 Civil Lines", "Jaipur", "India"},
            {"Ananya", "Gupta", "ananya.g@email.com", "9889012347", "67 Hazratganj", "Lucknow", "India"},
            {"Ishaan", "Nair", "ishaan.n@email.com", "9890123458", "90 Marine Drive", "Kochi", "India"},
            {"Deepika", "Kaur", "deepika.k@email.com", "9901234569", "21 Sector 17", "Chandigarh", "India"},
        };

        List<Customer> customers = new ArrayList<>();
        for (String[] d : customerData) {
            customers.add(customerRepository.save(Customer.builder()
                    .firstName(d[0]).lastName(d[1]).email(d[2]).phoneNumber(d[3])
                    .address(d[4]).city(d[5]).country(d[6])
                    .gender(d[0].endsWith("a") ? Gender.FEMALE : Gender.MALE)
                    .dob(LocalDate.of(1985 + rand.nextInt(20), 1 + rand.nextInt(12), 1 + rand.nextInt(28)))
                    .isActive(true).user(user).build()));
        }

        int[] catIdx = {0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5};
        String[][] productData = {
            {"Wireless Headphones", "Noise-cancelling Bluetooth headphones", "2499", "50"},
            {"Cotton T-Shirt", "Premium cotton round-neck t-shirt", "799", "100"},
            {"Non-Stick Pan Set", "Set of 3 non-stick frying pans", "1899", "30"},
            {"Programming Book", "Learn Java Spring Boot", "1299", "40"},
            {"Yoga Mat", "Extra thick eco-friendly yoga mat", "999", "60"},
            {"Face Moisturizer", "Vitamin C face cream 50ml", "549", "80"},
            {"Smart Watch", "Fitness tracker with heart rate monitor", "3999", "35"},
            {"Denim Jacket", "Classic blue denim jacket", "2999", "25"},
            {"Coffee Maker", "12-cup programmable coffee maker", "4499", "20"},
            {"Fiction Novel", "Bestselling mystery novel", "599", "90"},
            {"Dumbbell Set", "Adjustable 20kg pair dumbbells", "3499", "15"},
            {"Hair Dryer", "2000W professional hair dryer", "1599", "45"},
        };

        List<Product> products = new ArrayList<>();
        for (int i = 0; i < productData.length; i++) {
            String[] d = productData[i];
            products.add(productRepository.save(Product.builder()
                    .name(d[0]).description(d[1]).price(new BigDecimal(d[2]))
                    .quantity(Integer.parseInt(d[3]))
                    .category(categories.get(catIdx[i]))
                    .user(user).build()));
        }

        long[] daysAgo = {45, 42, 38, 35, 30, 27, 25, 22, 18, 14, 12, 9, 5, 3, 2, 1};
        for (int i = 0; i < 16; i++) {
            LocalDateTime orderDate = LocalDateTime.now().minusDays(daysAgo[i]).withHour(10).withMinute(30);
            Customer customer = customers.get(i % customers.size());
            int itemCount = 1 + rand.nextInt(2);
            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal totalPrice = BigDecimal.ZERO;

            for (int j = 0; j < itemCount; j++) {
                Product p = products.get(rand.nextInt(products.size()));
                int qty = 1 + rand.nextInt(3);
                BigDecimal subTotal = p.getPrice().multiply(BigDecimal.valueOf(qty));
                totalPrice = totalPrice.add(subTotal);
                p.setQuantity(p.getQuantity() - qty);
                productRepository.save(p);
                orderItems.add(OrderItem.builder()
                        .product(p).quantity(qty).price(p.getPrice()).subTotal(subTotal).build());
            }

            LocalDateTime deliveryDate = orderDate.plusDays(7 + rand.nextInt(5));

            Order order = Order.builder()
                    .orderId("#ORD" + (100001 + i))
                    .customer(customer).user(user)
                    .totalPrice(totalPrice)
                    .deliveryAddress(customer.getAddress() + ", " + customer.getCity() + ", " + customer.getCountry())
                    .status(OrderStatus.DELIVERED)
                    .deliveryDate(deliveryDate)
                    .paymentStatus(PaymentStatus.PAID)
                    .paymentDueDate(deliveryDate.plusDays(7))
                    .build();
            order.setCreatedAt(orderDate);
            order.setOrderItems(new ArrayList<>());
            order.setStatusHistory(new ArrayList<>());

            orderItems.forEach(item -> item.setOrder(order));
            order.getOrderItems().addAll(orderItems);

            order.getStatusHistory().add(OrderStatusHistory.builder().order(order).status(OrderStatus.PLACED).build());
            order.getStatusHistory().add(OrderStatusHistory.builder().order(order).status(OrderStatus.PROCESSING).build());
            order.getStatusHistory().add(OrderStatusHistory.builder().order(order).status(OrderStatus.SHIPPED).build());
            order.getStatusHistory().add(OrderStatusHistory.builder().order(order).status(OrderStatus.DELIVERED).build());

            Order savedOrder = orderRepository.save(order);

            invoiceRepository.save(Invoice.builder()
                    .order(savedOrder)
                    .invoiceNumber("#INV" + (200001 + i))
                    .invoiceDate(deliveryDate)
                    .totalAmount(totalPrice)
                    .pdfPath("")
                    .build());
        }
    }
}
