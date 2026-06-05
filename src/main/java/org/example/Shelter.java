package org.example;

public class Shelter {

    private final String name;
    private final String address;
    private final int capacity;
    private final String status;

    public Shelter(String name, String address, int capacity, String status) {
        this.name = name;
        this.address = address;
        this.capacity = capacity;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getStatus() {
        return status;
    }
}