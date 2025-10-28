package main;

import config.config;
import java.util.*;

public class main {

    // ===================== VIEW METHODS ===========================
    public static void viewBooks() {
        String query = "SELECT b_id, b_title, b_author, b_status FROM books";
        String[] headers = {"ID", "Title", "Author", "Status"};
        String[] cols = {"b_id", "b_title", "b_author", "b_status"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewBorrowers() {
        String query = "SELECT br_id, br_name, br_email FROM borrowers";
        String[] headers = {"ID", "Name", "Email"};
        String[] cols = {"br_id", "br_name", "br_email"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewBorrowRecords() {
        String query = "SELECT bor_id, borrowers.br_name, books.b_title, borrow_date, return_date, status " +
                       "FROM borrow_records " +
                       "JOIN borrowers ON borrow_records.br_id = borrowers.br_id " +
                       "JOIN books ON borrow_records.b_id = books.b_id";
        String[] headers = {"ID", "Borrower", "Book", "Borrow Date", "Return Date", "Status"};
        String[] cols = {"bor_id", "br_name", "b_title", "borrow_date", "return_date", "status"};
        new config().viewRecords(query, headers, cols);
    }

    public static void viewUsers() {
        String query = "SELECT * FROM users";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] cols = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        new config().viewRecords(query, headers, cols);
    }

    // ===================== MAIN ===========================
    public static void main(String[] args) {
        config db = new config();
        db.connectDB();
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            System.out.println("\n===== BOOK BORROWING SYSTEM =====");
            System.out.println("1. Register User");
            System.out.println("2. Login");
            System.out.println("3. Manage Books");
            System.out.println("4. Manage Borrowers");
            System.out.println("5. Manage Borrow Records");
            System.out.println("6. View Users");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();
                    System.out.print("Enter type (Admin/Librarian/Borrower): ");
                    String type = sc.nextLine();
                    String query = "INSERT INTO users(u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?)";
                    db.addRecord(query, name, email, pass, type, "Active");
    
                    System.out.println("User registered successfully!");
                    break;

                case 2:
                    sc.nextLine();
                    System.out.print("Enter email: ");
                    String em = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pw = sc.nextLine();
                    String qry = "SELECT * FROM users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = db.fetchRecords(qry, em, pw);

                    if (result.isEmpty()) {
                        System.out.println("Invalid credentials!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String role = (String) user.get("u_type");
                        System.out.println("Welcome, " + user.get("u_name") + " (" + role + ")");

                        if (role.equalsIgnoreCase("Admin")) adminMenu(db, sc);
                        else if (role.equalsIgnoreCase("Librarian")) librarianMenu(db, sc);
                        else if (role.equalsIgnoreCase("Borrower")) borrowerMenu(db, sc, em);
                    }
                    break;

                case 3: manageBooks(db, sc); break;
                case 4: manageBorrowers(db, sc); break;
                case 5: manageBorrowRecords(db, sc); break;
                case 6: viewUsers(); break;
                case 0: System.exit(0); break;
                default: System.out.println("Invalid choice!");
            }

            System.out.print("\nDo you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Program Ended. Goodbye!");
    }

    // ===================== ADMIN MENU ===========================
    public static void adminMenu(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Manage Books");
            System.out.println("2. Manage Borrowers");
            System.out.println("3. Manage Borrow Records");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: manageBooks(db, sc); break;
                case 2: manageBorrowers(db, sc); break;
                case 3: manageBorrowRecords(db, sc); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== LIBRARIAN MENU ===========================
    public static void librarianMenu(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- LIBRARIAN MENU ---");
            System.out.println("1. View Books");
            System.out.println("2. View Borrowers");
            System.out.println("3. View Borrow Records");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1: viewBooks(); break;
                case 2: viewBorrowers(); break;
                case 3: viewBorrowRecords(); break;
                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== BORROWER MENU ===========================
    public static void borrowerMenu(config db, Scanner sc, String email) {
        int choice;
        do {
            System.out.println("\n--- BORROWER MENU ---");
            System.out.println("1. View My Info");
            System.out.println("2. View My Borrowed Books");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    String infoQuery = "SELECT u_name, u_email, u_type FROM users WHERE u_email = ?";
                    List<Map<String, Object>> infoResult = db.fetchRecords(infoQuery, email);
                    if (infoResult.isEmpty()) System.out.println("No info found.");
                    else {
                        Map<String, Object> info = infoResult.get(0);
                        System.out.println("\n--- My Info ---");
                        System.out.println("Name  : " + info.get("u_name"));
                        System.out.println("Email : " + info.get("u_email"));
                        System.out.println("Type  : " + info.get("u_type"));
                    }
                    break;

                case 2:
                    String borrowQuery = "SELECT books.b_title, borrow_date, return_date, status " +
                                         "FROM borrow_records " +
                                         "JOIN borrowers ON borrow_records.br_id = borrowers.br_id " +
                                         "JOIN books ON borrow_records.b_id = books.b_id " +
                                         "JOIN users ON borrowers.br_email = users.u_email " +
                                         "WHERE users.u_email = ?";
                    List<Map<String, Object>> result = db.fetchRecords(borrowQuery, email);
                    if (result.isEmpty()) System.out.println("No borrowed books found.");
                    else {
                        System.out.println("\n--- My Borrowed Books ---");
                        for (Map<String, Object> row : result) {
                            System.out.println("Book  : " + row.get("b_title"));
                            System.out.println("Borrow: " + row.get("borrow_date"));
                            System.out.println("Return: " + row.get("return_date"));
                            System.out.println("Status: " + row.get("status"));
                            System.out.println("-------------------------");
                        }
                    }
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== BOOK CRUD ===========================
    public static void manageBooks(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE BOOKS ---");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter book title: ");
                    String title = sc.nextLine();
                    System.out.print("Enter author: ");
                    String author = sc.nextLine();
                    db.addRecord("INSERT INTO books(b_title, b_author, b_status) VALUES (?, ?, ?)",
                                 title, author, "Available");
                    break;

                case 2: viewBooks(); break;

                case 3:
                    System.out.print("Enter Book ID to update: ");
                    int bid = sc.nextInt(); sc.nextLine();
                    System.out.print("New title: ");
                    String ntitle = sc.nextLine();
                    System.out.print("New author: ");
                    String nauthor = sc.nextLine();
                    db.updateRecord("UPDATE books SET b_title = ?, b_author = ? WHERE b_id = ?",
                                    ntitle, nauthor, bid);
                    break;

                case 4:
                    System.out.print("Enter Book ID to delete: ");
                    int did = sc.nextInt();
                    db.deleteRecord("DELETE FROM books WHERE b_id = ?", did);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== BORROWER CRUD ===========================
    public static void manageBorrowers(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE BORROWERS ---");
            System.out.println("1. Add Borrower");
            System.out.println("2. View Borrowers");
            System.out.println("3. Update Borrower");
            System.out.println("4. Delete Borrower");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter email: ");
                    String email = sc.nextLine();
                    db.addRecord("INSERT INTO borrowers(br_name, br_email) VALUES (?, ?)", name, email);
                    break;

                case 2: viewBorrowers(); break;

                case 3:
                    System.out.print("Enter Borrower ID to update: ");
                    int id = sc.nextInt(); sc.nextLine();
                    System.out.print("New name: ");
                    String nname = sc.nextLine();
                    System.out.print("New email: ");
                    String nemail = sc.nextLine();
                    db.updateRecord("UPDATE borrowers SET br_name = ?, br_email = ? WHERE br_id = ?", nname, nemail, id);
                    break;

                case 4:
                    System.out.print("Enter Borrower ID to delete: ");
                    int delId = sc.nextInt();
                    db.deleteRecord("DELETE FROM borrowers WHERE br_id = ?", delId);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }

    // ===================== BORROW RECORD CRUD ===========================
    public static void manageBorrowRecords(config db, Scanner sc) {
        int choice;
        do {
            System.out.println("\n--- MANAGE BORROW RECORDS ---");
            System.out.println("1. Borrow Book");
            System.out.println("2. View Borrow Records");
            System.out.println("3. Return Book");
            System.out.println("4. Delete Record");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    List<Map<String, Object>> borrowers = db.fetchRecords("SELECT br_id, br_name FROM borrowers");
                    System.out.println("\nAvailable Borrowers:");
                    for (Map<String, Object> b : borrowers) {
                        System.out.println(b.get("br_id") + " - " + b.get("br_name"));
                    }

                    List<Map<String, Object>> books = db.fetchRecords("SELECT b_id, b_title FROM books WHERE b_status = 'Available'");
                    System.out.println("\nAvailable Books:");
                    for (Map<String, Object> book : books) {
                        System.out.println(book.get("b_id") + " - " + book.get("b_title"));
                    }

                    System.out.print("\nEnter Borrower ID: ");
                    int brId = sc.nextInt();
                    System.out.print("Enter Book ID: ");
                    int bId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter borrow date (YYYY-MM-DD): ");
                    String bDate = sc.nextLine();

                    db.addRecord("INSERT INTO borrow_records(br_id, b_id, borrow_date, status) VALUES (?, ?, ?, ?)",
                                 brId, bId, bDate, "Borrowed");
                    db.updateRecord("UPDATE books SET b_status = 'Borrowed' WHERE b_id = ?", bId);
                    System.out.println("Book borrowed successfully!");
                    break;

                case 2: viewBorrowRecords(); break;

                case 3:
                    System.out.print("Enter Record ID to return: ");
                    int rid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter return date (YYYY-MM-DD): ");
                    String rDate = sc.nextLine();
                    db.updateRecord("UPDATE borrow_records SET return_date = ?, status = 'Returned' WHERE bor_id = ?", rDate, rid);
                    db.updateRecord("UPDATE books SET b_status = 'Available' WHERE b_id = (SELECT b_id FROM borrow_records WHERE bor_id = ?)", rid);
                    System.out.println("Book returned successfully!");
                    break;

                case 4:
                    System.out.print("Enter Record ID to delete: ");
                    int delR = sc.nextInt();
                    db.deleteRecord("DELETE FROM borrow_records WHERE bor_id = ?", delR);
                    break;

                case 0: return;
                default: System.out.println("Invalid choice!");
            }
        } while (choice != 0);
    }
}