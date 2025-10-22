import java.io.*;
import java.util.Scanner;
import javax.swing.JOptionPane;

public class MenuRecords {
    private Record record;
    private RandomAccessFile file;
    private Scanner kbd = new Scanner(System.in);

    public MenuRecords() {
        record = new Record();
        try {
            file = new RandomAccessFile("rand2.dat", "rw");
        } catch (IOException e) {
            System.err.println("File not opened properly\n" + e.toString());
            System.exit(1);
        }
    }

    public void menu() {
        System.out.printf("%nChoose an Option%n");
        System.out.printf("0 - Display All%n");
        System.out.printf("1 - Display by Name%n");
        System.out.printf("2 - Display by Balance%n");
        System.out.printf("3 - Add Record%n");
        System.out.printf("4 - Delete Record%n");
        System.out.printf("5 - File Dump%n");
        System.out.printf("6 - Print to Textfile%n");
        System.out.printf("7 - Display Record by Position (0 is first)%n");
        System.out.printf("8 - Quit%n");
    }

    public void runMenu() {
        while (true) {
            menu();
            System.out.print("\nEnter your choice: ");
            int choice = Integer.parseInt(kbd.nextLine());
            System.out.printf("%n");

            switch (choice) {
                case 0:
                    displayAll();
                    break;
                case 1:
                    displayByName();
                    break;
                case 2:
                    displayByBalance();
                    break;
                case 3:
                    addRecord();
                    break;
                case 4:
                    deleteRecord();
                    break;
                case 5:
                    fileDump();
                    break;
                case 6:
                    printToTextfile();
                    break;
                case 7:
                    displayByPosition();
                    break;
                case 8:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }

            try {
                Thread.sleep(2000);
            } catch (InterruptedException ignored) {
            }
        }
    }

    public void displayByName() {
        String name = JOptionPane.showInputDialog("Enter last name to find").toLowerCase();
        System.out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
        System.out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");

        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                record.read(file);
                if (!record.getFirstName().contains("VOID") &&
                        record.getLastName().toLowerCase().contains(name)) {
                    System.out.println(record);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file.");
        }
    }

    public void displayByPosition() {
        String pos = JOptionPane.showInputDialog("Enter position (0 is 1st record, 1 is second ...)");
        int position = Integer.parseInt(pos);
        try {
            long bytePosition = (long) position * Record.size();
            if (bytePosition >= file.length()) {
                System.out.println("Record number does not exist.");
                return;
            }
            file.seek(bytePosition);
            record.read(file);
            System.out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
            System.out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");
            System.out.println(record);
        } catch (IOException e) {
            System.err.println("Error reading file.");
        }
    }

    public void displayAll() {
        System.out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
        System.out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");
        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                record.read(file);
                if (!record.getFirstName().contains("VOID"))
                    System.out.println(record);
            }
            System.out.println("All records displayed");
        } catch (IOException ioe) {
            System.err.println("Error reading file.");
        }
    }

    public void printToTextfile() {
        PrintWriter out = null;
        String filename = JOptionPane.showInputDialog("Please Enter the Filename");
        try {
            out = new PrintWriter(filename);
        } catch (IOException ioe) {
            System.err.println("Could not open file for writing.");
            return;
        }

        out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
        out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");
        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                record.read(file);
                if (!record.getFirstName().contains("VOID"))
                    out.println(record);
            }
            out.close();
            System.out.println("All records written to " + filename + " file");
        } catch (IOException ioe) {
            System.err.println("Error writing to text file.");
        }
    }

    public void fileDump() {
        System.out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
        System.out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");
        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                record.read(file);
                System.out.println(record);
            }
            System.out.println("File dump complete");
        } catch (IOException ioe) {
            System.err.println("Error reading file.");
        }
    }

    public void displayByBalance() {
        String bal = JOptionPane.showInputDialog("Enter Maximum Balance");
        double maxBalance = Double.parseDouble(bal);
        int count = 0;
        System.out.printf("%-15s%-15s%-9s%-10s%n", "First", "Last", "Account", "Balance");
        System.out.printf("%-15s%-15s%-9s%-10s%n", "-----", "----", "-------", "-------");

        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                record.read(file);
                if (!record.getFirstName().contains("VOID") && record.getBalance() < maxBalance) {
                    System.out.println(record);
                    count++;
                }
            }
            System.out.println("Number of records with balance < " + maxBalance + ": " + count);
        } catch (IOException ioe) {
            System.err.println("Error reading file.");
        }
    }

    public void addRecord() {
        try {
            String last = JOptionPane.showInputDialog("Enter last name:");
            String first = JOptionPane.showInputDialog("Enter first name:");
            int account = Integer.parseInt(JOptionPane.showInputDialog("Enter account number:"));
            double balance = Double.parseDouble(JOptionPane.showInputDialog("Enter balance:"));

            StringBuffer buf = new StringBuffer(first);
            buf.setLength(15);
            for (int i = first.length(); i < 15; i++) buf.setCharAt(i, ' ');
            first = buf.toString();

            buf = new StringBuffer(last);
            buf.setLength(15);
            for (int i = last.length(); i < 15; i++) buf.setCharAt(i, ' ');
            last = buf.toString();

            record.setFirstName(first);
            record.setLastName(last);
            record.setAccount(account);
            record.setBalance(balance);

            findNewRecordLocation();
            record.write(file);
            System.out.println("Record added successfully.");
        } catch (IOException ioe) {
            System.err.println("Error writing to file.");
        }
    }

    public void findNewRecordLocation() {
        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                long loc = file.getFilePointer();
                record.read(file);
                if (record.getFirstName().contains("VOID")) {
                    file.seek(loc);
                    return;
                }
            }
            // file pointer is already at end if no VOID found
        } catch (IOException ioe) {
            System.err.println("Error finding new record location.");
        }
    }

    public void deleteRecord() {
        String name = JOptionPane.showInputDialog("Enter last name to delete").toLowerCase();
        boolean found = false;

        try {
            long end = file.length();
            file.seek(0L);
            while (file.getFilePointer() < end) {
                long loc = file.getFilePointer();
                record.read(file);
                if (!record.getFirstName().contains("VOID") &&
                        record.getLastName().trim().toLowerCase().equals(name)) {
                    StringBuffer voidName = new StringBuffer("VOID");
                    voidName.setLength(15);
                    for (int i = 4; i < 15; i++) voidName.setCharAt(i, ' ');
                    record.setFirstName(voidName.toString());

                    file.seek(loc);
                    record.write(file);
                    found = true;
                    System.out.println("Record deleted.");
                    break;
                }
            }
            if (!found) {
                System.out.println("Record not found.");
            }
        } catch (IOException ioe) {
            System.err.println("Error deleting record.");
        }
    }

    public static void main(String args[]) {
        MenuRecords menuProg = new MenuRecords();
        menuProg.runMenu();
        System.out.println("Program Complete");
    }
}
