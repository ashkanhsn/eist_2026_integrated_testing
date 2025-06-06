package de.tum.in.ase.eist.model;

import java.util.List;
import java.util.UUID;

public class Restaurant {
    private UUID id;
    private String name;
    private String address;
    private List<Customer> customers;
    private List<Chef> chefs;
    private List<Order> orders;
}
