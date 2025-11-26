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

public class RefeicoesDAO {

    private MongoCollection<Document> collection() {
        MongoDatabase db = MongoConnection.getDatabase();
        return db.getCollection("refeicoes");
    }

    private Refeicao map(Document doc) {
        if (doc == null)
            return null;
        Refeicao r = new Refeicao();
        r.id = doc.getLong("id");
        r.usuario_id = doc.getLong("usuario_id");
        String dia = doc.getString("dia_mes");
        if (dia != null) {
            r.dia_mes = LocalDate.parse(dia);
        }
        String nome = doc.getString("nome");
        if (nome != null) {
            try {
                r.nome = NomeRefeicao.valueOf(nome);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return r;
    }

    private Document toDocument(Refeicao r) {
        return new Document()
                .append("id", r.id)
                .append("usuario_id", r.usuario_id)
                .append("dia_mes", r.dia_mes != null ? r.dia_mes.toString() : null)
                .append("nome", r.nome != null ? r.nome.name() : null);
    }

    public long insert(Refeicao r) throws Exception {
        try {
            if (r.id == null) {
                r.id = MongoSequence.nextId(MongoConnection.getDatabase(), "refeicoes");
            }
            Document doc = toDocument(r);
            collection().insertOne(doc);
            return r.id;
        } catch (MongoException e) {
            throw new Exception("Erro ao inserir refeição: " + e.getMessage(), e);
        }
    }

    public void update(Refeicao r) throws Exception {
        if (r.id == null) {
            throw new Exception("Refeição sem id para update");
        }
        try {
            Document doc = toDocument(r);
            collection().replaceOne(eq("id", r.id), doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao atualizar refeição: " + e.getMessage(), e);
        }
    }

    public boolean delete(long id) throws Exception {
        try {
            DeleteResult res = collection().deleteOne(eq("id", id));
            return res.getDeletedCount() > 0;
        } catch (MongoException e) {
            throw new Exception("Erro ao remover refeição: " + e.getMessage(), e);
        }
    }

    public Refeicao findById(long id) throws Exception {
        try {
            Document doc = collection().find(eq("id", id)).first();
            return map(doc);
        } catch (MongoException e) {
            throw new Exception("Erro ao buscar refeição: " + e.getMessage(), e);
        }
    }

    public List<Refeicao> listByUsuario(long usuarioId) throws Exception {
        try {
            List<Refeicao> out = new ArrayList<>();
            for (Document doc : collection()
                    .find(eq("usuario_id", usuarioId))
                    .sort(ascending("dia_mes", "nome"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar refeições por usuário: " + e.getMessage(), e);
        }
    }

    public List<Refeicao> listByUsuarioAndData(long usuarioId, LocalDate dia) throws Exception {
        try {
            List<Refeicao> out = new ArrayList<>();
            for (Document doc : collection()
                    .find(and(eq("usuario_id", usuarioId), eq("dia_mes", dia.toString())))
                    .sort(ascending("nome"))) {
                out.add(map(doc));
            }
            return out;
        } catch (MongoException e) {
            throw new Exception("Erro ao listar refeições por usuário e dia: " + e.getMessage(), e);
        }
    }
}
