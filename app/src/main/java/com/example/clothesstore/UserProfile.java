package com.example.clothesstore;

class UserProfile {
    final String name;
    final String phone;
    final String email;
    final String gender;
    final String birthday;
    final String city;

    UserProfile(String name, String phone, String email, String gender, String birthday, String city) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.birthday = birthday;
        this.city = city;
    }
}
