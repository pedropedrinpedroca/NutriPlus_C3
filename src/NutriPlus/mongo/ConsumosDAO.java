package NutriPlus.mongo;

import NutriPlus.connection.*;
import NutriPlus.model.*;

import com.mongodb.*;
import com.mongodb.client.*;
import com.mongodb.client.result.*;

import java.time.*;
import java.util.*;

import org.bson.*;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.*;

public class ConsumosDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("consumos");
    }

    private Consumo map(Document doc) {
        if (doc == null)
            return null;
        Consumo c = new Consumo();
        c.id = doc.getLong("id");
        c.refeicao_id = doc.getLong("refeicao_id");
        c.alimento_id = doc.getLong("alimento_id");
        Object q = doc.get("quantidade_g");
        if (q instanceof Number n) {
            c.quantidade_g = n.doubleValue();
        }
        String iso = doc.getString("logado_em");
        if (iso != null) {
            c.logado_em = fromIsoDateTime(iso);
        }
        return c;
    }

    private Document toDocument(Consumo c) {
        Document d = new Document()
                .append("id", c.id)
                .append("refeicao_id", c.refeicao_id)
                .append("alimento_id", c.alimento_id)
                .append("quantidade_g", c.quantidade_g);

        String iso = toIso(c.logado_em);
        if (iso != null) {
            d.append("logado_em", iso);
            d.append("dia", diaFrom(c.logado_em));
        }
        return d;
    }

    private String toIso(LocalDateTime dt) {
        return dt == null ? null : dt.toString();
    }

    private LocalDateTime fromIsoDateTime(String s) {
        return (s == null || s.isBlank()) ? null : LocalDateTime.parse(s);
    }

    private String diaFrom(LocalDateTime dt) {
        return dt == null ? null : dt.toLocalDate().toString();
    }

    public long count() throws Exception {
        try {
            return collection().countDocuments();
        } catch (MongoException e) {
            throw new Exception("Erro ao contar consumos: " + e.getMessage(), e);
        }
    }

    public List<Consumo> listByRefeicao(long refeicaoId) throws Exception {
        try {
            List<Consumo> out = new ArrayList<>();
            for (Document doc : collection().find(eq("refeicao_id", refeicaoId)).sort(ascending("id"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar consumos por refeição: " + e.getMessage(), e);
        }
    }

    public List<Consumo> findAll() throws Exception {
        try {
            List<Consumo> out = new ArrayList<>();
            for (Document doc : collection().find().sort(ascending("id"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar consumos: " + e.getMessage(), e);
        }
    }

    public Consumo findById(long id) throws Exception {
        try {
            Document doc = collection().find(eq("id", id)).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar consumo: " + e.getMessage(), e);
        }
    }

    public long insert(Consumo c) throws Exception {
        try {
            if (c.id == null) {
                c.id = MongoSequence.nextId(MongoConnection.getDatabase(), "consumos");
            }
            if (c.logado_em == null) {
                c.logado_em = LocalDateTime.now();
            }
            Document doc = toDocument(c);
            collection().insertOne(doc);
            return c.id;
        } catch (MongoException e) {
            throw new Exception("Erro ao inserir consumo: " + e.getMessage(), e);
        }
    }

    public void update(Consumo c) throws Exception {
        if (c.id == null) {
            throw new Exception("Consumo sem id para update");
        }
        try {
            if (c.logado_em == null) {
                c.logado_em = LocalDateTime.now();
            }
            Document doc = toDocument(c);
            collection().replaceOne(eq("id", c.id), doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao atualizar consumo: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover consumo: " + e.getMessage(), e);
        }
    }
}
