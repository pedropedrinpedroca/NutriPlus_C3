package NutriPlus.connection;

import com.mongodb.client.*;

public final class MongoConnection {

    private static MongoClient client;
    private static MongoDatabase database;

    private MongoConnection() {
    }

    public static synchronized MongoDatabase getDatabase() {
        if (database == null) {
            String uri = getenv("NP_MONGO_URI", "mongodb://127.0.0.1:27017");
            String dbName = getenv("NP_MONGO_DB", "nutriplus");

            client = MongoClients.create(uri);
            database = client.getDatabase(dbName);

            System.out.printf("[MongoConnection] Conectado em %s / banco '%s'%n", uri, dbName);
        }
        return database;
    }

    public static synchronized void close() {
        if (client != null) {
            try {
                client.close();
            } finally {
                client = null;
                database = null;
            }
        }
    }

    private static String getenv(String key, String def) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) {
            return def;
        }
        return v;
    }
}
