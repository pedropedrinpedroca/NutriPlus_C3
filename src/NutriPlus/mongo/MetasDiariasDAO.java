package NutriPlus.mongo;

import NutriPlus.connection.*;
import NutriPlus.model.*;

import com.mongodb.*;
import com.mongodb.client.*;
import com.mongodb.client.model.*;
import com.mongodb.client.result.*;

import java.time.*;

import org.bson.*;

import static com.mongodb.client.model.Filters.*;

public class MetasDiariasDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("metas_diarias");
    }

    private MetaDiaria map(Document doc) {
        if (doc == null)
            return null;
        MetaDiaria m = new MetaDiaria();
        m.id = doc.getLong("id");
        m.usuario_id = doc.getLong("usuario_id");
        String dia = doc.getString("dia_mes");
        if (dia != null) {
            m.dia_mes = LocalDate.parse(dia);
        }
        m.tdee_kcal = getDouble(doc, "tdee_kcal");
        m.meta_kcal = getDouble(doc, "meta_kcal");
        m.meta_prot_g = getDouble(doc, "meta_prot_g");
        m.meta_carb_g = getDouble(doc, "meta_carb_g");
        m.meta_gord_g = getDouble(doc, "meta_gord_g");
        m.meta_agua_ml = getInt(doc, "meta_agua_ml");
        return m;
    }

    private Document toDocument(MetaDiaria m) {
        return new Document()
                .append("id", m.id)
                .append("usuario_id", m.usuario_id)
                .append("dia_mes", m.dia_mes != null ? m.dia_mes.toString() : null)
                .append("tdee_kcal", m.tdee_kcal)
                .append("meta_kcal", m.meta_kcal)
                .append("meta_prot_g", m.meta_prot_g)
                .append("meta_carb_g", m.meta_carb_g)
                .append("meta_gord_g", m.meta_gord_g)
                .append("meta_agua_ml", m.meta_agua_ml);
    }

    private double getDouble(Document doc, String field) {
        Object v = doc.get(field);
        if (v instanceof Number n)
            return n.doubleValue();
        return 0.0;
    }

    private int getInt(Document doc, String field) {
        Object v = doc.get(field);
        if (v instanceof Number n)
            return n.intValue();
        return 0;
    }

    public long count() throws Exception {
        try {
            return collection().countDocuments();
        } catch (MongoException e) {
            throw new Exception("Erro ao contar metas diárias: " + e.getMessage(), e);
        }
    }

    public MetaDiaria findByUsuarioAndData(long usuarioId, LocalDate dia) throws Exception {
        try {
            Document doc = collection().find(and(eq("usuario_id", usuarioId), eq("dia_mes", dia.toString()))).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar meta diária por usuário e dia: " + e.getMessage(), e);
        }
    }

    public void upsert(MetaDiaria m) throws Exception {
        try {
            MongoDatabase db = MongoConnection.getDatabase();
            MongoCollection<Document> col = collection();

            if (m.id == null) {
                Document existing = col.find(and(eq("usuario_id", m.usuario_id),
                        eq("dia_mes", m.dia_mes != null ? m.dia_mes.toString() : null))).first();

                if (existing != null) {
                    Object idObj = existing.get("id");
                    if (idObj instanceof Number n) {
                        m.id = n.longValue();
                    }
                }

                if (m.id == null) {
                    m.id = MongoSequence.nextId(db, "metas_diarias");
                }
            }

            Document doc = toDocument(m);
            col.replaceOne(eq("id", m.id), doc, new ReplaceOptions().upsert(true));
        } catch (MongoException e) {
            throw new Exception("Erro ao salvar meta diária: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover meta diária: " + e.getMessage(), e);
        }
    }
}
