package org.example;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "fileDB";

    private static GridFSFileManager fileManager;
    private static Scanner scanner;
    public static void main(String[] args) {
//        String connectionString = "mongodb://localhost:27017";
//        String databaseName = "testdb";
//
//        try (MongoClient mongoClient = MongoClients.create(connectionString)) {
//            MongoDatabase database = mongoClient.getDatabase(databaseName);
//
//            System.out.println("Подключение к MongoDB установлено!");
//            System.out.println("База данных: " + databaseName);
//
//            MongoDBConsoleApp app = new MongoDBConsoleApp(database);
//
//            // Опционально: создать тестовые данные
//            System.out.print("Создать тестовые данные? (y/n): ");
//            Scanner scanner = new Scanner(System.in);
//            if (scanner.nextLine().equalsIgnoreCase("y")) {
//                app.createTestData();
//            }
//
//            // Запуск основного приложения
//            app.start();
//
//        } catch (Exception e) {
//            System.err.println("Ошибка подключения к MongoDB: " + e.getMessage());
//            e.printStackTrace();
//        }
        scanner = new Scanner(System.in);
        try {
            fileManager = new GridFSFileManager(CONNECTION_STRING, DATABASE_NAME);
            boolean exit = false;
            while (!exit) {
                printMenu();
                int choice = readIntInput("Выберите действие: ");
                switch (choice) {
                    case 1 -> uploadFile();
                    case 2 -> downloadFile();
                    case 3 -> listFiles();
                    case 4 -> searchFiles();
                    case 5 -> deleteFile();
                    case 0 -> {
                        exit = true;
                        System.out.println("Завершение работы.");
                    }
                    default -> System.out.println("Неверный ввод. Попробуйте снова.");
                }
            }
        } catch (RuntimeException e) {
            System.err.println("Критическая ошибка: " + e.getMessage());
        } finally {
            if (fileManager != null) fileManager.close();
            if (scanner != null) scanner.close();
        }
    }

    private static void printMenu() {
        System.out.println("\nУправление файлами в MongoDB GridFS");
        System.out.println("1. Загрузить файл");
        System.out.println("2. Выгрузить файл");
        System.out.println("3. Показать все файлы");
        System.out.println("4. Поиск файлов по имени");
        System.out.println("5. Удалить файл");
        System.out.println("0. Выход");
    }

    private static void uploadFile() {
        System.out.print("Введите путь к локальному файлу: ");
        String localPath = scanner.nextLine().trim();
        System.out.print("Введите имя для хранения в базе данных: ");
        String storageName = scanner.nextLine().trim();
        System.out.print("Перезаписать, если файл с таким именем уже существует? (y/n): ");
        String answer = scanner.nextLine().trim().toLowerCase();
        boolean overwrite = answer.equals("y") || answer.equals("yes");

        try {
            fileManager.uploadFile(localPath, storageName, overwrite);
        } catch (FileNotFoundException e) {
            System.err.println("Ошибка: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.err.println("Ошибка: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка при загрузке: " + e.getMessage());
        }
    }

    private static void downloadFile() {
        System.out.print("Введите имя файла в базе данных: ");
        String storageName = scanner.nextLine().trim();
        System.out.print("Введите локальный путь для сохранения (включая имя файла): ");
        String localDest = scanner.nextLine().trim();

        try {
            fileManager.downloadFile(storageName, localDest);
        } catch (FileNotFoundException e) {
            System.err.println("Ошибка: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Неожиданная ошибка при выгрузке: " + e.getMessage());
        }
    }

    private static void listFiles() {
        try {
            List<GridFSFileManager.FileInfo> files = fileManager.listFiles();
            if (files.isEmpty()) {
                System.out.println("В базе данных нет ни одного файла.");
            } else {
                System.out.println("Список файлов в базе данных:");
                for (GridFSFileManager.FileInfo file : files) {
                    System.out.println(file);
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при получении списка файлов: " + e.getMessage());
        }
    }

    private static void searchFiles() {
        System.out.print("Введите имя файла (или его часть) для поиска: ");
        String pattern = scanner.nextLine().trim();
        if (pattern.isEmpty()) {
            System.out.println("Поисковый запрос не может быть пустым.");
            return;
        }
        try {
            List<GridFSFileManager.FileInfo> results = fileManager.searchFilesByName(pattern);
            if (results.isEmpty()) {
                System.out.println("Файлы, соответствующие запросу '" + pattern + "', не найдены.");
            } else {
                System.out.println("Найденные файлы:");
                for (GridFSFileManager.FileInfo file : results) {
                    System.out.println(file);
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при поиске: " + e.getMessage());
        }
    }

    private static void deleteFile() {
        System.out.print("Введите имя файла для удаления: ");
        String storageName = scanner.nextLine().trim();
        try {
            boolean deleted = fileManager.deleteFile(storageName);
            if (deleted) {
                System.out.println("Файл '" + storageName + "' успешно удалён.");
            } else {
                System.out.println("Файл с именем '" + storageName + "' не найден.");
            }
        } catch (Exception e) {
            System.err.println("Ошибка при удалении: " + e.getMessage());
        }
    }

    private static int readIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Пожалуйста, введите число: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // очистка буфера
        return value;
    }
}