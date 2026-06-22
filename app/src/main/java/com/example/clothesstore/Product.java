package com.example.clothesstore;

class Product {
    final int id;
    final String name;
    final String section;
    final String category;
    final String type;
    final int price;
    final String color;
    final String material;
    final boolean onSale;
    final int popularity;
    final String[] images;

    Product(int id, String name, String section, String category, String type, int price, String color, String material, boolean onSale, int popularity, String[] images) {
        this.id = id;
        this.name = name;
        this.section = section;
        this.category = category;
        this.type = type;
        this.price = price;
        this.color = color;
        this.material = material;
        this.onSale = onSale;
        this.popularity = popularity;
        this.images = images;
    }
}
