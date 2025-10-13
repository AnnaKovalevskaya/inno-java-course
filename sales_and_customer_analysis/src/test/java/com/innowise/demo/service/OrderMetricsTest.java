package com.innowise.demo.service;

import com.innowise.demo.model.Customer;
import com.innowise.demo.model.Order;
import com.innowise.demo.model.OrderItem;
import com.innowise.demo.model.OrderStatus;
import com.innowise.demo.model.Category;
import com.innowise.demo.service.OrderMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class OrderMetricsTest {

    private List<Order> orders;
    private Customer customer1;
    private Customer customer2;

    @BeforeEach
    public void setup() {
        customer1 = new Customer("c1", "Anna", "anna@gmail.com", LocalDateTime.now().minusYears(1), 30, "New York");
        customer2 = new Customer("c2", "Max", "max@gmail.com", LocalDateTime.now().minusYears(2), 40, "Los Angeles");

        OrderItem item1 = new OrderItem("Laptop", 1, 1000.0, Category.ELECTRONICS);
        OrderItem item2 = new OrderItem("T-Shirt", 3, 20.0, Category.CLOTHING);
        OrderItem item3 = new OrderItem("Book A", 2, 15.0, Category.BOOKS);

        Order order1 = new Order("o1", LocalDateTime.now().minusDays(10), customer1,
                Arrays.asList(item1, item2), OrderStatus.DELIVERED);

        Order order2 = new Order("o2", LocalDateTime.now().minusDays(5), customer1,
                Collections.singletonList(item3), OrderStatus.DELIVERED);

        Order order3 = new Order("o3", LocalDateTime.now().minusDays(3), customer2,
                Collections.singletonList(item2), OrderStatus.CANCELLED);

        Order order4 = new Order("o4", LocalDateTime.now().minusDays(2), customer1,
                Collections.singletonList(item1), OrderStatus.DELIVERED);
        Order order5 = new Order("o5", LocalDateTime.now().minusDays(1), customer1,
                Collections.singletonList(item1), OrderStatus.DELIVERED);
        Order order6 = new Order("o6", LocalDateTime.now(), customer1,
                Collections.singletonList(item1), OrderStatus.DELIVERED);
        Order order7 = new Order("o7", LocalDateTime.now(), customer1,
                Collections.singletonList(item1), OrderStatus.DELIVERED);
        Order order8 = new Order("o8", LocalDateTime.now(), customer1,
                Collections.singletonList(item1), OrderStatus.PROCESSING);

        orders = Arrays.asList(order1, order2, order3, order4, order5, order6, order7, order8);
    }

    @Test
    public void testUniqueCities() {
        OrderMetrics metrics = new OrderMetrics(orders);
        List<String> cities = metrics.uniqueCities();
        assertTrue(cities.contains("New York"));
        assertTrue(cities.contains("Los Angeles"));
        assertEquals(2, cities.size());
    }

    @Test
    public void testTotalIncomeCompletedOrders() {
        OrderMetrics metrics = new OrderMetrics(orders);
        double income = metrics.totalIncomeCompletedOrders();
        assertEquals(5090.0, income, 0.001);
    }

    @Test
    public void testMostPopularProduct() {
        OrderMetrics metrics = new OrderMetrics(orders);
        Optional<String> product = metrics.mostPopularProduct();
        assertTrue(product.isPresent());
        assertEquals("Laptop", product.get());
    }

    @Test
    public void testAverageCheckDeliveredOrders() {
        OrderMetrics metrics = new OrderMetrics(orders);
        double avgCheck = metrics.averageCheckDeliveredOrders();
        assertEquals(848.333, avgCheck, 0.001);
    }

    @Test
    public void testCustomersWithMoreThanFiveOrders() {
        OrderMetrics metrics = new OrderMetrics(orders);
        List<Customer> customers = metrics.customersWithMoreThanFiveOrders();
        assertEquals(1, customers.size());
        assertEquals(customer1, customers.get(0));
    }
}
