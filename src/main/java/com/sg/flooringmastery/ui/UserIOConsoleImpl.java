package com.sg.flooringmastery.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class UserIOConsoleImpl implements UserIO{

    private final Scanner scan = new Scanner(System.in);

    @Override
    public void print(String message) {
        System.out.println(message);
    }

    @Override
    public String readString(String prompt) {
        System.out.println(prompt);
        return scan.nextLine();
    }

    @Override
    public BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.println(prompt);
            try {
                return new BigDecimal(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter a number.");
            }
        }
    }

    @Override
    public LocalDate readLocalDate(String prompt) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        while (true) {
            System.out.println(prompt);
            try {
                return LocalDate.parse(scan.nextLine().trim(), format);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date, please use MM/DD/YYYY format.");
            }
        }
    }


    @Override
    public int readInt(String prompt) {
        while (true) {
            System.out.println(prompt);
            try {
                return Integer.parseInt(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input, please enter a whole number.");
            }
        }
    }

    @Override
    public int readInt(String prompt, int min, int max) {
        int num;
        while (true) {
            num = readInt(prompt);
            if (num >= min && num <= max) {
                return num;
            }
            System.out.println("Please enter a number between " + min + " and " + max + ".");
        }
    }




















}
