package NutriPlus.utils;

import NutriPlus.model.*;

import java.time.*;

public class TDEEUtils {

    public static double bmrMifflin(Usuario u) {
        double base = 10.0 * u.peso_kg + 6.25 * u.altura_cm - 5.0 * u.idade;
        return (u.sexo == 'M') ? base + 5.0 : base - 161.0;
    }

    public static double tdee(Usuario u) {
        NivelAtividade atv = (u.atividade != null) ? u.atividade : NivelAtividade.SED;
        return bmrMifflin(u) * atv.multiplier;
    }

    public static int metaAguaMl(Usuario u) {
        double ml = u.peso_kg * 35.0;
        return (int) Math.round(ml);
    }

    public static MetaDiaria constroeMetaDiaria(Usuario u, LocalDate dia) {
        double tdee = tdee(u);

        double fatorKcal;
        Objetivo obj = (u.objetivo != null) ? u.objetivo : Objetivo.MANUT;
        switch (obj) {
            case BULK -> fatorKcal = 1.10;
            case CUT -> fatorKcal = 0.80;
            case MANUT -> fatorKcal = 1.00;
            default -> fatorKcal = 1.00;
        }

        double meta_kcal = tdee * fatorKcal;

        double protG = u.peso_kg * 2.0;
        double gordG = u.peso_kg * 1.0;
        double kcalProt = protG * 4.0;
        double kcalGord = gordG * 9.0;
        double restoKcal = Math.max(0.0, meta_kcal - kcalProt - kcalGord);
        double carbG = restoKcal / 4.0;

        MetaDiaria dt = new MetaDiaria();
        dt.dia_mes = dia;
        dt.usuario_id = u.id;
        dt.tdee_kcal = round1(tdee);
        dt.meta_kcal = round1(meta_kcal);
        dt.meta_prot_g = round1(protG);
        dt.meta_carb_g = round1(carbG);
        dt.meta_gord_g = round1(gordG);
        dt.meta_agua_ml = metaAguaMl(u);
        return dt;
    }

    public static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
