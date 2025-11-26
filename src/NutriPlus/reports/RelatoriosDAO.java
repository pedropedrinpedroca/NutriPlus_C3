package NutriPlus.reports;

import NutriPlus.connection.*;

import com.mongodb.*;
import com.mongodb.client.*;

import java.time.*;
import java.util.*;

import org.bson.*;

import static com.mongodb.client.model.Accumulators.*;
import static com.mongodb.client.model.Aggregates.*;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Sorts.*;

public class RelatoriosDAO {

    private MongoDatabase db() {
        return MongoConnection.getDatabase();
    }

    private double getDouble(Document doc, String field) {
        Object v = doc.get(field);
        if (v instanceof Number n) {
            return n.doubleValue();
        }
        return 0.0;
    }

    private int getInt(Document doc, String field) {
        Object v = doc.get(field);
        if (v instanceof Number n) {
            return n.intValue();
        }
        return 0;
    }

    private Exception dataAccessError(String msg, MongoException e) {
        return new Exception(msg + ": " + e.getMessage(), e);
    }

    public void relatorioCaloriasPorDia(long usuario_id, LocalDate from, LocalDate to) throws Exception {
        try {
            MongoCollection<Document> consumos = db().getCollection("consumos");

            String fromStr = from.toString();
            String toStr = to.toString();

            List<org.bson.conversions.Bson> pipeline = new ArrayList<>();

            pipeline.add(lookup("refeicoes", "refeicao_id", "id", "refeicao"));
            pipeline.add(unwind("$refeicao"));

            pipeline.add(match(and(
                    eq("refeicao.usuario_id", usuario_id),
                    gte("dia", fromStr),
                    lte("dia", toStr))));

            pipeline.add(lookup("alimentos", "alimento_id", "id", "alimento"));
            pipeline.add(unwind("$alimento"));

            Document kcalExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.kcal_100g")), 100.0));
            Document protExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.prot_100g")), 100.0));
            Document carbExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.carb_100g")), 100.0));
            Document gordExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.gord_100g")), 100.0));

            pipeline.add(group("$dia",
                    sum("kcal", kcalExpr),
                    sum("prot_g", protExpr),
                    sum("carb_g", carbExpr),
                    sum("gord_g", gordExpr)));

            pipeline.add(sort(ascending("_id")));

            System.out.println("\n----- Calorias por dia -----");
            for (Document doc : consumos.aggregate(pipeline)) {
                String diaStr = doc.getString("_id");
                double kcal = getDouble(doc, "kcal");
                double prot = getDouble(doc, "prot_g");
                double carb = getDouble(doc, "carb_g");
                double gord = getDouble(doc, "gord_g");

                LocalDate dia = LocalDate.parse(diaStr);
                System.out.printf("%s  | kcal: %.1f  P: %.1f g  C: %.1f g  G: %.1f g%n", dia, kcal, prot, carb, gord);
            }
        } catch (MongoException e) {
            throw dataAccessError("Erro ao gerar relatório de calorias por dia", e);
        }
    }

    public void relatorioAguaPorDia(long usuario_id, LocalDate from, LocalDate to) throws Exception {
        try {
            MongoCollection<Document> agua = db().getCollection("registros_agua");

            String fromStr = from.toString();
            String toStr = to.toString();

            List<org.bson.conversions.Bson> pipeline = new ArrayList<>();
            pipeline.add(match(and(
                    eq("usuario_id", usuario_id),
                    gte("dia", fromStr),
                    lte("dia", toStr))));

            pipeline.add(group("$dia", sum("total_ml", "$ml")));
            pipeline.add(sort(ascending("_id")));

            System.out.println("\n----- Água por dia -----");
            for (Document doc : agua.aggregate(pipeline)) {
                String diaStr = doc.getString("_id");
                int totalMl = getInt(doc, "total_ml");
                LocalDate dia = LocalDate.parse(diaStr);
                System.out.printf("%s  | Água: %d ml%n", dia, totalMl);
            }
        } catch (MongoException e) {
            throw dataAccessError("Erro ao gerar relatório de água por dia", e);
        }
    }

    public void relatorioItensRefeicao(long refeicao_id) throws Exception {
        try {
            MongoCollection<Document> consumos = db().getCollection("consumos");

            List<org.bson.conversions.Bson> pipeline = new ArrayList<>();
            pipeline.add(match(eq("refeicao_id", refeicao_id)));

            pipeline.add(lookup("alimentos", "alimento_id", "id", "alimento"));
            pipeline.add(unwind("$alimento"));

            System.out.println("\n----- Itens da refeição -----");
            for (Document doc : consumos.aggregate(pipeline)) {
                long consId = doc.getLong("id");
                double quantidade = getDouble(doc, "quantidade_g");

                Document alimento = (Document) doc.get("alimento");
                String nomeAlimento = alimento.getString("nome");
                double kcal100 = getDouble(alimento, "kcal_100g");

                double kcal = quantidade * kcal100 / 100.0;

                System.out.printf("#%d | %-30s | %.1fg | %.1fkcal%n", consId, nomeAlimento, quantidade, kcal);
            }
        } catch (MongoException e) {
            throw dataAccessError("Erro ao gerar relatório de itens por refeição", e);
        }
    }

    public List<String> relatorioMacrosPorDia(long usuario_id) throws Exception {
        try {
            MongoCollection<Document> consumos = db().getCollection("consumos");

            List<org.bson.conversions.Bson> pipeline = new ArrayList<>();

            pipeline.add(lookup("refeicoes", "refeicao_id", "id", "refeicao"));
            pipeline.add(unwind("$refeicao"));

            pipeline.add(match(eq("refeicao.usuario_id", usuario_id)));

            pipeline.add(lookup("alimentos", "alimento_id", "id", "alimento"));
            pipeline.add(unwind("$alimento"));

            Document kcalExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.kcal_100g")), 100.0));
            Document protExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.prot_100g")), 100.0));
            Document carbExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.carb_100g")), 100.0));
            Document gordExpr = new Document("$divide",
                    List.of(new Document("$multiply", List.of("$quantidade_g", "$alimento.gord_100g")), 100.0));

            pipeline.add(group("$dia",
                    sum("kcal", kcalExpr),
                    sum("prot_g", protExpr),
                    sum("carb_g", carbExpr),
                    sum("gord_g", gordExpr)));

            pipeline.add(sort(ascending("_id")));

            List<String> out = new ArrayList<>();
            for (Document doc : consumos.aggregate(pipeline)) {
                String diaStr = doc.getString("_id");
                double kcal = getDouble(doc, "kcal");
                double prot = getDouble(doc, "prot_g");
                double carb = getDouble(doc, "carb_g");
                double gord = getDouble(doc, "gord_g");
                out.add(String.format("%s | kcal=%.1f P=%.1f C=%.1f G=%.1f", diaStr, kcal, prot, carb, gord));
            }
            return out;
        } catch (MongoException e) {
            throw dataAccessError("Erro ao gerar relatório de macros por dia (lista)", e);
        }
    }

    public List<String> relatorioItensPorRefeicao(long refeicaoId) throws Exception {
        try {
            MongoCollection<Document> consumos = db().getCollection("consumos");

            List<org.bson.conversions.Bson> pipeline = new ArrayList<>();
            pipeline.add(match(eq("refeicao_id", refeicaoId)));

            pipeline.add(lookup("alimentos", "alimento_id", "id", "alimento"));
            pipeline.add(unwind("$alimento"));

            List<String> out = new ArrayList<>();
            for (Document doc : consumos.aggregate(pipeline)) {
                long consId = doc.getLong("id");
                double quantidade = getDouble(doc, "quantidade_g");
                Document alimento = (Document) doc.get("alimento");
                String nomeAlimento = alimento.getString("nome");
                double kcal100 = getDouble(alimento, "kcal_100g");
                double kcal = quantidade * kcal100 / 100.0;

                out.add(String.format("#%d | %s | %.1fg | %.1fkcal", consId, nomeAlimento, quantidade, kcal));
            }
            return out;
        } catch (MongoException e) {
            throw dataAccessError("Erro ao gerar relatório de itens por refeição (lista)", e);
        }
    }
}
