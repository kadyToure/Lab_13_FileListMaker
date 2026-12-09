import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ListMaker {

    private static final String FILE_EXTENSION = ".txt";
    private static final String DEFAULT_SAVE_DIR = "src";

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        ArrayList<String> list = new ArrayList<>();
        boolean needsToBeSaved = false;
        String currentFileName = null;
        boolean done = false;

        while (!done) {
            displayList(list);
            displayMenu();
            String choice = getMenuChoice(in, "[AaDdIiVvMmOoSsCcQq]");

            try {
                switch (choice) {
                    case "A":
                        addItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "D":
                        if (list.isEmpty()) {
                            System.out.println("The list is currently empty. Nothing to delete.");
                        } else {
                            deleteItem(in, list);
                            needsToBeSaved = true;
                        }
                        break;

                    case "I":
                        insertItem(in, list);
                        needsToBeSaved = true;
                        break;

                    case "V":
                        viewNumberedList(list);
                        break;

                    case "M":
                        if (list.size() < 2) {
                            System.out.println("You need at least 2 items in the list to move an item.");
                        } else {
                            moveItem(in, list);
                            needsToBeSaved = true;
                        }
                        break;

                    case "O":
                        if (needsToBeSaved) {
                            boolean saveFirst = SafeInput.getYNConfirm(
                                    in, "You have unsaved changes. Save current list before opening another?");
                            if (saveFirst) {
                                currentFileName = promptAndSaveFile(in, list, currentFileName);
                                needsToBeSaved = false;
                            }
                        }
                        String openedBaseName = promptFileName(in, "Enter the name of the list file to open (without .txt)");
                        list = openFile(openedBaseName);
                        currentFileName = openedBaseName;
                        needsToBeSaved = false;
                        System.out.println("Loaded '" + formatFileName(currentFileName) + "'.");
                        break;

                    case "S":
                        currentFileName = promptAndSaveFile(in, list, currentFileName);
                        needsToBeSaved = false;
                        System.out.println("Saved '" + formatFileName(currentFileName) + "'.");
                        break;

                    case "C":
                        if (list.isEmpty()) {
                            System.out.println("The list is already empty.");
                        } else {
                            boolean confirmClear = SafeInput.getYNConfirm(
                                    in, "Are you sure you want to clear all items from the current list?");
                            if (confirmClear) {
                                list.clear();
                                needsToBeSaved = true;
                                System.out.println("Current list cleared.");
                            }
                        }
                        break;

                    case "Q":
                        if (needsToBeSaved) {
                            boolean saveBeforeQuit = SafeInput.getYNConfirm(
                                    in, "You have unsaved changes. Save before quitting?");
                            if (saveBeforeQuit) {
                                currentFileName = promptAndSaveFile(in, list, currentFileName);
                                needsToBeSaved = false;
                                System.out.println("Saved '" + formatFileName(currentFileName) + "'.");
                            } else {
                                System.out.println("Unsaved changes abandoned.");
                            }
                        }
                        done = true;
                        System.out.println("Goodbye!");
                        break;
                }
            } catch (IOException e) {
                System.out.println("File operation error: " + e.getMessage());
            }
        }

        in.close();
    }

    // static NIO support methods


    public static ArrayList<String> openFile(String baseFileName) throws IOException {
        Path filePath = resolveListPath(baseFileName);
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filePath.toAbsolutePath());
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        return new ArrayList<>(lines);
    }


    public static void saveFile(ArrayList<String> list, String baseFileName) throws IOException {
        Path filePath = resolveListPath(baseFileName);
        Path parentDir = filePath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }
        Files.write(filePath, list, StandardCharsets.UTF_8);
    }

  \
    private static String promptAndSaveFile(Scanner in, ArrayList<String> list, String currentFileName) throws IOException {
        String targetBaseName = currentFileName;
        if (targetBaseName == null || targetBaseName.isBlank()) {
            targetBaseName = promptFileName(in, "Enter a filename to save the list (without .txt)");
        }
        saveFile(list, targetBaseName);
        return targetBaseName;
    }

    private static String formatFileName(String baseFileName) {
        String trimmed = baseFileName.trim();
        if (trimmed.toLowerCase().endsWith(FILE_EXTENSION)) {
            return trimmed;
        }
        return trimmed + FILE_EXTENSION;
    }

    private static Path resolveListPath(String baseFileName) {
        return Paths.get(DEFAULT_SAVE_DIR, formatFileName(baseFileName));
    }

    // list editing & display methods

    private static void displayList(ArrayList<String> list) {
        System.out.println("\n==========================================");
        if (list.isEmpty()) {
            System.out.println("The list is currently empty.");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, list.get(i));
            }
        }
        System.out.println("==========================================");
    }

    private static void viewNumberedList(ArrayList<String> list) {
        System.out.println("\n--- Current List ---");
        if (list.isEmpty()) {
            System.out.println("[Empty]");
        } else {
            for (int i = 0; i < list.size(); i++) {
                System.out.printf("[%d] %s%n", i + 1, list.get(i));
            }
        }
        System.out.println("--------------------");
    }

    private static void displayMenu() {
        System.out.println("Menu Options:");
        System.out.println("  A - Add an item to the list");
        System.out.println("  D - Delete an item from the list");
        System.out.println("  I - Insert an item into the list");
        System.out.println("  V - View the list");
        System.out.println("  M - Move an item in the list");
        System.out.println("  O - Open a list file from disk");
        System.out.println("  S - Save the current list file to disk");
        System.out.println("  C - Clear all elements from the current list");
        System.out.println("  Q - Quit the program");
    }

    private static void addItem(Scanner in, ArrayList<String> list) {
        String item = getNonEmptyString(in, "Enter the item to add");
        list.add(item);
        System.out.println("Added item.");
    }

    private static void deleteItem(Scanner in, ArrayList<String> list) {
        viewNumberedList(list);
        int index = SafeInput.getRangedInt(in, "Enter the item number to delete", 1, list.size()) - 1;
        String removed = list.remove(index);
        System.out.println("Removed: \"" + removed + "\"");
    }

    private static void insertItem(Scanner in, ArrayList<String> list) {
        viewNumberedList(list);
        int position = SafeInput.getRangedInt(in, "Enter the position to insert at", 1, list.size() + 1);
        String item = getNonEmptyString(in, "Enter the item to insert");
        list.add(position - 1, item);
        System.out.println("Inserted item at position " + position + ".");
    }

    private static void moveItem(Scanner in, ArrayList<String> list) {
        viewNumberedList(list);
        int fromIndex = SafeInput.getRangedInt(in, "Enter the item number to move", 1, list.size()) - 1;
        int toIndex = SafeInput.getRangedInt(in, "Enter the new position to move it to", 1, list.size()) - 1;

        String itemToMove = list.remove(fromIndex);
        list.add(toIndex, itemToMove);
        System.out.println("Moved \"" + itemToMove + "\" to position " + (toIndex + 1) + ".");
    }


    private static String getMenuChoice(Scanner in, String regexPattern) {
        while (true) {
            System.out.print("Enter menu option: ");
            String input = in.nextLine().trim().toUpperCase();
            if (input.matches(regexPattern)) {
                return input;
            }
            System.out.println("Invalid option. Please choose a valid letter from the menu.");
        }
    }

    private static String getNonEmptyString(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            String input = in.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be blank.");
        }
    }

    private static String promptFileName(Scanner in, String prompt) {
        while (true) {
            String name = getNonEmptyString(in, prompt);
            if (name.toLowerCase().endsWith(FILE_EXTENSION)) {
                name = name.substring(0, name.length() - FILE_EXTENSION.length());
            }
            if (!name.isBlank()) {
                return name.trim();
            }
            System.out.println("Please enter a valid filename.");
        }
    }
}