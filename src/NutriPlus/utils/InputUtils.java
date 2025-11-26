package NutriPlus.utils;

import NutriPlus.model.*;

import java.time.*;
import java.time.format.*;
import java.util.*;

public class InputUtils {

    private final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            .withLocale(new Locale("pt", "BR"));

    public int askInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %d e %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    public Integer askOptionalInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                int v = Integer.parseInt(s);
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %d e %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro ou [ENTER] para manter.");
            }
        }
    }

    public long askLong(String prompt, long min, long max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            try {
                long v = Long.parseLong(s);
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %d e %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    public Long askOptionalLong(String prompt, long min, long max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                long v = Long.parseLong(s);
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %d e %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro ou [ENTER] para manter.");
            }
        }
    }

    public double askDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(s.replace(",", "."));
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %.2f e %.2f.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número (pode usar vírgula ou ponto).");
            }
        }
    }

    public Double askOptionalDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                double v = Double.parseDouble(s.replace(",", "."));
                if (v < min || v > max) {
                    System.out.printf("Valor deve estar entre %.2f e %.2f.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número ou [ENTER] para manter.");
            }
        }
    }

    public String askString(String prompt, int minLen, int maxLen) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.length() < minLen) {
                System.out.printf("Texto muito curto (mínimo %d caracteres).%n", minLen);
                continue;
            }
            if (s.length() > maxLen) {
                System.out.printf("Texto muito longo (máximo %d caracteres).%n", maxLen);
                continue;
            }
            return s;
        }
    }

    public String askOptionalString(String prompt, int minLen, int maxLen) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            if (s.length() < minLen) {
                System.out.printf("Texto muito curto (mínimo %d caracteres).%n", minLen);
                continue;
            }
            if (s.length() > maxLen) {
                System.out.printf("Texto muito longo (máximo %d caracteres).%n", maxLen);
                continue;
            }
            return s;
        }
    }

    public boolean askYesNo(String prompt) {
        while (true) {
            System.out.print(prompt + " [S/N] ");
            String s = sc.nextLine().trim().toUpperCase(Locale.ROOT);
            if (s.equals("S") || s.equals("SIM") || s.equals("Y") || s.equals("YES")) {
                return true;
            }
            if (s.equals("N") || s.equals("NAO") || s.equals("NÃO") || s.equals("NO")) {
                return false;
            }
            System.out.println("Responda com 'S' ou 'N'.");
        }
    }

    public char askSexo() {
        while (true) {
            String s = askString("Sexo (M/F):", 1, 1).toUpperCase(Locale.ROOT);
            if (s.equals("M") || s.equals("F")) {
                return s.charAt(0);
            }
            System.out.println("Digite 'M' ou 'F'.");
        }
    }

    public Character askOptionalSexo(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim().toUpperCase(Locale.ROOT);
            if (s.isEmpty()) {
                return null;
            }
            if (s.equals("M") || s.equals("F")) {
                return s.charAt(0);
            }
            System.out.println("Digite 'M' ou 'F' ou [ENTER] para manter.");
        }
    }

    public LocalDate askDate(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            try {
                return LocalDate.parse(s, DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }

    public LocalDate askOptionalDate(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(s, DATE_FMT);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa, ou [ENTER] para manter.");
            }
        }
    }

    public LocalDate today() {
        return LocalDate.now();
    }

    public NivelAtividade askAtividade() {
        System.out.println("Nível de atividade:");
        System.out.println("1) Sedentário");
        System.out.println("2) Levemente ativo (1–2x/semana)");
        System.out.println("3) Regularmente ativo (3–5x/semana)");
        System.out.println("4) ltamente ativo (6–7x/semana)");
        System.out.println("5) Atleta (2x/dia)");

        int op = askInt("Escolha:", 1, 5);
        return NivelAtividade.values()[op - 1];
    }

    public NivelAtividade askOptionalAtividade(String prompt) {
        System.out.println(prompt);
        System.out.println("[ENTER] para manter o valor atual.");
        System.out.println("1) Sedentário");
        System.out.println("2) Levemente ativo (1–2x/semana)");
        System.out.println("3) Regularmente ativo (3–5x/semana)");
        System.out.println("4) Altamente ativo (6–7x/semana)");
        System.out.println("5) Atleta (2x/dia)");

        while (true) {
            System.out.print("Opção (ou ENTER): ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                int op = Integer.parseInt(s);
                if (op >= 1 && op <= 5) {
                    return NivelAtividade.values()[op - 1];
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Opção inválida. Digite 1-5 ou [ENTER] para manter.");
        }
    }

    public Objetivo askObjetivo() {
        System.out.println("Objetivo:");
        System.out.println("1) Manutenção");
        System.out.println("2) Bulking (ganho de massa)");
        System.out.println("3) Cutting (perda de gordura)");

        int op = askInt("Escolha:", 1, 3);
        return switch (op) {
            case 1 -> Objetivo.MANUT;
            case 2 -> Objetivo.BULK;
            case 3 -> Objetivo.CUT;
            default -> Objetivo.MANUT;
        };
    }

    public Objetivo askOptionalObjetivo(String prompt) {
        System.out.println(prompt);
        System.out.println("[ENTER] para manter o valor atual.");
        System.out.println("1) Manutenção");
        System.out.println("2) Bulking (ganho de massa)");
        System.out.println("3) Cutting (perda de gordura)");

        while (true) {
            System.out.print("Opção (ou ENTER): ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                int op = Integer.parseInt(s);
                return switch (op) {
                    case 1 -> Objetivo.MANUT;
                    case 2 -> Objetivo.BULK;
                    case 3 -> Objetivo.CUT;
                    default -> null;
                };
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Opção inválida. Digite 1-3 ou [ENTER] para manter.");
        }
    }

    public NomeRefeicao askNomeRefeicao() {
        System.out.println("Nome da refeição:");
        System.out.println("1) CAFÉ DA MANHÃ");
        System.out.println("2) ALMOÇO");
        System.out.println("3) JANTAR");
        System.out.println("4) LANCHE");
        System.out.println("5) PRÉ-TREINO");
        System.out.println("6) PÓS-TREINO");
        System.out.println("7) OUTRO");

        int op = askInt("Escolha:", 1, 7);
        return switch (op) {
            case 1 -> NomeRefeicao.CAFEMANHA;
            case 2 -> NomeRefeicao.ALMOCO;
            case 3 -> NomeRefeicao.JANTAR;
            case 4 -> NomeRefeicao.LANCHE;
            case 5 -> NomeRefeicao.PRE;
            case 6 -> NomeRefeicao.POS;
            case 7 -> NomeRefeicao.OUTRO;
            default -> NomeRefeicao.OUTRO;
        };
    }

    public NomeRefeicao askOptionalNomeRefeicao(String prompt) {
        System.out.println(prompt);
        System.out.println("[ENTER] para manter o valor atual.");
        System.out.println("1) CAFÉ DA MANHÃ");
        System.out.println("2) ALMOÇO");
        System.out.println("3) JANTAR");
        System.out.println("4) LANCHE");
        System.out.println("5) PRÉ-TREINO");
        System.out.println("6) PÓS-TREINO");
        System.out.println("7) OUTRO");

        while (true) {
            System.out.print("Opção (ou ENTER): ");
            String s = sc.nextLine().trim();
            if (s.isEmpty()) {
                return null;
            }
            try {
                int op = Integer.parseInt(s);
                return switch (op) {
                    case 1 -> NomeRefeicao.CAFEMANHA;
                    case 2 -> NomeRefeicao.ALMOCO;
                    case 3 -> NomeRefeicao.JANTAR;
                    case 4 -> NomeRefeicao.LANCHE;
                    case 5 -> NomeRefeicao.PRE;
                    case 6 -> NomeRefeicao.POS;
                    case 7 -> NomeRefeicao.OUTRO;
                    default -> null;
                };
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Opção inválida. Digite 1-7 ou [ENTER] para manter.");
        }
    }
}
