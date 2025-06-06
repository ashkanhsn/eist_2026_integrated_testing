package de.tum.in.ase.eist.model;

import java.util.List;
import java.util.UUID;

public class Chef {
    private UUID id;
    private String name;
    private Restaurant restaurant;
    private List<Order> orders;
}
