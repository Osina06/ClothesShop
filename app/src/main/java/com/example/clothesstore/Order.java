package com.example.clothesstore;

class Order {
    final int number;
    final String date;
    final String items;
    final int total;
    final String address;
    final String payment;

    Order(int number, String date, String items, int total, String address, String payment) {
        this.number = number;
        this.date = date;
        this.items = items;
        this.total = total;
        this.address = address;
        this.payment = payment;
    }
}
