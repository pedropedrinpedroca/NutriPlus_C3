package NutriPlus.mongo;

import NutriPlus.connection.*;
import NutriPlus.model.*;

import com.mongodb.*;
import com.mongodb.client.*;
import com.mongodb.client.result.*;

import org.bson.*;

import java.util.*;

import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.*;

public class UsuariosDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("usuarios");
    }

    private Usuario map(Document doc) {
        if (doc == null)
            return null;
        Usuario u = new Usuario();
        Object idObj = doc.get("id");
        if (idObj instanceof Number n) {
            u.id = n.longValue();
        }
        u.nome = doc.getString("nome");
        String sexoStr = doc.getString("sexo");
        u.sexo = (sexoStr != null && !sexoStr.isEmpty()) ? sexoStr.charAt(0) : 'U';
        u.idade = getInt(doc, "idade");
        u.altura_cm = getInt(doc, "altura_cm");
        u.peso_kg = getDouble(doc, "peso_kg");

        String atv = doc.getString("atividade");
        if (atv != null) {
            try {
                u.atividade = NivelAtividade.valueOf(atv);
            } catch (IllegalArgumentException ignored) {
            }
        }

        String obj = doc.getString("objetivo");
        if (obj != null) {
            try {
                u.objetivo = Objetivo.valueOf(obj);
            } catch (IllegalArgumentException ignored) {
            }
        }

        Object perc = doc.get("perc_gordura");
        if (perc instanceof Number n2) {
            u.perc_gordura = n2.doubleValue();
        }

        return u;
    }

    private Document toDocument(Usuario u) {
        Document d = new Document()
                .append("id", u.id)
                .append("nome", u.nome)
                .append("sexo", String.valueOf(u.sexo))
                .append("idade", u.idade)
                .append("altura_cm", u.altura_cm)
                .append("peso_kg", u.peso_kg)
                .append("atividade", u.atividade != null ? u.atividade.name() : null)
                .append("objetivo", u.objetivo != null ? u.objetivo.name() : null);
        if (u.perc_gordura != null) {
            d.append("perc_gordura", u.perc_gordura);
        }
        return d;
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
            throw new Exception("Erro ao contar usuários: " + e.getMessage(), e);
        }
    }

    public List<Usuario> findAll() throws Exception {
        try {
            List<Usuario> out = new ArrayList<>();
            for (Document doc : collection().find().sort(ascending("id"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar usuários: " + e.getMessage(), e);
        }
    }

    public Usuario findById(long id) throws Exception {
        try {
            Document doc = collection().find(eq("id", id)).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar usuário por id: " + e.getMessage(), e);
        }
    }

    public long insert(Usuario u) throws Exception {
        try {
            if (u.id == null) {
                u.id = MongoSequence.nextId(MongoConnection.getDatabase(), "usuarios");
            }
            Document doc = toDocument(u);
            collection().insertOne(doc);
            return u.id;
        } catch (MongoException e) {
            throw new Exception("Erro ao inserir usuário: " + e.getMessage(), e);
        }
    }

    public void update(Usuario u) throws Exception {
        if (u.id == null) {
            throw new Exception("Usuário sem id para update");
        }
        try {
            Document doc = toDocument(u);
            collection().replaceOne(eq("id", u.id), doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao atualizar usuário: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover usuário: " + e.getMessage(), e);
        }
    }
}
