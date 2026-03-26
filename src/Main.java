import menus.AdminMenu;
import menus.BorrowerMenu;
import models.*;
import services.AuthService;
import java.util.Scanner;

public class Main {

    private static final AuthService authService = new AuthService();
    private static final Scanner     sc          = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║      VEHICLE RENTAL SYSTEM           ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║   1. Login                           ║");
            System.out.println("║   2. Register as Borrower            ║");
            System.out.println("║   0. Exit                            ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("  Choice: ");

            switch (sc.nextLine().trim()) {
                case "1" -> login();
                case "2" -> register();
                case "0" -> { System.out.println("\n  Thank you! Goodbye 🚗\n"); running = false; }
                default  -> System.out.println("  ✘ Invalid choice.");
            }
        }
        sc.close();
    }

    private static void login() {
        System.out.println("\n  ── LOGIN ──────────────────────────────");
        System.out.print("  Email    : "); String email = sc.nextLine().trim();
        System.out.print("  Password : "); String pwd   = sc.nextLine().trim();

        User user = authService.login(email, pwd);
        if (user == null) { System.out.println("  ✘ Invalid credentials."); return; }

        System.out.println("  ✔ Welcome, " + user.getName() + " [" + user.getRole() + "]");

        if ("ADMIN".equals(user.getRole()))    new AdminMenu((Admin) user, sc).show();
        else                                   new BorrowerMenu((Borrower) user, sc).show();
    }

    private static void register() {
        System.out.println("\n  ── BORROWER REGISTRATION ──────────────");
        System.out.print("  Full Name : "); String name  = sc.nextLine().trim();
        System.out.print("  Email     : "); String email = sc.nextLine().trim();
        System.out.print("  Password  : "); String pwd   = sc.nextLine().trim();
        authService.registerBorrower(name, email, pwd);
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                          ║");
        System.out.println("  ║       🚗  VEHICLE RENTAL SYSTEM - CONSOLE APP  🏍        ║");
        System.out.println("  ║                                                          ║");
        System.out.println("  ║   Modules: Auth | Inventory | Rental | Fines | Reports  ║");
        System.out.println("  ║                                                          ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");
        System.out.println();
        
    }
}
