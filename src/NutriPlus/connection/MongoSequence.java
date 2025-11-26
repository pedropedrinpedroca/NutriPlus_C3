package NutriPlus.connection;

import com.mongodb.client.*;
import com.mongodb.client.model.*;

import org.bson.*;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

public final class MongoSequence {

    private MongoSequence() {
    }

    public static long nextId(MongoDatabase db, String name) {
        MongoCollection<Document> counters = db.getCollection("counters");
        Document result = counters.findOneAndUpdate(eq("_id", name), inc("seq", 1),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER).upsert(true));
        if (result == null) {
            return 1L;
        }
        Object seqObj = result.get("seq");
        if (seqObj instanceof Number n) {
            return n.longValue();
        }
        return 1L;
    }
}
