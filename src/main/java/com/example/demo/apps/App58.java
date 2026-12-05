package com.example.demo.apps;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class App58 {
    static void main() {
        List<Order> orders = List.of(
                new Order("Alex", 100),
                new Order("Alex", 200),
                new Order("Ann", 300),
                new Order("Ann", 400)
        );

        Map<String, Integer> totalByName = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::name,
                        Collectors.summingInt(Order::amount)
                ));

        IO.println(totalByName);

        Map<String, Integer> totalByName2 = orders.stream()
                .collect(Collectors.toMap(
                        Order::name,
                        Order::amount,
                        Integer::sum
                ));

        IO.println(totalByName2);
    }

    record Order(String name, int amount) {}
}
