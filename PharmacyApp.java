import java.util.Scanner;
import java.util.StringTokenizer;
import java.io.*;
import java.util.Date;
import javax.swing.*;

public class PharmacyApp
{
    public static void main(String [] args)
    {
        LinkedList<Medicine> medicineList = new LinkedList<Medicine>();
        Stack<Transaction> dispenseStack = new Stack<Transaction>();
        Scanner input = new Scanner(System.in);

        String[] staffInfo = staffLogin();

        if(staffInfo == null)
        {
            JOptionPane.showMessageDialog(null, "Login failed. Access denied.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            input.close();
            return;
        }

        String staffID = staffInfo[0];
        String staffName = staffInfo[1];
        String staffRole = staffInfo[2];

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + staffName + ".");

        loadMedicineData(medicineList);

        int choice = -1;

        while(choice != 0)
        {
            System.out.println("\n===== MEDICINE INVENTORY MANAGEMENT SYSTEM =====");
            System.out.println("1. View");
            System.out.println("2. Manage Medicine");
            System.out.println("3. Summary");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try
            {
                choice = Integer.parseInt(input.nextLine());
            }
            catch(NumberFormatException e)
            {
                choice = -1;
            }

            if(choice == 1)
            {
                viewMedicines(input, medicineList, dispenseStack, staffID, staffName, staffRole);
            }
            else if(choice == 2)
            {
                manageMedicine(input, medicineList, dispenseStack, staffID, staffName);
            }
            else if(choice == 3)
            {
                displaySummary(medicineList);
            }
            else if(choice == 0)
            {
                if(saveMedicineData(medicineList))
                {
                    System.out.println("Medicine records saved.");
                }
                else
                {
                    System.out.println("Could not save the medicine records.");
                }
                System.out.println("Thank you for using the Medicine Inventory Management System.");
                System.out.println("You have been logged out.");
            }
            else
            {
                System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }

        input.close();
    }

    public static void viewMedicines(Scanner input, LinkedList<Medicine> medicineList, Stack<Transaction> dispenseStack, String staffID, String staffName, String staffRole)
    {
        int choice = -1;

        while(choice != 0)
        {
            System.out.println("\n===== VIEW MENU =====");
            System.out.println("1. Display All Medicines" + "\n2. Search Medicine" + "\n3. History" + "\n4. Sort by Expiry" + "\n5. Sort by Quantity" + 
                                "\n6. Activity Record" + "\n0. Back" + "\nEnter your choice: ");

            try
            {
                choice = Integer.parseInt(input.nextLine());
            }
            catch(NumberFormatException e)
            {
                choice = -1;
            }

            if(choice == 1)
            {
                displayMedicines(medicineList);
            }
            else if(choice == 2)
            {
                searchMedicine(input, medicineList);
            }
            else if(choice == 3)
            {
                displayDispenseHistory(dispenseStack);
            }
            else if(choice == 4)
            {
                sortMedicines(medicineList, 1);
            }
            else if(choice == 5)
            {
                sortMedicines(medicineList, 2);
            }
            else if(choice == 6)
            {
                if(staffRole.equals("ADMIN"))
                {
                    displayActivityHistory();
                }
                else
                {
                    System.out.println("Access denied. Admin only.");
                }
            }
            else if(choice != 0)
            {
                System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
    }

    public static void manageMedicine(Scanner input, LinkedList<Medicine> medicineList, Stack<Transaction> dispenseStack, String staffID, String staffName)
    {
        int choice = -1;

        while(choice != 0)
        {
            System.out.println("\n===== MANAGE MEDICINE MENU =====");
            System.out.println("1. Add Medicine");
            System.out.println("2. Remove Medicine");
            System.out.println("3. Dispense Medicine");
            System.out.println("4. Undo Last Dispense");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            try
            {
                choice = Integer.parseInt(input.nextLine());
            }
            catch(NumberFormatException e)
            {
                choice = -1;
            }

            if(choice == 1)
            {
                addMedicine(input, medicineList, staffID, staffName);
            }
            else if(choice == 2)
            {
                removeMedicine(input, medicineList, staffID, staffName);
            }
            else if(choice == 3)
            {
                dispenseMedicine(input, medicineList, dispenseStack, staffID, staffName);
            }
            else if(choice == 4)
            {
                undoLastDispense(medicineList, dispenseStack);
            }
            else if(choice != 0)
            {
                System.out.println("Invalid choice. Please enter a number from the menu.");
            }
        }
    }

    // Read medicine records from medicine.txt and insert them into medicineList.
    public static void loadMedicineData(LinkedList<Medicine> medicineList)
    {
        File file = new File("medicine.txt");
        int loadedCount = 0;
        int skippedCount = 0;

        try
        {
            FileReader fr = new FileReader(file);
            BufferedReader in = new BufferedReader(fr);
            String input;

            while((input = in.readLine()) != null)
            {
                StringTokenizer st = new StringTokenizer(input, ",");

                if(st.countTokens() == 5)
                {
                    try
                    {
                        String medCode = st.nextToken().trim();
                        String medName = st.nextToken().trim();
                        String medCategory = st.nextToken().trim();
                        int medQuantity = Integer.parseInt(st.nextToken().trim());
                        int medExpMonths = Integer.parseInt(st.nextToken().trim());

                        if(medCode.length() > 0 && medName.length() > 0
                                && medCategory.length() > 0 && medQuantity >= 0
                                && medExpMonths >= 0 && findMedicine(medicineList, medCode) == null)
                        {
                            Medicine medicine = new Medicine(medCode, medName, medCategory, medQuantity, medExpMonths);
                            medicineList.insertAtBack(medicine);
                            loadedCount++;
                        }
                        else
                        {
                            skippedCount++;
                        }
                    }
                    catch(NumberFormatException e)
                    {
                        skippedCount++;
                    }
                }
                else
                {
                    skippedCount++;
                }
            }

            in.close();

            if(skippedCount > 0)
            {
                System.out.println(skippedCount + " invalid or duplicate record(s) skipped.");
            }
        }
        catch(FileNotFoundException e)
        {
            System.out.println("Problem: " + e.getMessage());
            System.out.println("The inventory will start empty.");
        }
        catch(IOException ioe)
        {
            System.out.println("Problem: " + ioe.getMessage());
        }
    }

    // Save the current medicine records to medicine.txt.
    public static boolean saveMedicineData(LinkedList<Medicine> medicineList)
    {
        try
        {
            FileWriter out = new FileWriter("medicine.txt");
            Medicine medicine = medicineList.getFirst();

            while(medicine != null)
            {
                out.write(medicine.toFileString() + "\n");
                medicine = medicineList.getNext();
            }

            out.close();
            return true;
        }
        catch(IOException ioe)
        {
            System.out.println("Problem: " + ioe.getMessage());
            return false;
        }
    }

    public static void displayMedicines(LinkedList<Medicine> medicineList)
    {
        if(medicineList.isEmpty())
        {
            System.out.println("There are no medicine records in the inventory.");
        }
        else
        {
            System.out.println("\nMEDICINE RECORDS");
            displayMedicineHeader();

            Medicine a = medicineList.getFirst();
            while(a != null)
            {
                displayMedicineRow(a);
                a = medicineList.getNext();
            }
        }
    }

    public static void displayMedicineHeader()
    {
        System.out.printf("%-14s %-22s %-20s %10s %16s%n", "Medicine Code", "Medicine Name", "Category", "Quantity", "Expiry (months)");
        System.out.println("--------------------------------------------------------------------------------------");
    }

    public static void displayMedicineRow(Medicine medicine)
    {
        System.out.printf("%-14s %-22s %-20s %10d %16d%n", medicine.getMedCode(), medicine.getMedName(), medicine.getMedCategory(), medicine.getMedQuantity(), medicine.getMedExpMonths());
    }

    public static void addMedicine(Scanner input, LinkedList<Medicine> medicineList, String staffID, String staffName)
    {
        System.out.println("\nADD MEDICINE BATCH");
        System.out.print("Enter medicine code (0 to cancel): ");
        String medCode = input.nextLine().trim();

        if(medCode.equals("0"))
        {
            System.out.println("Operation cancelled.");
            return;
        }

        if(findMedicine(medicineList, medCode) != null)
        {
            System.out.println("This code already exists.");
            return;
        }

        System.out.print("Enter medicine name: ");
        String medName = input.nextLine().trim();
        System.out.print("Enter medicine category: ");
        String medCategory = input.nextLine().trim();
        int medQuantity = readNonNegativeInteger(input, "Enter available quantity (boxes): ");
        int medExpMonths = readNonNegativeInteger(input, "Enter months until expiry (0 if expired): ");

        Medicine medicine = new Medicine(medCode, medName, medCategory,
                medQuantity, medExpMonths);
        medicineList.insertAtBack(medicine);

        if(saveMedicineData(medicineList))
        {
            System.out.println("Medicine added.");
            recordActivity(staffID, staffName, "ADD", medCode, medQuantity);
        }
        else
        {
            System.out.println("Medicine batch added for this session, but saving failed.");
        }
    }

    public static void removeMedicine(Scanner input, LinkedList<Medicine> medicineList, String staffID, String staffName)
    {
        System.out.println("\nREMOVE MEDICINE");

        String medCode = readText(input, "Enter medicine code to remove (0 to cancel): ");

        if(medCode.equals("0"))
        {
            System.out.println("Operation cancelled.");
            return;
        }

        Medicine medicine = findMedicine(medicineList, medCode);

        if(medicine == null)
        {
            System.out.println("NOT FOUND.");
        }
        else
        {
            int removedQuantity = medicine.getMedQuantity();

            if(removeMedicineByCode(medicineList, medCode))
            {
                if(saveMedicineData(medicineList))
                {
                    System.out.println(medicine.getMedName() + " has been removed from the inventory.");

                    recordActivity(staffID, staffName, "REMOVE", medCode, removedQuantity);
                }
                else
                {
                    System.out.println("Medicine removed for this session.");
                    System.out.println("Saving the inventory failed.");
                }
            }
        }
    }

    public static boolean removeMedicineByCode(LinkedList<Medicine> medicineList, String medCode)
    {
        Medicine targetMedicine = findMedicine(medicineList, medCode);
    
        if(targetMedicine == null)
        {
            return false;
        }

        Medicine currentMedicine = medicineList.getFirst();

        if(targetMedicine == currentMedicine)
        {
            medicineList.removeFromFront();
            return true;
        }

        Medicine previousMedicine = currentMedicine;
        currentMedicine = medicineList.getNext();

        while(currentMedicine != null)
        {
            if(currentMedicine == targetMedicine)
            {
                medicineList.removeAfter(previousMedicine);
                return true;
            }

            previousMedicine = currentMedicine;
            currentMedicine = medicineList.getNext();
        }

        return false;
    }
    
    public static void dispenseMedicine(Scanner input, LinkedList<Medicine> medicineList, Stack<Transaction> dispenseStack, String staffID, String staffName)
    {
        System.out.println("\nDISPENSE MEDICINE");

        String patientID = readText(input,
            "Enter patient ID (0 to cancel): ");

        if(patientID.equals("0"))
        {
            System.out.println("Operation cancelled.");
            return;
        }

        String medCode = readText(input, "Enter medicine code: ");
        Medicine medicine = findMedicine(medicineList, medCode);

        if(medicine == null)
        {
            System.out.println("NOT FOUND.");
            return;
        }

        if(medicine.getMedExpMonths() <= 0)
        {
            System.out.println("Cannot dispense, this medicine is expired.");
            return;
        }

        int quantity = readInteger(input, "Enter dispensing quantity (boxes): ");

        int currentStock = medicine.getMedQuantity();

        if(quantity <= 0 || quantity > currentStock)
        {
            System.out.println("Not enough stock available.");
            System.out.println("Current available stock: " + currentStock + " box(es).");
            return;
        }

        int newBalance = currentStock - quantity;

        if(medicine.reduceStock(quantity))
        {
            String dispensedDate = readText(input, "Enter dispensed date: ");

            Transaction transaction = new Transaction(patientID, medCode, quantity, dispensedDate);

            dispenseStack.push(transaction);

            System.out.println("Dispensing successful!" + "\nPatient ID: " + patientID + "\nMedicine: " + medicine.getMedCode() +
                                " - " + medicine.getMedName() + "\nQuantity dispensed: " + quantity + "\nNew remaining stock balance: " + 
                                newBalance + "\nDispensed by: "+ staffName);

            if(saveMedicineData(medicineList))
            {
                recordActivity(staffID, staffName, "DISPENSE", medCode, quantity);
            }
            else
            {
                System.out.println("Saving the inventory failed.");
            }
        }
    }

    public static void searchMedicine(Scanner input, LinkedList<Medicine> medicineList)
    {
        System.out.println("\nSEARCH MEDICINE");
        String medCode = readText(input, "Enter medicine code to search: ");
        Medicine medicine = findMedicine(medicineList, medCode);

        if(medicine == null)
        {
            System.out.println("NOT FOUND.");
        }
        else
        {
            displayMedicineHeader();
            displayMedicineRow(medicine);
        }
    }

    public static void dispenseMedicine(Scanner input, LinkedList<Medicine> medicineList, Stack<Transaction> dispenseStack)
    {
        System.out.println("\nDISPENSE MEDICINE");
        String patientID = readText(input,
        "Enter patient ID (0 to cancel): ");

        if(patientID.equals("0"))
        {
            System.out.println("Operation cancelled.");
            return;
        }
        String medCode = readText(input, "Enter medicine code: ");
        Medicine medicine = findMedicine(medicineList, medCode);

        if(medicine == null)
        {
            System.out.println("NOT FOUND.");
            return;
        }

        if(medicine.getMedExpMonths() <= 0)
        {
            System.out.println("Cannot dispense, this medicine is expired.");
            return;
        }

        int quantity = readInteger(input, "Enter dispensing quantity (boxes): ");
        int currentStock = medicine.getMedQuantity();

        if(quantity <= 0 || quantity > currentStock)
        {
            System.out.println("Not enough stock available.");
            System.out.println("Current available stock: " + currentStock + " box(es).");
            return;
        }

        int newBalance = currentStock - quantity;
        if(medicine.reduceStock(quantity))
        {
            String dispensedDate = readText(input, "Enter dispensed date: ");
            Transaction transaction = new Transaction(patientID, medCode, quantity, dispensedDate);
            dispenseStack.push(transaction);

            System.out.println("Dispensing successful.");
            System.out.println("Patient ID: " + patientID);
            System.out.println("Medicine: " + medicine.getMedCode() + " - " + medicine.getMedName());
            System.out.println("Quantity dispensed: " + quantity);
            System.out.println("New remaining stock balance: " + newBalance);

            if(!saveMedicineData(medicineList))
            {
                System.out.println("Saving the inventory failed.");
            }
        }
        else
        {
            System.out.println("Not enough stock available.");
            System.out.println("Current available stock: " + medicine.getMedQuantity() + " box(es).");
        }
    }

    public static void undoLastDispense(LinkedList<Medicine> medicineList, Stack<Transaction> dispenseStack)
    {
        if(dispenseStack.isEmpty())
        {
            System.out.println("Nothing to undo.");
        }
        else
        {
            Transaction transaction = dispenseStack.peek();
            Medicine medicine = findMedicine(medicineList, transaction.getMedCode());

            if(medicine == null)
            {
                System.out.println("Cannot undo, the medicine is no longer in the list.");
            }
            else
            {
                transaction = dispenseStack.pop();
                int restoredQuantity = transaction.getDispensedQuantity();
                int newBalance = medicine.getMedQuantity() + restoredQuantity;
                medicine.addStock(restoredQuantity);

                System.out.println("Latest dispensing was undone successfully.");
                System.out.println("Patient ID: " + transaction.getPatientID());
                System.out.println("Medicine: " + medicine.getMedCode() + " - " + medicine.getMedName());
                System.out.println("Restored quantity: " + restoredQuantity);
                System.out.println("New stock balance: " + newBalance);

                if(!saveMedicineData(medicineList))
                {
                    System.out.println("Saving the inventory failed.");
                }
            }
        }
    }

    public static void displayDispenseHistory(Stack<Transaction> dispenseStack)
    {
        Stack<Transaction> tempStack = new Stack<Transaction>();

        if(dispenseStack.isEmpty())
        {
            System.out.println("There are no dispensing records in this session.");
        }
        else
        {
            System.out.println("\nDISPENSING HISTORY (LATEST FIRST)");

            while(!dispenseStack.isEmpty())
            {
                Transaction transaction = dispenseStack.pop();
                System.out.println(transaction.toString());
                tempStack.push(transaction);
            }

            while(!tempStack.isEmpty())
            {
                dispenseStack.push(tempStack.pop());
            }
        }
    }

    public static void sortMedicines(LinkedList<Medicine> medicineList, int sortChoice)
    {
        if(medicineList.isEmpty())
        {
            System.out.println("There are no medicine records to sort.");
            return;
        }

        if(sortChoice == 1 || sortChoice == 2)
        {
            int count = countMedicines(medicineList);
            Medicine[] medicineArray = new Medicine[count];
            Medicine medicine = medicineList.getFirst();

            for(int i = 0; i < count; i++)
            {
                medicineArray[i] = medicine;
                medicine = medicineList.getNext();
            }

            bubbleSort(medicineArray, sortChoice);

            if(sortChoice == 1)
            {
                System.out.println("\nMEDICINES SORTED BY EXPIRY (SOONEST FIRST)");
            }
            else
            {
                System.out.println("\nMEDICINES SORTED BY QUANTITY (LOWEST FIRST)");
            }
            displayMedicineHeader();

            for(int i = 0; i < medicineArray.length; i++)
            {
                displayMedicineRow(medicineArray[i]);
            }
        }
    }

    // Bubble sort is applied to a temporary array. The linked list stays unchanged.
    public static void bubbleSort(Medicine[] elements, int sortChoice)
    {
        int n = elements.length;

        for(int i = 0; i < n - 1; i++)
        {
            for(int j = 0; j < n - i - 1; j++)
            {
                if(compareMedicine(elements[j], elements[j + 1], sortChoice) > 0)
                {
                    Medicine temp = elements[j];
                    elements[j] = elements[j + 1];
                    elements[j + 1] = temp;
                }
            }
        }
    }

    public static int compareMedicine(Medicine first, Medicine second, int sortChoice)
    {
        if(sortChoice == 1)
        {
            return first.getMedExpMonths() - second.getMedExpMonths();
        }
        else
        {
            return first.getMedQuantity() - second.getMedQuantity();
        }
    }

    public static void displaySummary(LinkedList<Medicine> medicineList)
    {
        int types = 0;
        int totalQuantity = 0;
        int lowStock = 0;
        int nearExpiry = 0;
        int expired = 0;
        Medicine medicine = medicineList.getFirst();

        while(medicine != null)
        {
            types++;
            totalQuantity = totalQuantity + medicine.getMedQuantity();

            if(medicine.getMedQuantity() < 50)
            {
                lowStock++;
            }
            if(medicine.getMedExpMonths() <= 0)
            {
                expired++;
            }
            else if(medicine.getMedExpMonths() <= 3)
            {
                nearExpiry++;
            }

            medicine = medicineList.getNext();
        }

        System.out.println("\nMEDICINE STOCK SUMMARY");
        System.out.println("Total Medicine Types: " + types);
        System.out.println("Total Quantity: " + totalQuantity);
        System.out.println("Low Stock Medicines: " + lowStock);
        System.out.println("Near Expiry Medicines: " + nearExpiry);
        System.out.println("Expired Medicines: " + expired);
    }

    public static void displayStockAlerts(LinkedList<Medicine> medicineList)
    {
        int lowStock = 0;
        int nearExpiry = 0;
        int expired = 0;
        Medicine medicine = medicineList.getFirst();

        while(medicine != null)
        {
            if(medicine.getMedQuantity() < 50)
            {
                lowStock++;
            }
            if(medicine.getMedExpMonths() <= 0)
            {
                expired++;
            }
            else if(medicine.getMedExpMonths() <= 3)
            {
                nearExpiry++;
            }

            medicine = medicineList.getNext();
        }

        System.out.println("\nSTOCK ALERTS");
        System.out.println("Low Stock Medicines: " + lowStock);
        System.out.println("Near Expiry Medicines: " + nearExpiry);
        System.out.println("Expired Medicines: " + expired);
    }

    public static int countMedicines(LinkedList<Medicine> medicineList)
    {
        int count = 0;
        Medicine medicine = medicineList.getFirst();

        while(medicine != null)
        {
            count++;
            medicine = medicineList.getNext();
        }

        return count;
    }

    public static Medicine findMedicine(LinkedList<Medicine> medicineList, String medCode)
    {
        Medicine medicine = medicineList.getFirst();

        while(medicine != null)
        {
            if(medicine.getMedCode().equalsIgnoreCase(medCode))
            {
                return medicine;
            }

            medicine = medicineList.getNext();
        }

        return null;
    }

    public static String readText(Scanner input, String prompt)
    {
        String value;

        do
        {
            System.out.print(prompt);
            value = input.nextLine().trim();

            if(value.length() == 0)
            {
                System.out.println("This field cannot be empty.");
            }
        }
        while(value.length() == 0);

        return value;
    }

    public static int readInteger(Scanner input, String prompt)
    {
        int value = 0;
        boolean valid = false;

        while(!valid)
        {
            System.out.print(prompt);

            try
            {
                value = Integer.parseInt(input.nextLine());
                valid = true;
            }
            catch(NumberFormatException e)
            {
                System.out.println("Please enter a whole number.");
            }
        }

        return value;
    }

    public static int readNonNegativeInteger(Scanner input, String prompt)
    {
        int value = readInteger(input, prompt);

        while(value < 0)
        {
            System.out.println("Please enter zero or a positive number.");
            value = readInteger(input, prompt);
        }

        return value;
    }
    
    public static String[] staffLogin()
    {
        String staffID;
        String password;

        staffID = JOptionPane.showInputDialog(null,"Enter Staff ID:","Staff Login",JOptionPane.QUESTION_MESSAGE);

        if(staffID == null)
        {
            return null;
        }

        staffID = staffID.trim();

        JPasswordField passwordField = new JPasswordField();

        int option = JOptionPane.showConfirmDialog(null, passwordField, "Enter Password:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        if(option != JOptionPane.OK_OPTION)
        {
            return null;
        }

        password = new String(passwordField.getPassword());

        try
        {
            FileReader fr = new FileReader("Staff.txt");
            BufferedReader in = new BufferedReader(fr);

            String line;

            while((line = in.readLine()) != null)
            {
                StringTokenizer st = new StringTokenizer(line, ",");

                if(st.countTokens() == 4)
                {
                    String fileID = st.nextToken().trim();
                    String filePassword = st.nextToken().trim();
                    String staffName = st.nextToken().trim();
                    String staffRole = st.nextToken().trim();

                    if(staffID.equals(fileID) && password.equals(filePassword))
                    {
                        in.close();

                        return new String[] 
                        {fileID, staffName, staffRole};
                    }
                }
            }

            in.close();

            JOptionPane.showMessageDialog(null, "Invalid Staff ID or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
        catch(IOException e)
        {
            JOptionPane.showMessageDialog(null, "Unable to access Staff.txt.", "File Error", JOptionPane.ERROR_MESSAGE);
        }

        return null;
    }
    
    public static void recordActivity(String staffID, String staffName, String action, String medCode, int quantity)
    {
        try
        {
            FileWriter out = new FileWriter("Activity.txt", true);

            out.write(staffID + "," + staffName + "," + action + "," + medCode + "," + quantity + "," + new Date() + "\n");

            out.close();
        }
        catch(IOException e)
        {
            System.out.println("Unable to save activity record.");
        }
    }
    
    public static void displayActivityHistory()
    {
        System.out.println("\n===== STAFF ACTIVITY HISTORY =====");

        try
        {
            FileReader fr = new FileReader("Activity.txt");
            BufferedReader in = new BufferedReader(fr);

            String line;

            System.out.printf("%-14s %-12s %-12s %-14s %-10s %-25s%n", "Staff ID", "Staff Name", "Action", "Medicine Code", "Quantity", "Date");

            System.out.println("--------------------------------------------------------------------------");

            while((line = in.readLine()) != null)
            {   
                StringTokenizer st = new StringTokenizer(line, ",");

                if(st.countTokens() == 6)
                {
                    String id = st.nextToken().trim();
                    String name = st.nextToken().trim();
                    String action = st.nextToken().trim();
                    String code = st.nextToken().trim();
                    String quantity = st.nextToken().trim();
                    String date = st.nextToken().trim();

                    System.out.printf("%-14s %-12s %-12s %-14s %-10s %-25s%n", id, name, action, code, quantity, date);
                }
            }

            in.close();
        }
        catch(FileNotFoundException e)
        {
            System.out.println("No activity records found.");
        }
        catch(IOException e)
        {
            System.out.println("Unable to read Activity.txt.");
        }
    }
}