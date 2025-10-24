// Donor.java
package com.example.nosql1;

public class Donor {
    private String userId;
    private String name;
    private String address;
    private double distance;

    public Donor(String userId, String name, String address, double distance) {
        this.userId = userId;
        this.name = name;
        this.address = address;
        this.distance = distance;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public double getDistance() {
        return distance;
    }
}
