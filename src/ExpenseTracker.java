import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ExpenseTracker {
    private static final String FILE_NAME = "expenses.txt";
    private static List<Expense> expenses = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadExpenses();
        while (true) {
            System.out.println("\n📌 Expense Tracker Menu:");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Show Total");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline left-over
            switch (choice) {
                case 1 -> addExpense();
                case 2 -> viewExpenses();
                case 3 -> showTotal();
                case 4 -> {
                    saveExpenses();
                    System.out.println("✅ Data saved. Exiting...");
                    return;
                }
                default -> System.out.println("❌ Invalid choice.");
            }
        }
    }

    private static void addExpense() {
        System.out.print("Enter category: ");
        String category = scanner.nextLine();
        double amount = getAmount("Enter amount: ");
        System.out.print("Enter date (dd-mm-yyyy): ");
        String date = scanner.nextLine();
        expenses.add(new Expense(category, amount, date));
        System.out.println("✅ Expense added.");
    }

    private static double getAmount(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid amount. Please try again.");
            }
        }
    }

    private static void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses yet.");
            return;
        }
        System.out.println("\n🧾 Your Expenses:");
        for (Expense expense : expenses) {
            System.out.println(expense);
        }
    }

    private static void showTotal() {
        double total = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
        System.out.printf("💰 Total Spent: ₹%.2f%n", total);
    }

    private static void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Expense expense : expenses) {
                writer.println(String.format("%s,%s,%s", expense.getCategory(), expense.getAmount(), expense.getDate()));
            }
        } catch (IOException e) {
            System.out.println("❌ Error saving file.");
        }
    }

    private static void loadExpenses() {
        try (Scanner fileScanner = new Scanner(new File(FILE_NAME))) {
            while (fileScanner.hasNextLine()) {
                String[] data = fileScanner.nextLine().split(",");
                if (data.length == 3) {
                    try {
                        expenses.add(new Expense(data[0], Double.parseDouble(data[1]), data[2]));
                    } catch (NumberFormatException e) {
                        System.out.println("❌ Invalid expense data.");
                    }
                }
            }
        } catch (FileNotFoundException e) {
            // File not found, start fresh
        }
    }
}