package org.example;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.conversions.Bson;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class MongoDBConsoleApp {

    private final MongoDatabase database;
    private final Scanner scanner;

    public MongoDBConsoleApp(MongoDatabase database) {
        this.database = database;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== MongoDB Консольное приложение ===");

        while (true) {
            printMenu();
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    searchDocuments();
                    break;
                case "2":
                    insertDocument();
                    break;
                case "3":
                    updateDocument();
                    break;
                case "4":
                    deleteDocument();
                    break;
                case "5":
                    findAllDocuments();
                    break;
                case "6":
                    searchWithFilters();
                    break;
                case "7":
                    aggregateDocuments();
                    break;
                case "0":
                    System.out.println("Выход из программы...");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Неверный ввод. Пожалуйста, выберите пункт от 0 до 7");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== МЕНЮ ===");
        System.out.println("1. Поиск документов по ключам");
        System.out.println("2. Добавить новый документ");
        System.out.println("3. Обновить документ");
        System.out.println("4. Удалить документ");
        System.out.println("5. Показать все документы");
        System.out.println("6. Поиск с фильтрами");
        System.out.println("7. Агрегация (подсчет по категориям)");
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    // 1. Поиск по ключам
    private void searchDocuments() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.print("Введите имя поля для поиска: ");
        String fieldName = scanner.nextLine();
        System.out.print("Введите значение для поиска: ");
        String fieldValue = scanner.nextLine();

        Bson filter = Filters.eq(fieldName, fieldValue);
        com.mongodb.client.FindIterable<Document> results = collection.find(filter);

        System.out.println("\nРезультаты поиска:");
        int count = 0;
        for (Document doc : results) {
            System.out.println(doc.toJson());
            count++;
        }
        System.out.println("Найдено документов: " + count);
    }

    // 2. Добавление документа
    private void insertDocument() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        Document doc = new Document();
        System.out.println("Введите поля документа (для завершения введите 'end'):");

        while (true) {
            System.out.print("Имя поля: ");
            String key = scanner.nextLine();
            if (key.equalsIgnoreCase("end")) break;

            System.out.print("Значение: ");
            String value = scanner.nextLine();
            doc.append(key, value);
        }

        try {
            collection.insertOne(doc);
            System.out.println("Документ успешно добавлен! ID: " + doc.getObjectId("_id"));
        } catch (Exception e) {
            System.out.println("Ошибка при добавлении: " + e.getMessage());
        }
    }

    // 3. Обновление документа
    private void updateDocument() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.print("Введите ID документа для обновления: ");
        String id = scanner.nextLine();

        System.out.print("Введите имя поля для обновления: ");
        String fieldName = scanner.nextLine();
        System.out.print("Введите новое значение: ");
        String newValue = scanner.nextLine();

        try {
            Bson filter = Filters.eq("_id", new org.bson.types.ObjectId(id));
            Bson update = Updates.set(fieldName, newValue);

            Document result = collection.findOneAndUpdate(filter, update);
            if (result != null) {
                System.out.println("Документ успешно обновлен!");
                System.out.println("Было: " + result.toJson());
            } else {
                System.out.println("Документ с ID " + id + " не найден");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при обновлении: " + e.getMessage());
        }
    }

    // 4. Удаление документа
    private void deleteDocument() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.print("Введите ID документа для удаления: ");
        String id = scanner.nextLine();

        System.out.print("Подтвердите удаление (y/n): ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            try {
                Bson filter = Filters.eq("_id", new org.bson.types.ObjectId(id));
                Document deleted = collection.findOneAndDelete(filter);

                if (deleted != null) {
                    System.out.println("Документ удален: " + deleted.toJson());
                } else {
                    System.out.println("Документ с ID " + id + " не найден");
                }
            } catch (Exception e) {
                System.out.println("Ошибка при удалении: " + e.getMessage());
            }
        } else {
            System.out.println("Удаление отменено");
        }
    }

    // 5. Показать все документы
    private void findAllDocuments() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.print("Сколько документов показать? (по умолчанию 10): ");
        String limitStr = scanner.nextLine();
        int limit = limitStr.isEmpty() ? 10 : Integer.parseInt(limitStr);

        System.out.println("\nДокументы коллекции '" + collectionName + "':");
        int count = 0;
        for (Document doc : collection.find().limit(limit)) {
            System.out.println((count + 1) + ". " + doc.toJson());
            count++;
        }

        long totalCount = collection.countDocuments();
        System.out.println("\nПоказано " + count + " из " + totalCount + " документов");
    }

    // 6. Поиск с сложными фильтрами
    private void searchWithFilters() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.println("\nДоступные типы фильтров:");
        System.out.println("1. Равенство (field = value)");
        System.out.println("2. Больше чем (field > value)");
        System.out.println("3. Меньше чем (field < value)");
        System.out.println("4. Регулярное выражение (field contains pattern)");
        System.out.print("Выберите фильтр: ");
        String filterType = scanner.nextLine();

        System.out.print("Введите имя поля: ");
        String field = scanner.nextLine();
        System.out.print("Введите значение: ");
        String value = scanner.nextLine();

        Bson filter = null;
        switch (filterType) {
            case "1":
                filter = Filters.eq(field, value);
                break;
            case "2":
                filter = Filters.gt(field, Integer.parseInt(value));
                break;
            case "3":
                filter = Filters.lt(field, Integer.parseInt(value));
                break;
            case "4":
                filter = Filters.regex(field, value, "i");
                break;
            default:
                System.out.println("Неверный тип фильтра");
                return;
        }

        System.out.println("\nРезультаты:");
        for (Document doc : collection.find(filter)) {
            System.out.println(doc.toJson());
        }
    }

    // 7. Агрегация - подсчет документов по категориям
    private void aggregateDocuments() {
        System.out.print("Введите название коллекции: ");
        String collectionName = scanner.nextLine();
        MongoCollection<Document> collection = database.getCollection(collectionName);

        System.out.print("Введите поле для группировки (например: 'category', 'type'): ");
        String groupField = scanner.nextLine();

        System.out.println("\nСтатистика по полю '" + groupField + "':");

        List<Bson> pipeline = new ArrayList<>();
        pipeline.add(Document.parse("{ $group: { _id: '$" + groupField + "', count: { $sum: 1 } } }"));
        pipeline.add(Document.parse("{ $sort: { count: -1 } }"));

        try {
            for (Document result : collection.aggregate(pipeline)) {
                String groupValue = result.get("_id") != null ? result.get("_id").toString() : "null";
                System.out.println(groupValue + ": " + result.getInteger("count") + " документов");
            }
        } catch (Exception e) {
            System.out.println("Ошибка при агрегации: " + e.getMessage());
            System.out.println("Убедитесь, что поле '" + groupField + "' существует в документах");
        }
    }

    // Метод для создания тестовых данных (опционально)
    public void createTestData() {
        MongoCollection<Document> collection = database.getCollection("users");

        Document user1 = new Document("name", "Иван")
                .append("age", 25)
                .append("city", "Москва")
                .append("email", "ivan@example.com");

        Document user2 = new Document("name", "Мария")
                .append("age", 30)
                .append("city", "Санкт-Петербург")
                .append("email", "maria@example.com");

        Document user3 = new Document("name", "Петр")
                .append("age", 28)
                .append("city", "Москва")
                .append("email", "petr@example.com");

        collection.insertMany(List.of(user1, user2, user3));
        System.out.println("Тестовые данные добавлены в коллекцию 'users'");
    }
}