package NutriPlus.controller;

import NutriPlus.connection.*;
import NutriPlus.model.*;
import NutriPlus.mongo.*;
import NutriPlus.reports.*;
import NutriPlus.utils.*;

import com.mongodb.*;
import com.mongodb.client.*;

import java.time.*;
import java.util.*;

import org.bson.*;

import static com.mongodb.client.model.Filters.*;

public class AppController {
    private final UsuariosDAO usuariosDAO = new UsuariosDAO();
    private final AlimentosDAO alimentosDAO = new AlimentosDAO();
    private final RefeicoesDAO refeicoesDAO = new RefeicoesDAO();
    private final ConsumosDAO consumosDAO = new ConsumosDAO();
    private final RegistrosAguaDAO registrosAguaDAO = new RegistrosAguaDAO();
    private final MetasDiariasDAO metasDiariasDAO = new MetasDiariasDAO();
    private final RelatoriosDAO relatoriosDAO = new RelatoriosDAO();
    private final InputUtils in = new InputUtils();

    private Long currentUserId = null;

    public void mostrarSplash() throws Exception {
        long f = alimentosDAO.count();
        long c = consumosDAO.count();
        long w = registrosAguaDAO.count();

        String banner = """
                ###################################################
                #                                                 #
                #                N U T R I P L U S                #
                #                                                 #
                ###################################################
                """;
        System.out.print(banner);
        System.out.printf(
                "# TOTAL DE REGISTROS EXISTENTES%n" +
                        "# 1 - ALIMENTOS:      %d%n" +
                        "# 2 - CONSUMOS:       %d%n" +
                        "# 3 - ÁGUA (logs):    %d%n",
                f, c, w);

        System.out.println("# CRIADO POR: Bruna Santos Soares Aguiar");
        System.out.println("#             Pedro Henrique da Silva Teixeira");
        System.out.println("#             Pedro Henrique Pontes Pereira");
        System.out.println("# DISCIPLINA: Banco de Dados  |  Período: 2025/2");
        System.out.println("# PROFESSOR:  Howard Cruz Roatti");
        System.out.println("###################################################\n");
    }

    public void run() throws Exception {
        escolherOuCriarUsuario();

        boolean running = true;
        while (running) {
            mostrarHome();
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1) Relatórios");
            System.out.println("2) Inserir registros");
            System.out.println("3) Remover registros");
            System.out.println("4) Atualizar registros");
            System.out.println("0) Sair");

            int op = in.askInt("Escolha:", 0, 5);
            switch (op) {
                case 1 -> menuRelatorios();
                case 2 -> menuInserir();
                case 3 -> menuRemover();
                case 4 -> menuAtualizar();
                case 0 -> {
                    System.out.println("Saindo...");
                    running = false;
                }
            }
        }
    }

    private void escolherOuCriarUsuario() throws Exception {
        while (currentUserId == null) {
            long total = usuariosDAO.count();

            if (total == 0) {
                System.out.println("Nenhum usuário cadastrado. Vamos criar o usuário.");
                var u = readUserFromConsole();
                long newId = usuariosDAO.insert(u);
                currentUserId = newId;
                ensureTargets(newId, in.today());
                System.out.println("Usuário criado com sucesso.");
                return;
            }

            List<Usuario> usuarios = usuariosDAO.findAll();
            if (total == 1) {
                Usuario unico = usuarios.get(0);
                currentUserId = unico.id;
                System.out.println("Usuário: " + unico);
                return;
            }
        }
    }

    private Usuario readUserFromConsole() {
        Usuario u = new Usuario();
        u.nome = in.askString("Nome:", 2, 120);
        u.sexo = in.askSexo();
        u.idade = in.askInt("Idade (anos):", 12, 100);
        u.altura_cm = in.askInt("Altura (cm):", 120, 230);
        u.peso_kg = in.askDouble("Peso (kg):", 30.0, 300.0);
        u.atividade = in.askAtividade();
        u.objetivo = in.askObjetivo();

        if (in.askYesNo("Informar % de gordura corporal?")) {
            u.perc_gordura = in.askDouble("% de gordura corporal:", 2.0, 65.0);
        } else {
            u.perc_gordura = null;
        }

        return u;
    }

    private void menuRelatorios() throws Exception {
        boolean stay;
        do {
            System.out.println("\n----- RELATÓRIOS -----");
            System.out.println("1) Calorias por dia");
            System.out.println("2) Água por dia");
            System.out.println("3) Itens de uma refeição");
            System.out.println("0) Voltar");

            int op = in.askInt("Escolha:", 0, 3);
            stay = true;
            switch (op) {
                case 1 -> {
                    if (currentUserId == null) {
                        System.out.println("Nenhum usuário selecionado.");
                        return;
                    }
                    LocalDate from = in.askDate("De (dd/mm/aaaa):");
                    LocalDate to = in.askDate("Até (dd/mm/aaaa):");
                    relatoriosDAO.relatorioCaloriasPorDia(currentUserId, from, to);
                    stay = in.askYesNo("Deseja gerar outro relatório?");
                }
                case 2 -> {
                    if (currentUserId == null) {
                        System.out.println("Nenhum usuário selecionado.");
                        return;
                    }
                    LocalDate from = in.askDate("De (dd/mm/aaaa):");
                    LocalDate to = in.askDate("Até (dd/mm/aaaa):");
                    relatoriosDAO.relatorioAguaPorDia(currentUserId, from, to);
                    stay = in.askYesNo("Deseja gerar outro relatório?");
                }
                case 3 -> {
                    if (currentUserId == null) {
                        System.out.println("Nenhum usuário selecionado.");
                        return;
                    }
                    long refeicao_id = escolherRefeicao(currentUserId);
                    relatoriosDAO.relatorioItensRefeicao(refeicao_id);
                    stay = in.askYesNo("Deseja gerar outro relatório?");
                }
                default -> stay = false;
            }
        } while (stay);
    }

    private void menuInserir() throws Exception {
        boolean stay;
        do {
            System.out.println("\n----- INSERIR REGISTROS -----");
            System.out.println("1) Alimento");
            System.out.println("2) Consumo");
            System.out.println("3) Água");
            System.out.println("0) Voltar");

            int op = in.askInt("Escolha:", 0, 3);
            stay = true;
            switch (op) {
                case 1 -> criarAlimento();
                case 2 -> criarConsumo();
                case 3 -> registrarAgua();
                default -> stay = false;
            }
            if (stay) {
                stay = in.askYesNo("Deseja inserir outro tipo?");
            }
        } while (stay);
    }

    private void menuRemover() throws Exception {
        boolean stay;
        do {
            System.out.println("\n----- REMOVER REGISTROS -----");
            System.out.println("1) Usuário");
            System.out.println("2) Alimento");
            System.out.println("3) Consumo");
            System.out.println("4) Água");
            System.out.println("0) Voltar");

            int op = in.askInt("Escolha:", 0, 4);
            stay = true;
            switch (op) {
                case 1 -> removerUsuarioAtual();
                case 2 -> removerAlimento();
                case 3 -> removerConsumo();
                case 4 -> removerRegistroAgua();
                default -> stay = false;
            }
            if (stay) {
                stay = in.askYesNo("Deseja remover mais?");
            }
        } while (stay);
    }

    private void menuAtualizar() throws Exception {
        boolean stay;
        do {
            System.out.println("\n----- ATUALIZAR REGISTROS -----");
            System.out.println("1) Usuário");
            System.out.println("2) Alimento");
            System.out.println("3) Consumo");
            System.out.println("4) Água");
            System.out.println("0) Voltar");

            int op = in.askInt("Escolha:", 0, 4);
            stay = true;
            switch (op) {
                case 1 -> atualizarUsuario();
                case 2 -> atualizarAlimento();
                case 3 -> atualizarConsumo();
                case 4 -> atualizarRegistroAgua();
                default -> stay = false;
            }
            if (stay) {
                stay = in.askYesNo("Deseja atualizar mais?");
            }
        } while (stay);
    }

    private void mostrarHome() throws Exception {
        if (currentUserId == null) {
            System.out.println("Nenhum usuário selecionado.");
            return;
        }
        long uid = currentUserId;
        LocalDate today = in.today();
        ensureTargets(uid, today);

        var dt = metasDiariasDAO.findByUsuarioAndData(uid, today);
        double kcal = kcalTotal(uid, today);
        double p = macroTotal(uid, today, "prot_g");
        double c = macroTotal(uid, today, "carb_g");
        double g = macroTotal(uid, today, "gord_g");
        int agua = aguaTotal(uid, today);

        System.out.println("\n====================== HOJE ======================");
        System.out.printf("Meta Kcal: %.0f | Consumidos: %.0f | Faltam: %.0f%n", dt.meta_kcal, kcal,
                Math.max(0, dt.meta_kcal - kcal));
        System.out.printf("Proteínas: %.0f/%.0f g | Carbo: %.0f/%.0f g | Gorduras: %.0f/%.0f g%n", p, dt.meta_prot_g, c,
                dt.meta_carb_g, g, dt.meta_gord_g);
        System.out.printf("Água: %d/%d ml%n", agua, dt.meta_agua_ml);
        System.out.println("==================================================");
    }

    private static final class MacroResumo {
        final double kcal;
        final double protG;
        final double carbG;
        final double gordG;

        MacroResumo(double kcal, double protG, double carbG, double gordG) {
            this.kcal = kcal;
            this.protG = protG;
            this.carbG = carbG;
            this.gordG = gordG;
        }
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private MacroResumo calcularMacrosDia(long usuarioId, LocalDate dia) throws Exception {
        double kcal = 0.0;
        double prot = 0.0;
        double carb = 0.0;
        double gord = 0.0;

        java.util.List<Refeicao> refeicoes = refeicoesDAO.listByUsuarioAndData(usuarioId, dia);

        for (Refeicao refeicao : refeicoes) {
            if (refeicao.id == null) {
                continue;
            }

            java.util.List<Consumo> consumos = consumosDAO.listByRefeicao(refeicao.id);

            for (Consumo consumo : consumos) {
                Alimento alimento = alimentosDAO.findById(consumo.alimento_id);
                if (alimento == null) {

                    continue;
                }

                double fator = consumo.quantidade_g / 100.0;

                kcal += alimento.kcal_100g * fator;
                prot += alimento.prot_100g * fator;
                carb += alimento.carb_100g * fator;
                gord += alimento.gord_100g * fator;
            }
        }

        return new MacroResumo(
                round1(kcal),
                round1(prot),
                round1(carb),
                round1(gord));
    }

    private double kcalTotal(long usuarioId, LocalDate dia) throws Exception {
        return calcularMacrosDia(usuarioId, dia).kcal;
    }

    private double macroTotal(long usuarioId, LocalDate dia, String col) throws Exception {
        MacroResumo resumo = calcularMacrosDia(usuarioId, dia);

        return switch (col) {
            case "prot_g" -> resumo.protG;
            case "carb_g" -> resumo.carbG;
            case "gord_g" -> resumo.gordG;
            default -> throw new IllegalArgumentException(
                    "Coluna de macro inválida em macroTotal: " + col);
        };
    }

    private int aguaTotal(long usuarioId, LocalDate dia) throws Exception {
        int total = 0;
        for (RegistroAgua reg : registrosAguaDAO.listByUsuarioAndData(usuarioId, dia)) {
            total += reg.ml;
        }
        return total;
    }

    private void ensureTargets(long usuario_id, LocalDate day) throws Exception {
        var u = usuariosDAO.findById(usuario_id);
        var existing = metasDiariasDAO.findByUsuarioAndData(usuario_id, day);
        if (existing == null) {
            var dt = TDEEUtils.constroeMetaDiaria(u, day);
            metasDiariasDAO.upsert(dt);
        }
    }

    private void criarAlimento() throws Exception {
        Alimento f = new Alimento();
        f.nome = in.askString("Nome do alimento:", 2, 200);
        f.kcal_100g = in.askDouble("Kcal por 100g:", 0.0, 2000.0);
        f.prot_100g = in.askDouble("Proteínas (g/100g):", 0.0, 200.0);
        f.carb_100g = in.askDouble("Carboidratos (g/100g):", 0.0, 200.0);
        f.gord_100g = in.askDouble("Gorduras (g/100g):", 0.0, 200.0);

        long id = alimentosDAO.insert(f);
        System.out.println("Alimento criado com id=" + id);
    }

    private Refeicao obterOuCriarRefeicao(long usuarioId, LocalDate dia, NomeRefeicao nome) throws Exception {

        List<Refeicao> existentesNoDia = refeicoesDAO.listByUsuarioAndData(usuarioId, dia);
        for (Refeicao r : existentesNoDia) {
            if (r.nome == nome) {
                return r;
            }
        }

        Refeicao nova = new Refeicao();
        nova.usuario_id = usuarioId;
        nova.dia_mes = dia;
        nova.nome = nome;

        long id = refeicoesDAO.insert(nova);
        nova.id = id;

        System.out.println("Refeição criada (ID " + id + ").");
        return nova;
    }

    private void criarConsumo() throws Exception {
        if (currentUserId == null) {
            System.out.println("Nenhum usuário selecionado.");
            return;
        }

        do {
            LocalDate dia = in.askDate("Data da refeição (dd/mm/aaaa):");
            NomeRefeicao nomeRef = in.askNomeRefeicao();

            Refeicao ref = obterOuCriarRefeicao(currentUserId, dia, nomeRef);
            System.out.println("Refeição selecionada: " + ref);

            long alimentoId = escolherAlimento();

            double qtd = in.askDouble("Quantidade (g):", 1.0, 2000.0);

            Consumo co = new Consumo();
            co.refeicao_id = ref.id;
            co.alimento_id = alimentoId;
            co.quantidade_g = qtd;
            co.logado_em = LocalDateTime.now();

            long id = consumosDAO.insert(co);
            System.out.println("Consumo criado com id=" + id);

            ensureTargets(currentUserId, ref.dia_mes);

        } while (in.askYesNo("Registrar outro consumo?"));
    }

    private void registrarAgua() throws Exception {
        if (currentUserId == null) {
            System.out.println("Nenhum usuário selecionado.");
            return;
        }
        int ml = in.askInt("Quantidade de água (ml):", 10, 5000);
        RegistroAgua w = new RegistroAgua();
        w.usuario_id = currentUserId;
        w.ml = ml;
        w.logado_em = LocalDateTime.now();
        long id = registrosAguaDAO.insert(w);
        System.out.println("Registro de água criado com id=" + id);
    }

    private long escolherAlimento() throws Exception {
        List<Alimento> lista = alimentosDAO.findAll();
        if (lista.isEmpty()) {
            System.out.println("Nenhum alimento cadastrado.");
            return 0L;
        }
        System.out.println("\nAlimentos cadastrados:");
        for (Alimento f : lista) {
            System.out.println(f);
        }
        return in.askLong("Escolha um alimento pelo id:", 1L, Long.MAX_VALUE);
    }

    private long escolherRefeicao(long usuarioId) throws Exception {
        List<Refeicao> lista = refeicoesDAO.listByUsuario(usuarioId);
        if (lista.isEmpty()) {
            System.out.println("Nenhuma refeição cadastrada.");
            return 0L;
        }
        System.out.println("\nRefeições do usuário:");
        for (Refeicao m : lista) {
            System.out.printf("[%d] %s - %s%n", m.id, m.dia_mes, m.nome);
        }
        return in.askLong("Escolha uma refeição pelo id:", 1L, Long.MAX_VALUE);
    }

    private long escolherConsumo() throws Exception {
        List<Consumo> lista = consumosDAO.findAll();
        if (lista.isEmpty()) {
            System.out.println("Nenhum consumo cadastrado.");
            return 0L;
        }
        System.out.println("\nConsumos cadastrados:");
        for (Consumo co : lista) {
            System.out.printf("[%d] ref=%d alim=%d qtd=%.1f%n",
                    co.id, co.refeicao_id, co.alimento_id, co.quantidade_g);
        }
        return in.askLong("Escolha um consumo pelo id:", 1L, Long.MAX_VALUE);
    }

    private long escolherRegistroAgua() throws Exception {
        List<RegistroAgua> lista = registrosAguaDAO.findAll();
        if (lista.isEmpty()) {
            System.out.println("Nenhum registro de água cadastrado.");
            return 0L;
        }
        System.out.println("\nRegistros de água:");
        for (RegistroAgua w : lista) {
            System.out.printf("[%d] usuario=%d ml=%d em=%s%n",
                    w.id, w.usuario_id, w.ml, w.logado_em);
        }
        return in.askLong("Escolha um registro pelo id:", 1L, Long.MAX_VALUE);
    }

    private void removerUsuarioAtual() throws Exception {
        if (currentUserId == null) {
            System.out.println("Nenhum usuário cadastrado para remover.");
            return;
        }

        long id = currentUserId;
        var u = usuariosDAO.findById(id);
        if (u == null) {
            System.out.println("Usuário não encontrado. Nada a remover.");
            currentUserId = null;
            return;
        }

        System.out.println("Usuário: " + u);
        if (!in.askYesNo("Tem certeza que deseja remover o usuário e TODOS os dados relacionados?")) {
            System.out.println("Cancelado.");
            return;
        }

        removerUsuarioCascata(id);
        System.out.println("Usuário e todos os dados removidos.");
        currentUserId = null;
    }

    private void removerAlimento() throws Exception {
        long id = escolherAlimento();
        if (!in.askYesNo("Tem certeza que deseja remover o alimento (ID " + id + ")?")) {
            System.out.println("Cancelado.");
            return;
        }

        MongoDatabase db = MongoConnection.getDatabase();
        MongoCollection<Document> consumosCol = db.getCollection("consumos");

        long dependentes = consumosCol.countDocuments(eq("alimento_id", id));

        if (dependentes > 0) {
            System.out.println("Existem " + dependentes + " consumos que utilizam este alimento.");
            if (!in.askYesNo("Remover em CASCATA todos os consumos deste alimento?")) {
                System.out.println("Cancelado.");
                return;
            }

            consumosCol.deleteMany(eq("alimento_id", id));
        }

        if (alimentosDAO.delete(id)) {
            if (dependentes > 0) {
                System.out.println("Alimento e consumos relacionados removidos em cascata.");
            } else {
                System.out.println("Alimento removido.");
            }
        } else {
            System.out.println("Nenhum alimento removido (ID não encontrado?).");
        }
    }

    private void removerConsumo() throws Exception {
        long id = escolherConsumo();
        if (!in.askYesNo("Tem certeza que deseja remover o consumo (ID " + id + ")?")) {
            System.out.println("Cancelado.");
            return;
        }
        boolean ok = consumosDAO.delete(id);
        System.out.println(ok ? "Consumo removido." : "Consumo não encontrado.");
    }

    private void removerRegistroAgua() throws Exception {
        long id = escolherRegistroAgua();
        if (!in.askYesNo("Tem certeza que deseja remover o registro de água (ID " + id + ")?")) {
            System.out.println("Cancelado.");
            return;
        }
        boolean ok = registrosAguaDAO.delete(id);
        System.out.println(ok ? "Registro de água removido." : "Registro de água não encontrado.");
    }

    private void atualizarUsuario() throws Exception {
        if (currentUserId == null) {
            System.out.println("Nenhum usuário selecionado.");
            return;
        }
        Usuario u = usuariosDAO.findById(currentUserId);
        if (u == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }
        System.out.println("Usuário: " + u);
        System.out.println("Deixe em branco para manter o valor atual (quando aplicável).");

        String novoNome = in.askOptionalString("Novo nome (ENTER para manter):", 2, 120);
        if (novoNome != null) {
            u.nome = novoNome;
        }
        Character novoSexo = in.askOptionalSexo("Novo sexo (ENTER para manter):");
        if (novoSexo != null) {
            u.sexo = novoSexo;
        }
        Integer idade = in.askOptionalInt("Nova idade (ENTER para manter):", 12, 100);
        if (idade != null) {
            u.idade = idade;
        }
        Integer altura = in.askOptionalInt("Nova altura (cm) (ENTER para manter):", 120, 230);
        if (altura != null) {
            u.altura_cm = altura;
        }
        Double peso = in.askOptionalDouble("Novo peso (kg) (ENTER para manter):", 30.0, 300.0);
        if (peso != null) {
            u.peso_kg = peso;
        }
        NivelAtividade atv = in.askOptionalAtividade("Nova atividade (ENTER para manter):");
        if (atv != null) {
            u.atividade = atv;
        }
        Objetivo obj = in.askOptionalObjetivo("Novo objetivo (ENTER para manter):");
        if (obj != null) {
            u.objetivo = obj;
        }
        Double percGord = in.askOptionalDouble("Novo percentual de gordura (%) (ENTER para manter):", 5.0, 60.0);
        if (percGord != null) {
            u.perc_gordura = percGord;
        }

        usuariosDAO.update(u);
        System.out.println("Usuário atualizado.");
    }

    private void atualizarAlimento() throws Exception {
        long id = escolherAlimento();
        Alimento f = alimentosDAO.findById(id);
        if (f == null) {
            System.out.println("Alimento não encontrado.");
            return;
        }

        System.out.println("Alimento atual: " + f);
        String novoNome = in.askOptionalString("Novo nome (ENTER para manter):", 2, 200);
        if (novoNome != null) {
            f.nome = novoNome;
        }
        Double kcal = in.askOptionalDouble("Nova kcal/100g (ENTER para manter):", 0.0, 2000.0);
        if (kcal != null) {
            f.kcal_100g = kcal;
        }
        Double prot = in.askOptionalDouble("Nova proteína (g/100g) (ENTER para manter):", 0.0, 200.0);
        if (prot != null) {
            f.prot_100g = prot;
        }
        Double carb = in.askOptionalDouble("Novo carbo (g/100g) (ENTER para manter):", 0.0, 200.0);
        if (carb != null) {
            f.carb_100g = carb;
        }
        Double gord = in.askOptionalDouble("Nova gordura (g/100g) (ENTER para manter):", 0.0, 200.0);
        if (gord != null) {
            f.gord_100g = gord;
        }

        alimentosDAO.update(f);
        System.out.println("Alimento atualizado.");
    }

    private void atualizarConsumo() throws Exception {
        long id = escolherConsumo();
        Consumo co = consumosDAO.findById(id);
        if (co == null) {
            System.out.println("Consumo não encontrado.");
            return;
        }

        System.out.printf("Consumo atual: [%d] refeicao=%d alimento=%d qtd=%.1f%n",
                co.id, co.refeicao_id, co.alimento_id, co.quantidade_g);

        Long novaRef = in.askOptionalLong("Nova refeição (id) (ENTER para manter):", 1L, Long.MAX_VALUE);
        if (novaRef != null) {
            co.refeicao_id = novaRef;
        }
        Long novoAlim = in.askOptionalLong("Novo alimento (id) (ENTER para manter):", 1L, Long.MAX_VALUE);
        if (novoAlim != null) {
            co.alimento_id = novoAlim;
        }
        Double qtd = in.askOptionalDouble("Nova quantidade (g) (ENTER para manter):", 1.0, 2000.0);
        if (qtd != null) {
            co.quantidade_g = qtd;
        }

        consumosDAO.update(co);
        System.out.println("Consumo atualizado.");
    }

    private void atualizarRegistroAgua() throws Exception {
        long id = escolherRegistroAgua();
        RegistroAgua w = registrosAguaDAO.findById(id);
        if (w == null) {
            System.out.println("Registro de água não encontrado.");
            return;
        }

        System.out.printf("Registro atual: [%d] usuario=%d ml=%d em=%s%n",
                w.id, w.usuario_id, w.ml, w.logado_em);

        Integer novoMl = in.askOptionalInt("Nova quantidade (ml) (ENTER para manter):", 10, 5000);
        if (novoMl != null) {
            w.ml = novoMl;
        }

        registrosAguaDAO.update(w);
        System.out.println("Registro de água atualizado.");
    }

    private void removerUsuarioCascata(long userId) throws Exception {
        try {
            MongoDatabase db = MongoConnection.getDatabase();

            MongoCollection<Document> refeicoesCol = db.getCollection("refeicoes");
            MongoCollection<Document> consumosCol = db.getCollection("consumos");
            MongoCollection<Document> metasCol = db.getCollection("metas_diarias");
            MongoCollection<Document> aguaCol = db.getCollection("registros_agua");
            MongoCollection<Document> usuariosCol = db.getCollection("usuarios");

            java.util.List<Long> refeicaoIds = new java.util.ArrayList<>();
            for (Document doc : refeicoesCol.find(eq("usuario_id", userId))) {
                Long id = doc.getLong("id");
                if (id != null) {
                    refeicaoIds.add(id);
                }
            }

            if (!refeicaoIds.isEmpty()) {
                consumosCol.deleteMany(in("refeicao_id", refeicaoIds));
            }

            aguaCol.deleteMany(eq("usuario_id", userId));

            metasCol.deleteMany(eq("usuario_id", userId));

            refeicoesCol.deleteMany(eq("usuario_id", userId));

            usuariosCol.deleteOne(eq("id", userId));
        } catch (MongoException e) {
            throw new Exception("Erro ao remover usuário e dados relacionados no MongoDB: " + e.getMessage(), e);
        }
    }
}
