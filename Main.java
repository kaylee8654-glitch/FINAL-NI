import java.io.*;
public class Main1 {

    // 1. GLOBAL VARIABLES AND SETTINGS
    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

    static StudentAccount[] students = new StudentAccount[50];
    static int studentCount = 0;

    static final String STUDENT_FILE = "students.csv";
    static final String EXPENSE_FILE = "expenses.csv";

    static final String ADMIN_USERNAME = "Admin";
    static final String ADMIN_PASSWORD = "pass123";

    static final double MAX_ALLOWANCE = 100000.00;


    // 2. MAIN PROGRAM
    public static void main(String[] args) throws IOException {
        System.out.println("Loading system files...");
        System.out.println("Student file location: " + new File(STUDENT_FILE).getAbsolutePath());
        System.out.println("Expense file location: " + new File(EXPENSE_FILE).getAbsolutePath());

        loadStudents();
        loadExpenses();

        System.out.println("\nTotal student accounts loaded: " + studentCount);

        String choice = "";

        while (!choice.equals("3")) {

            System.out.println("\n======================================");
            System.out.println("       CAMPUS EXPENSE SYSTEM");
            System.out.println("======================================");
            System.out.println("[1] Student");
            System.out.println("[2] Admin");
            System.out.println("[3] Exit");
            System.out.print("Enter choice: ");

            choice = br.readLine().trim();

            switch (choice) {

                case "1":
                    studentAccess();
                    break;

                case "2":
                    adminLogin();
                    break;

                case "3":
                    saveStudents();
                    saveExpenses();
                    System.out.println("Thank you for using the system!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }


    // 3. STUDENT REGISTRATION AND LOGIN
    static void studentAccess() throws IOException {
        String choice = "";

        while (!choice.equals("3")) {

            System.out.println("\n========== STUDENT ACCESS ==========");
            System.out.println("[1] Login");
            System.out.println("[2] Register");
            System.out.println("[3] Back to Main Menu");
            System.out.print("Enter choice: ");

            choice = br.readLine().trim();

            switch (choice) {

                case "1":
                    studentLogin();
                    break;

                case "2":
                    registerStudent();
                    break;

                case "3":
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }


    // 3.1 REGISTER STUDENTS
    static void registerStudent() throws IOException {
        if (studentCount >= students.length) {
            System.out.println("Student account limit reached.");
            return;
        }

        System.out.println("\n========== STUDENT REGISTRATION ==========");

        System.out.print("Enter full name: ");
        String name = cleanName(br.readLine());

        System.out.print("Create username: ");
        String username = br.readLine().trim();

        System.out.print("Create password: ");
        String password = br.readLine().trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        if (name.contains(",") || username.contains(",") || password.contains(",")) {
            System.out.println("Commas are not allowed.");
            return;
        }

        if (username.matches(".*\\s+.*") || password.matches(".*\\s+.*")) {
            System.out.println("Username and password must not contain spaces.");
            return;
        }

        if (findStudent(username) != null) {
            System.out.println("Username already exists.");
            return;
        }

        students[studentCount] = new StudentAccount(name, username, password);

        studentCount++;

        saveStudents();

        System.out.println("Registration successful!");
        System.out.println("You can now log in using your account.");
    }


    // 3.2 STUDENT LOGIN
    static void studentLogin() throws IOException {
        System.out.println("\n========== STUDENT LOGIN ==========");

        System.out.print("Enter username: ");
        String username = br.readLine().trim();

        System.out.print("Enter password: ");
        String password = br.readLine().trim();

        StudentAccount student = findStudent(username);

        if (student != null && student.password.equals(password)) {
            System.out.println("\nWelcome, " + cleanName(student.name) + "!");
            studentMenu(student);

        } else {
            System.out.println("Invalid username or password.");

            if (student == null) {
                System.out.println("Username not found in the loaded student records.");
            } else {
                System.out.println("Incorrect password.");
            }
        }
    }


    // 4. STUDENT MENU
    static void studentMenu(StudentAccount student) throws IOException {
        String choice = "";

        while (!choice.equals("5")) {

            System.out.println("\n======================================");
            System.out.println("             STUDENT MENU");
            System.out.println("======================================");
            System.out.println("Student: " + cleanName(student.name));
            System.out.println("[1] Set Daily Allowance");
            System.out.println("[2] Add Daily Expenses");
            System.out.println("[3] View Expense Summary");
            System.out.println("[4] View Budget Status");
            System.out.println("[5] Logout");
            System.out.print("Enter choice: ");

            choice = br.readLine().trim();

            switch (choice) {

                case "1":
                    setAllowance(student);
                    break;

                case "2":
                    addExpense(student);
                    break;

                case "3":
                    viewExpenseSummary(student);
                    break;

                case "4":
                    viewBudgetStatus(student);
                    break;

                case "5":
                    saveStudents();
                    saveExpenses();
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }


    // 5. STUDENT FUNCTIONS
    // 5.1 SET DAILY ALLOWANCE
    static void setAllowance(StudentAccount student) throws IOException {
        System.out.println("\n========== SET DAILY ALLOWANCE ==========");

        double allowance;

        while (true) {
            allowance = readDouble("Enter daily allowance (1 - 100000): ");

            if (allowance <= 0) {
                System.out.println("Allowance must be greater than zero.");

            } else if (allowance > MAX_ALLOWANCE) {
                System.out.printf("Allowance cannot exceed %.2f.%n", MAX_ALLOWANCE);

            } else {

                break;
            }
        }

        student.allowance = allowance;

        saveStudents();

        System.out.println("Daily allowance updated successfully!");
    }


    // 5.2 ADD DAILY EXPENSES
    static void addExpense(StudentAccount student) throws IOException {

        if (student.expenseCount >= student.expenses.length) {
            System.out.println("Expense limit reached.");
            return;
        }

        System.out.println("\n========== ADD DAILY EXPENSE ==========");
        System.out.println("[1] Food");
        System.out.println("[2] Transportation");
        System.out.println("[3] Academic Supplies");
        System.out.print("Choose category: ");

        String choice = br.readLine().trim();

        String category;

        switch (choice) {

            case "1":
                category = "Food";
                break;

            case "2":
                category = "Transportation";
                break;

            case "3":
                category = "Academic Supplies";
                break;

            default:
                System.out.println("Invalid category.");
                return;
        }

        System.out.print("Enter expense description: ");
        String description = br.readLine().trim();

        if (description.isEmpty() || description.contains(",")) {
            System.out.println("Description cannot be empty or contain commas.");
            return;
        }

        double amount = readDouble("Enter expense amount: ");

        if (amount <= 0) {
            System.out.println("Expense amount must be greater than zero.");
            return;
        }

        student.expenses[student.expenseCount] = new Expense(category, description, amount);

        student.expenseCount++;

        saveExpenses();

        System.out.println("Expense added successfully!");
    }


    // 5.3 VIEW EXPENSE SUMMARY
    static void viewExpenseSummary(StudentAccount student) {
        System.out.println("\n========== EXPENSE SUMMARY ==========");
        System.out.println("Student Name: " + cleanName(student.name));
        System.out.println("-------------------------------------");

        if (student.expenseCount == 0) {
            System.out.println("No expenses recorded.");

        } else {
            System.out.printf("%-20s %-20s %10s%n",
                    "Category", "Description", "Amount");

            System.out.println("-------------------------------------");

            for (int i = 0; i < student.expenseCount; i++) {
                Expense expense = student.expenses[i];

                System.out.printf("%-20s %-20s %10.2f%n",
                        expense.category,
                        expense.description,
                        expense.amount);
            }
        }
        System.out.println("-------------------------------------");

        System.out.printf("Total Expenses: %.2f%n", getTotalExpenses(student));
        System.out.printf("Daily Allowance: %.2f%n", student.allowance);
    }


    // 5.4 VIEW BUDGET STATUS
    static void viewBudgetStatus(StudentAccount student) {
        double total = getTotalExpenses(student);
        double remaining = student.allowance - total;

        System.out.println("\n========== BUDGET STATUS ==========");
        System.out.println("Student Name: " + cleanName(student.name));
        System.out.printf("Daily Allowance: %.2f%n", student.allowance);
        System.out.printf("Total Expenses: %.2f%n", total);

        if (remaining >= 0) {
            System.out.printf("Remaining Balance: %.2f%n", remaining);
            System.out.println("Status: Within Budget");

        } else {
            System.out.printf("Budget Deficit: %.2f%n", Math.abs(remaining));
            System.out.println("Status: Over Budget");
        }
    }


    // 6. ADMIN LOGIN AND MENU
    // 6.1 ADMIN LOGIN
    static void adminLogin() throws IOException {
        System.out.println("\n========== ADMIN LOGIN ==========");

        System.out.print("Enter username: ");
        String username = br.readLine().trim();

        System.out.print("Enter password: ");
        String password = br.readLine().trim();

        if (username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD)) {
            System.out.println("\nAdmin login successful!");
            adminMenu();

        } else {
            System.out.println("Invalid admin username or password.");
        }
    }


    // 6.2 ADMIN MENU
    static void adminMenu() throws IOException {
        String choice = "";

        while (!choice.equals("5")) {

            System.out.println("\n======================================");
            System.out.println("               ADMIN MENU");
            System.out.println("======================================");
            System.out.println("[1] View Student Records");
            System.out.println("[2] View Student Expenses");
            System.out.println("[3] View Budget Status");
            System.out.println("[4] Financial Summary");
            System.out.println("[5] Back to Main Menu");
            System.out.print("Enter choice: ");

            choice = br.readLine().trim();

            switch (choice) {

                case "1":
                    viewStudentRecords();
                    break;

                case "2":
                    viewAllExpenses();
                    break;

                case "3":
                    viewAllBudgetStatus();
                    break;

                case "4":
                    financialSummary();
                    break;

                case "5":
                    System.out.println("Returning to main menu...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }


    // 7. ADMIN FUNCTIONS
    // 7.1 VIEW STUDENT RECORDS
    static void viewStudentRecords() {
        System.out.println("\n========== STUDENT RECORDS ==========");

        if (studentCount == 0) {
            System.out.println("No registered students.");
            return;
        }

        for (int i = 0; i < studentCount; i++) {
            StudentAccount student = students[i];

            System.out.println("\nStudent #" + (i + 1));
            System.out.println("Name: " + cleanName(student.name));
            System.out.println("Username: " + student.username);
            System.out.printf("Daily Allowance: %.2f%n", student.allowance);
        }
    }


    // 7.2 VIEW ALL STUDENT EXPENSES
    static void viewAllExpenses() {
        System.out.println("\n========== ALL STUDENT EXPENSES ==========");

        if (studentCount == 0) {
            System.out.println("No student records found.");
            return;
        }

        for (int i = 0; i < studentCount; i++) {
            StudentAccount student = students[i];

            System.out.println("\nStudent: " + cleanName(student.name));

            if (student.expenseCount == 0) {
                System.out.println("No expenses recorded.");

            } else {

                for (int j = 0; j < student.expenseCount; j++) {
                    Expense expense = student.expenses[j];

                    System.out.printf("%s - %s - %.2f%n",
                            expense.category,
                            expense.description,
                            expense.amount);
                }

                System.out.printf("Total Expenses: %.2f%n", getTotalExpenses(student));
            }
        }
    }


    // 7.3 VIEW ALL STUDENT BUDGET STATUS
    static void viewAllBudgetStatus() {
        System.out.println("\n========== ALL STUDENT BUDGET STATUS ==========");

        if (studentCount == 0) {
            System.out.println("No student records found.");
            return;
        }

        for (int i = 0; i < studentCount; i++) {
            StudentAccount student = students[i];

            double total = getTotalExpenses(student);
            double remaining = student.allowance - total;

            System.out.println("\nStudent: " + cleanName(student.name));
            System.out.printf("Allowance: %.2f%n", student.allowance);
            System.out.printf("Expenses: %.2f%n", total);

            if (remaining >= 0) {
                System.out.printf("Remaining Balance: %.2f%n", remaining);
                System.out.println("Status: Within Budget");

            } else {
                System.out.printf("Budget Deficit: %.2f%n", Math.abs(remaining));
                System.out.println("Status: Over Budget");
            }
        }
    }


    // 7.4 FINANCIAL SUMMARY
    static void financialSummary() {
        double totalAllowance = 0;
        double totalExpenses = 0;

        int withinBudget = 0;
        int overBudget = 0;

        System.out.println("\n========== FINANCIAL SUMMARY ==========");

        for (int i = 0; i < studentCount; i++) {

            StudentAccount student = students[i];

            double expenses = getTotalExpenses(student);

            totalAllowance += student.allowance;
            totalExpenses += expenses;

            if (expenses <= student.allowance) {
                withinBudget++;
            } else {
                overBudget++;
            }
        }

        System.out.println("Total Registered Students: " + studentCount);
        System.out.printf("Total Student Allowances: %.2f%n", totalAllowance);
        System.out.printf("Total Student Expenses: %.2f%n", totalExpenses);
        System.out.printf("Overall Remaining Balance: %.2f%n", totalAllowance - totalExpenses);
        System.out.println("Students Within Budget: " + withinBudget);
        System.out.println("Students Over Budget: " + overBudget);
    }


    // 8. CALCULATIONS AND SEARCHING
    // 8.1 CALCULATE TOTAL EXPENSES
    static double getTotalExpenses(StudentAccount student) {
        double total = 0;
        for (int i = 0; i < student.expenseCount; i++) {
            total += student.expenses[i].amount;
        }

        return total;
    }


    // 8.2 FIND STUDENT BY USERNAME
    static StudentAccount findStudent(String username) {
        for (int i = 0; i < studentCount; i++) {

            if (students[i] != null && students[i].username.equalsIgnoreCase(username.trim())) {
                return students[i];
            }
        }
        return null;
    }


    // 9. INPUT VALIDATION
    // 9.1 CLEAN STUDENT NAME
    static String cleanName(String name) {
        return name.replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .trim();
    }


    // 9.2 READ A VALID NUMBER
    static double readDouble(String message) throws IOException {

        while (true) {
            System.out.print(message);
            String input = br.readLine().trim();

            try {
                double number = Double.parseDouble(input);

                if (Double.isNaN(number) || Double.isInfinite(number)) {
                    System.out.println("Invalid input. Please enter a valid number.");
                    continue;
                }
                return number;

            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }


    // 10. CSV FILE HANDLING
    // 10.1 SAVE STUDENT RECORDS
    static void saveStudents() {

        try (PrintWriter writer = new PrintWriter(new FileWriter(STUDENT_FILE))) {

            for (int i = 0; i < studentCount; i++) {
                StudentAccount student = students[i];

                writer.println(cleanName(student.name) + ","
                        + student.username
                        + "," + student.password
                        + "," + student.allowance);
            }

        } catch (IOException e) {
            System.out.println("Error saving student records: " + e.getMessage());
        }
    }


    // 10.2 LOAD STUDENT RECORDS
    static void loadStudents() {
        File file = new File(STUDENT_FILE);
        System.out.println("\n========== LOADING STUDENTS ==========");
        System.out.println("File location: " + file.getAbsolutePath());

        if (!file.exists()) {
            System.out.println("students.csv does not exist yet.");
            System.out.println("A new file will be created when a student registers.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null && studentCount < students.length) {

                lineNumber++;

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty()) {
                    continue;
                }
                String[] data = line.split(",", -1);

                if (lineNumber == 1 && data[0].trim().equalsIgnoreCase("name")) {
                    continue;
                }

                if (data.length != 4) {
                    System.out.println("Invalid format on line " + lineNumber);
                    continue;
                }

                try {
                    String name = cleanName(data[0]);
                    String username = data[1].trim();
                    String password = data[2].trim();

                    double allowance = Double.parseDouble(data[3].trim());

                    if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                        System.out.println("Empty student information on line " + lineNumber);
                        continue;
                    }

                    if (username.matches(".*\\s+.*") || password.matches(".*\\s+.*")) {
                        System.out.println("Username/password with spaces skipped on line " + lineNumber);
                        continue;
                    }

                    if (findStudent(username) != null) {
                        System.out.println("Duplicate username skipped: " + username);
                        continue;
                    }

                    StudentAccount student = new StudentAccount(name, username, password);

                    student.allowance = allowance;

                    students[studentCount] = student;
                    studentCount++;

                } catch (NumberFormatException e) {
                    System.out.println("Invalid allowance on line " + lineNumber);
                }
            }

            if (studentCount >= students.length) {
                System.out.println("Maximum student account limit reached.");
            }

            System.out.println("Student loading completed.");
            System.out.println("Total students loaded: " + studentCount);

        } catch (IOException e) {
            System.out.println("Error loading student records: " + e.getMessage());
        }
    }


    // 10.3 SAVE EXPENSE RECORDS
    static void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(EXPENSE_FILE))) {

            for (int i = 0; i < studentCount; i++) {
                StudentAccount student = students[i];

                for (int j = 0; j < student.expenseCount; j++) {
                    Expense expense = student.expenses[j];

                    writer.println(student.username + ","
                                    + expense.category + ","
                                    + expense.description + ","
                                    + expense.amount
                    );
                }
            }

        } catch (IOException e) {
            System.out.println("Error saving expenses: " + e.getMessage());
        }
    }


    // 10.4 LOAD EXPENSE RECORDS
    static void loadExpenses() {
        File file = new File(EXPENSE_FILE);

        if (!file.exists()) {
            System.out.println("expenses.csv does not exist yet.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (lineNumber == 1
                        && data[0].trim().equalsIgnoreCase("username")) {
                    continue;
                }

                if (data.length == 4) {

                    String username = data[0].trim();
                    String category = data[1].trim();
                    String description = data[2].trim();

                    StudentAccount student = findStudent(username);

                    if (student != null && student.expenseCount < student.expenses.length) {

                        try {
                            double amount = Double.parseDouble(data[3].trim());

                            if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
                                System.out.println("Skipping invalid expense record.");

                                continue;
                            }

                            student.expenses[student.expenseCount] = new Expense(category, description, amount);
                            student.expenseCount++;

                        } catch (NumberFormatException e) {
                            System.out.println("Skipping invalid expense record.");
                        }
                    }

                } else {
                    System.out.println("Invalid expense format on line " + lineNumber);
                }
            }

            System.out.println("Expense records loaded successfully.");

        } catch (IOException e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
    }


    // 11. CLASSES
    // 11.1 STUDENT ACCOUNT CLASS
    static class StudentAccount {

        String name;
        String username;
        String password;

        double allowance;

        Expense[] expenses = new Expense[100];
        int expenseCount = 0;

        StudentAccount(String name, String username, String password) {

            this.name = cleanName(name);
            this.username = username;
            this.password = password;

            this.allowance = 0;
        }
    }


    // 11.2 EXPENSE CLASS
    static class Expense {

        String category;
        String description;
        double amount;

        Expense(String category, String description, double amount) {

            this.category = category;
            this.description = description;
            this.amount = amount;
        }
    }

}
