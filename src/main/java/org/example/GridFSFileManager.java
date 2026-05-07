package org.example;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class GridFSFileManager {
    private final MongoClient mongoClient;
    private final MongoDatabase database;
    private final GridFSBucket gridFSBucket;

    public GridFSFileManager(String connectionString, String databaseName) {
        try {
            this.mongoClient = MongoClients.create(connectionString);
            this.database = mongoClient.getDatabase(databaseName);
            this.gridFSBucket = GridFSBuckets.create(database, "fs");
            System.out.println("Подключение к MongoDB установлено.");
        } catch (MongoException e) {
            throw new RuntimeException("Ошибка подключения к базе данных: " + e.getMessage(), e);
        }
    }

    // Загрузка файла с возможностью перезаписи
    public void uploadFile(String localFilePath, String storageName, boolean overwrite) throws IOException {
        Path path = Paths.get(localFilePath);
        if (!Files.exists(path)) {
            throw new FileNotFoundException("Локальный файл не найден: " + localFilePath);
        }

        GridFSFile existing = findFileByName(storageName);
        if (existing != null) {
            if (overwrite) {
                deleteFile(storageName);
                System.out.println("Файл с именем '" + storageName + "' существовал и был удалён (перезапись).");
            } else {
                throw new IllegalStateException("Файл с именем '" + storageName + "' уже существует. Используйте перезапись.");
            }
        }

        try (InputStream inputStream = new FileInputStream(localFilePath)) {
            GridFSUploadOptions options = new GridFSUploadOptions()
                    .chunkSizeBytes(1048576) // 1MB
                    .metadata(new Document("type", "file"));
            ObjectId fileId = gridFSBucket.uploadFromStream(storageName, inputStream, options);
            System.out.printf("Файл загружен. ID: %s, Имя: %s%n", fileId.toHexString(), storageName);
        }
    }

    // Выгрузка файла по имени
    public void downloadFile(String storageName, String localDestinationPath) throws IOException {
        GridFSFile file = findFileByName(storageName);
        if (file == null) {
            throw new FileNotFoundException("Файл с именем '" + storageName + "' не найден в базе данных.");
        }

        Path destPath = Paths.get(localDestinationPath);
        Files.createDirectories(destPath.getParent());

        try (OutputStream outputStream = new FileOutputStream(localDestinationPath)) {
            gridFSBucket.downloadToStream(file.getObjectId(), outputStream);
            System.out.printf("Файл '%s' успешно сохранён в '%s'%n", storageName, localDestinationPath);
        }
    }

    // Получение списка всех файлов
    public List<FileInfo> listFiles() {
        List<FileInfo> files = new ArrayList<>();
        for (GridFSFile file : gridFSBucket.find()) {
            files.add(new FileInfo(file));
        }
        return files;
    }

    // Поиск файлов по имени (частичное совпадение, без учёта регистра)
    public List<FileInfo> searchFilesByName(String namePattern) {
        List<FileInfo> result = new ArrayList<>();
        // Используем регулярное выражение для поиска
        Document filter = new Document("filename", new Document("$regex", namePattern).append("$options", "i"));
        for (GridFSFile file : gridFSBucket.find(filter)) {
            result.add(new FileInfo(file));
        }
        return result;
    }

    // Удаление файла по имени
    public boolean deleteFile(String storageName) {
        GridFSFile file = findFileByName(storageName);
        if (file == null) {
            return false;
        }
        gridFSBucket.delete(file.getObjectId());
        return true;
    }

    private GridFSFile findFileByName(String filename) {
        return gridFSBucket.find(new Document("filename", filename)).first();
    }

    // Закрытие соединения
    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("Соединение с MongoDB закрыто.");
        }
    }

    // Класс для представления информации о файле
    public static class FileInfo {
        private final String id;
        private final String filename;
        private final long size;
        private final String uploadDate;

        public FileInfo(GridFSFile file) {
            this.id = file.getObjectId().toHexString();
            this.filename = file.getFilename();
            this.size = file.getLength();
            this.uploadDate = file.getUploadDate() != null ? file.getUploadDate().toString() : "неизвестно";
        }

        public String getId() { return id; }
        public String getFilename() { return filename; }
        public long getSize() { return size; }
        public String getUploadDate() { return uploadDate; }

        @Override
        public String toString() {
            return String.format("ID: %s | Имя: %s | Размер: %d байт | Дата загрузки: %s",
                    id, filename, size, uploadDate);
        }
    }
}