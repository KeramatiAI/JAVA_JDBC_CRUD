package com.example;

import java.util.Date;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // دریافت ورودی از کاربر
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter name:");
        String user_name = scanner.nextLine();
        System.out.println("Enter family:");
        String user_family = scanner.nextLine();
        System.out.println("Enter username:");
        String user_username = scanner.nextLine();
        System.out.println("Enter password:");
        String user_password = scanner.nextLine();
        System.out.println("Enter email:");
        String user_email = scanner.nextLine();
        Date user_registrationDate = new Date(System.currentTimeMillis());

        // id به صورت خودکار توسط Sequence تولید می‌شود، بنابراین نیازی به تنظیم دستی نیست
        User user = new User(0, user_name, user_family, user_username, user_password, user_email, user_registrationDate);

        UserDAO userDAO = new UserDAO();
        try {
            userDAO.createUser(user);
        } finally {
            userDAO.closeConnection();
        }

        scanner.close();
    }
}