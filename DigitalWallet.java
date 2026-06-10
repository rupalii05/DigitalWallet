import java.util.ArrayList;
import java.util.Scanner;

 class Wallet {

    private String ownerName;
    private double balance;
    private ArrayList<String> transactionHistory;

    static double cashbackRate = 0.02;
    static int totalWallets = 0;

    public Wallet(String ownerName, double initialBalance) {
        this.ownerName = ownerName;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        totalWallets++;
        transactionHistory.add("Wallet created with balance: ₹" + initialBalance);
    }

    public double getBalance() {
        return balance;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("  [ERROR] Deposit amount must be positive!");
            return;
        }
        balance += amount;
        transactionHistory.add("Deposited: ₹" + amount + " | Balance: ₹" + balance);
        System.out.println("  ✔ ₹" + amount + " deposited to " + ownerName + "'s wallet.");
    }

    public void transferTo(Wallet receiver, double amount) {
        try {
            if (amount <= 0) {
                throw new IllegalArgumentException("Transfer amount must be positive!");
            }
            if (balance < amount) {
                throw new Exception("Insufficient balance! Available: ₹" + balance);
            }

            balance -= amount;
            receiver.balance += amount;

            double cashback = amount * cashbackRate;
            balance += cashback;

            String senderLog = "Sent ₹" + amount + " to " + receiver.ownerName
                    + " | Cashback: ₹" + String.format("%.2f", cashback)
                    + " | Balance: ₹" + String.format("%.2f", balance);
            String receiverLog = "Received ₹" + amount + " from " + ownerName
                    + " | Balance: ₹" + String.format("%.2f", receiver.balance);

            transactionHistory.add(senderLog);
            receiver.transactionHistory.add(receiverLog);

            System.out.println("  ✔ Transfer Successful!");
            System.out.println("    ₹" + amount + " sent from " + ownerName + " → " + receiver.ownerName);
            System.out.println("    Cashback to " + ownerName + ": ₹" + String.format("%.2f", cashback));

        } catch (IllegalArgumentException e) {
            System.out.println("  [ERROR] " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  [ERROR] Transaction Failed: " + e.getMessage());
        }
    }

    public void printHistory() {
        System.out.println("\n  Transaction History for " + ownerName + ":");
        System.out.println("  " + "─".repeat(45));
        for (int i = 0; i < transactionHistory.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + transactionHistory.get(i));
        }
        System.out.println("  " + "─".repeat(45));
    }

    public void displayInfo() {
        System.out.println("  Owner   : " + ownerName);
        System.out.println("  Balance : ₹" + String.format("%.2f", balance));
    }
}

public class DigitalWallet {

    static ArrayList<Wallet> wallets = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        printBanner();

        System.out.println("  [DEMO] Creating sample wallets...");
        Wallet w1 = new Wallet("Alice", 1000);
        Wallet w2 = new Wallet("Bob", 0);
        wallets.add(w1);
        wallets.add(w2);

        System.out.println("  Initial Balance (W1 - Alice): ₹1000.00");
        System.out.println("  Initial Balance (W2 - Bob)  : ₹0.00");
        System.out.println("  Transferring ₹300 from Alice to Bob...\n");
        w1.transferTo(w2, 300);
        System.out.println("\n  Final Balance (W1 - Alice): ₹" + String.format("%.2f", w1.getBalance()));
        System.out.println("  Final Balance (W2 - Bob)  : ₹" + String.format("%.2f", w2.getBalance()));

        divider();

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("  Enter choice: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  [ERROR] Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1 -> createWallet();
                case 2 -> depositMoney();
                case 3 -> transferMoney();
                case 4 -> checkBalance();
                case 5 -> showHistory();
                case 6 -> showAllWallets();
                case 7 -> {
                    System.out.println("\n  Thank you for using Digital Wallet System!");
                    System.out.println("  Total Wallets Created: " + Wallet.totalWallets);
                    running = false;
                }
                default -> System.out.println("  [ERROR] Invalid choice. Try again.");
            }
        }

        sc.close();
    }

    static void createWallet() {
        System.out.print("\n  Enter owner name: ");
        String name = sc.nextLine().trim();
        System.out.print("  Enter initial balance: ₹");
        try {
            double bal = Double.parseDouble(sc.nextLine().trim());
            Wallet w = new Wallet(name, bal);
            wallets.add(w);
            System.out.println("  ✔ Wallet created for " + name + "! (Wallet #" + Wallet.totalWallets + ")");
        } catch (NumberFormatException e) {
            System.out.println("  [ERROR] Invalid amount entered.");
        }
    }

    static void depositMoney() {
        if (wallets.isEmpty()) { System.out.println("  No wallets found. Create one first!"); return; }
        listWallets();
        System.out.print("  Select wallet number: ");
        int idx = getIndex();
        if (idx == -1) return;
        System.out.print("  Enter deposit amount: ₹");
        try {
            double amt = Double.parseDouble(sc.nextLine().trim());
            wallets.get(idx).deposit(amt);
        } catch (NumberFormatException e) {
            System.out.println("  [ERROR] Invalid amount.");
        }
    }

    static void transferMoney() {
        if (wallets.size() < 2) { System.out.println("  Need at least 2 wallets to transfer!"); return; }
        System.out.println("\n  -- SELECT SENDER --");
        listWallets();
        System.out.print("  Sender wallet number: ");
        int from = getIndex();
        if (from == -1) return;

        System.out.println("\n  -- SELECT RECEIVER --");
        listWallets();
        System.out.print("  Receiver wallet number: ");
        int to = getIndex();
        if (to == -1) return;

        if (from == to) { System.out.println("  [ERROR] Sender and receiver cannot be same!"); return; }

        System.out.print("  Enter transfer amount: ₹");
        try {
            double amt = Double.parseDouble(sc.nextLine().trim());
            wallets.get(from).transferTo(wallets.get(to), amt);
        } catch (NumberFormatException e) {
            System.out.println("  [ERROR] Invalid amount.");
        }
    }

    static void checkBalance() {
        if (wallets.isEmpty()) { System.out.println("  No wallets found!"); return; }
        listWallets();
        System.out.print("  Select wallet number: ");
        int idx = getIndex();
        if (idx == -1) return;
        System.out.println();
        wallets.get(idx).displayInfo();
    }

    static void showHistory() {
        if (wallets.isEmpty()) { System.out.println("  No wallets found!"); return; }
        listWallets();
        System.out.print("  Select wallet number: ");
        int idx = getIndex();
        if (idx == -1) return;
        wallets.get(idx).printHistory();
    }

    static void showAllWallets() {
        if (wallets.isEmpty()) { System.out.println("  No wallets found!"); return; }
        System.out.println("\n  All Wallets:");
        System.out.println("  " + "─".repeat(35));
        for (int i = 0; i < wallets.size(); i++) {
            System.out.print("  [" + (i + 1) + "] ");
            wallets.get(i).displayInfo();
        }
        System.out.println("  " + "─".repeat(35));
        System.out.println("  Cashback Rate (Global): " + (Wallet.cashbackRate * 100) + "%");
        System.out.println("  Total Wallets: " + Wallet.totalWallets);
    }

    static void listWallets() {
        System.out.println();
        for (int i = 0; i < wallets.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + wallets.get(i).getOwnerName()
                    + "  (₹" + String.format("%.2f", wallets.get(i).getBalance()) + ")");
        }
    }

    static int getIndex() {
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx >= wallets.size()) {
                System.out.println("  [ERROR] Invalid selection.");
                return -1;
            }
            return idx;
        } catch (NumberFormatException e) {
            System.out.println("  [ERROR] Please enter a number.");
            return -1;
        }
    }

    static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════╗");
        System.out.println("  ║     DIGITAL WALLET PAYMENT SYSTEM        ║");
        System.out.println("  ║     OOP Project | Java                   ║");
        System.out.println("  ║     Encapsulation + Static + Exception   ║");
        System.out.println("  ╚══════════════════════════════════════════╝");
        System.out.println();
    }

    static void printMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────┐");
        System.out.println("  │         MAIN MENU           │");
        System.out.println("  ├─────────────────────────────┤");
        System.out.println("  │  1. Create New Wallet       │");
        System.out.println("  │  2. Deposit Money           │");
        System.out.println("  │  3. Transfer Money          │");
        System.out.println("  │  4. Check Balance           │");
        System.out.println("  │  5. Transaction History     │");
        System.out.println("  │  6. Show All Wallets        │");
        System.out.println("  │  7. Exit                    │");
        System.out.println("  └─────────────────────────────┘");
    }

    static void divider() {
        System.out.println("\n  " + "═".repeat(44));
    }
}