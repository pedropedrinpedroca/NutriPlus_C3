package NutriPlus.mongo;

import NutriPlus.connection.*;
import NutriPlus.model.*;

import com.mongodb.*;
import com.mongodb.client.*;
import com.mongodb.client.result.*;

import java.util.*;

import org.bson.*;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.*;

public class AlimentosDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("alimentos");
    }

    private Alimento map(Document doc) {
        if (doc == null)
            return null;
        Alimento a = new Alimento();
        a.id = doc.getLong("id");
        a.nome = doc.getString("nome");
        a.kcal_100g = getDouble(doc, "kcal_100g");
        a.prot_100g = getDouble(doc, "prot_100g");
        a.carb_100g = getDouble(doc, "carb_100g");
        a.gord_100g = getDouble(doc, "gord_100g");
        return a;
    }

    private Document toDocument(Alimento a) {
        return new Document()
                .append("id", a.id)
                .append("nome", a.nome)
                .append("kcal_100g", a.kcal_100g)
                .append("prot_100g", a.prot_100g)
                .append("carb_100g", a.carb_100g)
                .append("gord_100g", a.gord_100g);
    }

    private double getDouble(Document doc, String field) {
        Object v = doc.get(field);
        if (v instanceof Number n)
            return n.doubleValue();
        return 0.0;
    }

    public long count() throws Exception {
        try {
            return collection().countDocuments();
        } catch (MongoException e) {
            throw new Exception("Erro ao contar alimentos: " + e.getMessage(), e);
        }
    }

    public List<Alimento> findAll() throws Exception {
        try {
            List<Alimento> out = new ArrayList<>();
            for (Document doc : collection().find().sort(ascending("id"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar alimentos: " + e.getMessage(), e);
        }
    }

    public Alimento findById(long id) throws Exception {
        try {
            Document doc = collection().find(eq("id", id)).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar alimento por id: " + e.getMessage(), e);
        }
    }

    public long insert(Alimento a) throws Exception {
        try {
            if (a.id == null) {
                a.id = MongoSequence.nextId(MongoConnection.getDatabase(), "alimentos");
            }
            Document doc = toDocument(a);
            collection().insertOne(doc);
            return a.id;
        } catch (MongoException e) {
            throw new Exception("Erro ao inserir alimento: " + e.getMessage(), e);
        }
    }

    public void update(Alimento a) throws Exception {
        if (a.id == null) {
            throw new Exception("Alimento sem id para update");
        }
        try {
            Document doc = toDocument(a);
            collection().replaceOne(eq("id", a.id), doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao atualizar alimento: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover alimento: " + e.getMessage(), e);
        }
    }
}
