package com.example.nosql1;

public class Users {
    String name;
    String address;
    String phno;
    String pincode;

    public Users() {
        // Default constructor required for calls to DataSnapshot.getValue(Users.class)
    }


    public Users(String name, String address, String phno, String pincode) {
        this.name = name;
        this.address = address;
        this.phno = phno;
        this.pincode = pincode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhno() {
        return phno;
    }

    public void setPhno(String phno) {
        this.phno = phno;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }
}

