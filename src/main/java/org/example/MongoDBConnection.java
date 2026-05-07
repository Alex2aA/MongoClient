package org.example;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class MongoDBConnection {
    private static final MongoClient client = MongoClients.create("mongodb://localhost:27017");
    public static MongoClient getClient() {
        return client;
    }
}
