/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ameer
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private final Scanner scanner = new Scanner(System.in);
    private final DatabaseManager dbManager = new DatabaseManager();

    private UserService userService;
    private StoreService storeService;
    private ShoppingTripService tripService;
    private PurchasedItemService itemService;
    private Address addressDao;

    public static void main(String[] args) {
        new Main().start();
    }

    public void start() {
        try (Connection conn = dbManager.getConnection()) {

            userService = new UserService(conn);
            storeService = new StoreService(conn);
            tripService = new ShoppingTripService(conn);
            itemService = new PurchasedItemService(conn);
            addressDao = new Address(conn);

            boolean running = true;
            while (running) {
                System.out.println("\n=== Family Shopping Record System ===");
                System.out.println("1. Manage users");
                System.out.println("2. Manage stores");
                System.out.println("3. Record shopping trip");
                System.out.println("4. Record purchased items");
                System.out.println("5. Reports");
                System.out.println("6. Update category name");
                System.out.println("7. Delete category");
                System.out.println("8. Delete Purchased Item by Name");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine();

                switch (choice) {
                    case "1" ->
                        handleUserMenu();
                    case "2" ->
                        handleStoreMenu();
                    case "3" ->
                        handleAddTrip();
                    case "4" ->
                        handleAddItem();
                    case "5" ->
                        handleReports();
                    case "6" ->
                        handleUpdateCategory();
                    case "7" ->
                        handleDeleteCategory();
                    case "8" ->
                        handleDeleteItemByName();
                    case "0" ->
                        running = false;
                    default ->
                        System.out.println("Invalid option. Try again.");
                }
            }

            System.out.println("Goodbye!");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private void handleUserMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- User Menu ---");
            System.out.println("1. Add user");
            System.out.println("2. Find user by first name");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> {
                    System.out.print("First name: ");
                    String first = scanner.nextLine();
                    System.out.print("Last name: ");
                    String last = scanner.nextLine();
                    userService.insertUser(first, last);
                    System.out.println("User added.");
                }
                case "2" -> {
                    System.out.print("First name to search: ");
                    String first = scanner.nextLine();
                    userService.printUsersByFirstName(first);
                }
                case "0" ->
                    back = true;
                default ->
                    System.out.println("Invalid option.");
            }
        }
    }

    private void handleStoreMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Store Menu ---");
            System.out.println("1. Add store and Address");
            System.out.println("2. Get total spent by store name");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> {
                    System.out.print("Store name: ");
                    String name = scanner.nextLine();

                    System.out.print("Street: ");
                    String street = scanner.nextLine();
                    System.out.print("City: ");
                    String city = scanner.nextLine();
                    System.out.print("State (2 letters): ");
                    String state = scanner.nextLine();
                    System.out.print("ZIP: ");
                    String zip = scanner.nextLine();

                    int addressId = addressDao.insertAddress(new Address(street, city, state, zip));

                    if (addressId == -1) {
                        System.out.println("Address NOT added. Store not created.");
                        break;
                    }

                    boolean ok = storeService.insertStore(name, addressId);
                    System.out.println(ok ? "Store + address added." : "Store NOT added.");
                }

                case "2" -> {
                    System.out.print("Store name: ");
                    String name = scanner.nextLine();
                    double total = storeService.getTotalSpentByStoreName(name);
                    System.out.println("Total spent at " + name + " = " + total);
                }
                case "0" ->
                    back = true;
                default ->
                    System.out.println("Invalid option.");
            }
        }
    }

    private void handleAddTrip() {
        System.out.println("\n--- Record Shopping Trip ---");
        System.out.print("User ID: ");
        int userId = Integer.parseInt(scanner.nextLine());

        System.out.print("Date (YYYY-MM-DD): ");
        Date date = Date.valueOf(scanner.nextLine());

        int newTripId = tripService.insertShoppingTrip(userId, date);
        System.out.println("Shopping trip recorded. Trip ID = " + newTripId);
    }

    private void handleAddItem() {
        System.out.println("\n--- Record Purchased Item ---");
        System.out.print("Trip ID: ");
        int tripId = Integer.parseInt(scanner.nextLine());

        System.out.print("Store ID: ");
        int storeId = Integer.parseInt(scanner.nextLine());

        System.out.print("Item name: ");
        String name = scanner.nextLine();

        System.out.print("Quantity: ");
        int quantity = Integer.parseInt(scanner.nextLine());

        System.out.print("Total price: ");
        double totalPrice = Double.parseDouble(scanner.nextLine());

        System.out.print("Category: ");
        String category = scanner.nextLine();

        itemService.insertPurchaseItem(tripId, storeId, name, totalPrice, quantity, category);
        System.out.println("Item recorded.");
    }

    private void handleReports() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Items bought by user on date");
            System.out.println("2. Total spent by user on date");
            System.out.println("3. Total family spending at a store");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> {
                    System.out.print("User ID: ");
                    int userId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Date (YYYY-MM-DD): ");
                    Date date = Date.valueOf(scanner.nextLine());

                    List<String> lines = itemService.getItemsByUserAndDate(userId, date);
                    if (lines.isEmpty()) {
                        System.out.println("No items found.");
                    } else {
                        lines.forEach(System.out::println);
                    }
                }
                case "2" -> {
                    System.out.print("User ID: ");
                    int userId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Date (YYYY-MM-DD): ");
                    Date date = Date.valueOf(scanner.nextLine());

                    double total = itemService.getTotalSpentByUserAndDate(userId, date);
                    System.out.println("Total spent = " + total);
                }
                case "3" -> {
                    System.out.print("Store name: ");
                    String name = scanner.nextLine();
                    double total = storeService.getTotalSpentByStoreName(name);
                    System.out.println("Total family spending at " + name + " = " + total);
                }
                case "0" ->
                    back = true;
                default ->
                    System.out.println("Invalid option.");
            }
        }
    }

    private void handleUpdateCategory() {
    System.out.print("Old category name: ");
    String oldName = scanner.nextLine();

    System.out.print("New category name: ");
    String newName = scanner.nextLine();

    int rows = itemService.updateCategory(oldName, newName);

    System.out.println(rows > 0
            ? "Category updated for " + rows + " item(s)."
            : "No items found with that category.");
}


   private void handleDeleteCategory() {
    System.out.print("Category name to delete: ");
    String categoryName = scanner.nextLine();

    int rows = itemService.deleteCategory(categoryName);

    System.out.println(rows > 0
            ? "Category deleted (set to NULL) for " + rows + " item(s)."
            : "No items found with that category.");
}
   private void handleDeleteItemByName() {
    System.out.print("Item name to delete: ");
    String itemName = scanner.nextLine();

    int rows = itemService.deleteItemByName(itemName);

    System.out.println(rows > 0
            ? rows + " item(s) deleted."
            : "No items found with that name.");
}


}
