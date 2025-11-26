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

public class RegistrosAguaDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("registros_agua");
    }

    private RegistroAgua map(Document doc) {
        if (doc == null)
            return null;
        RegistroAgua r = new RegistroAgua();
        r.id = doc.getLong("id");
        r.usuario_id = doc.getLong("usuario_id");
        Object mlObj = doc.get("ml");
        if (mlObj instanceof Number n) {
            r.ml = n.intValue();
        }
        String iso = doc.getString("logado_em");
        if (iso != null) {
            r.logado_em = fromIsoDateTime(iso);
        }
        return r;
    }

    private Document toDocument(RegistroAgua r) {
        Document d = new Document()
                .append("id", r.id)
                .append("usuario_id", r.usuario_id)
                .append("ml", r.ml);

        String iso = toIso(r.logado_em);
        if (iso != null) {
            d.append("logado_em", iso);
            d.append("dia", diaFrom(r.logado_em));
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
            throw new Exception("Erro ao contar registros de água: " + e.getMessage(), e);
        }
    }

    public List<RegistroAgua> listByUsuarioAndData(long usuarioId, LocalDate dia) throws Exception {
        try {
            List<RegistroAgua> out = new ArrayList<>();
            for (Document doc : collection()
                    .find(and(eq("usuario_id", usuarioId), eq("dia", dia.toString())))
                    .sort(ascending("logado_em"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar registros de água por dia: " + e.getMessage(), e);
        }
    }

    public List<RegistroAgua> findAll() throws Exception {
        try {
            List<RegistroAgua> out = new ArrayList<>();
            for (Document doc : collection().find().sort(ascending("id"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar registros de água: " + e.getMessage(), e);
        }
    }

    public RegistroAgua findById(long id) throws Exception {
        try {
            Document doc = collection().find(eq("id", id)).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar registro de água: " + e.getMessage(), e);
        }
    }

    public long insert(RegistroAgua r) throws Exception {
        try {
            if (r.id == null) {
                r.id = MongoSequence.nextId(MongoConnection.getDatabase(), "registros_agua");
            }
            if (r.logado_em == null) {
                r.logado_em = LocalDateTime.now();
            }
            Document doc = toDocument(r);
            collection().insertOne(doc);
            return r.id;
        } catch (MongoException e) {
            throw new Exception("Erro ao inserir registro de água: " + e.getMessage(), e);
        }
    }

    public void update(RegistroAgua r) throws Exception {
        if (r.id == null) {
            throw new Exception("Registro de água sem id para update");
        }
        try {
            if (r.logado_em == null) {
                r.logado_em = LocalDateTime.now();
            }
            Document doc = toDocument(r);
            collection().replaceOne(eq("id", r.id), doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao atualizar registro de água: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover registro de água: " + e.getMessage(), e);
        }
    }
}
