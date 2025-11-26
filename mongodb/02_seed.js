use("nutriplus");

db.usuarios.deleteMany({});
db.alimentos.deleteMany({});
db.refeicoes.deleteMany({});
db.consumos.deleteMany({});
db.metas_diarias.deleteMany({});
db.registros_agua.deleteMany({});

db.usuarios.insertMany([
  {
    id: NumberLong(1),
    nome: "Fulano",
    sexo: "M",
    idade: 23,
    altura_cm: 171,
    peso_kg: 96.0,
    atividade: "SED",
    objetivo: "CUT",
    perc_gordura: null
  }
]);

db.counters.updateOne(
  { _id: "usuarios" },
  { $set: { seq: NumberLong(1) } },
  { upsert: true }
);

db.alimentos.insertMany([
  {
    id: NumberLong(1),
    nome: "Arroz branco cozido",
    kcal_100g: 128.0,
    prot_100g: 2.5,
    carb_100g: 28.0,
    gord_100g: 0.3
  },
  {
    id: NumberLong(2),
    nome: "Feijão carioca cozido",
    kcal_100g: 76.0,
    prot_100g: 4.8,
    carb_100g: 13.6,
    gord_100g: 0.5
  },
  {
    id: NumberLong(3),
    nome: "Peito de frango grelhado",
    kcal_100g: 165.0,
    prot_100g: 31.0,
    carb_100g: 0.0,
    gord_100g: 3.6
  },
  {
    id: NumberLong(4),
    nome: "Banana prata",
    kcal_100g: 89.0,
    prot_100g: 1.1,
    carb_100g: 22.8,
    gord_100g: 0.3
  },
  {
    id: NumberLong(5),
    nome: "Ovo de galinha cozido",
    kcal_100g: 155.0,
    prot_100g: 13.0,
    carb_100g: 1.1,
    gord_100g: 11.0
  },
  {
    id: NumberLong(6),
    nome: "Aveia em flocos",
    kcal_100g: 394.0,
    prot_100g: 13.0,
    carb_100g: 67.0,
    gord_100g: 8.0
  },
  {
    id: NumberLong(7),
    nome: "Leite desnatado",
    kcal_100g: 36.0,
    prot_100g: 3.3,
    carb_100g: 5.1,
    gord_100g: 0.1
  }
]);

db.counters.updateOne(
  { _id: "alimentos" },
  { $set: { seq: NumberLong(7) } },
  { upsert: true }
);

db.refeicoes.insertMany([
  {
    id: NumberLong(1),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-11"
  },
  {
    id: NumberLong(2),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-11"
  },
  {
    id: NumberLong(3),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-11"
  },
  {
    id: NumberLong(4),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-12"
  }
]);

db.counters.updateOne(
  { _id: "refeicoes" },
  { $set: { seq: NumberLong(4) } },
  { upsert: true }
);

db.consumos.insertMany([
  {
    id: NumberLong(1),
    refeicao_id: NumberLong(1),
    alimento_id: NumberLong(6),
    quantidade_g: 40.0,
    logado_em: "2025-11-11T07:30:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(2),
    refeicao_id: NumberLong(1),
    alimento_id: NumberLong(7),
    quantidade_g: 200.0,
    logado_em: "2025-11-11T07:31:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(3),
    refeicao_id: NumberLong(2),
    alimento_id: NumberLong(1),
    quantidade_g: 150.0,
    logado_em: "2025-11-11T12:30:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(4),
    refeicao_id: NumberLong(2),
    alimento_id: NumberLong(2),
    quantidade_g: 100.0,
    logado_em: "2025-11-11T12:31:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(5),
    refeicao_id: NumberLong(2),
    alimento_id: NumberLong(3),
    quantidade_g: 120.0,
    logado_em: "2025-11-11T12:32:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(6),
    refeicao_id: NumberLong(3),
    alimento_id: NumberLong(4),
    quantidade_g: 80.0,
    logado_em: "2025-11-11T20:00:00",
    dia: "2025-11-11"
  }
]);

db.consumos.insertMany([
  {
    id: NumberLong(7),
    refeicao_id: NumberLong(4),
    alimento_id: NumberLong(1),
    quantidade_g: 130.0,
    logado_em: "2025-11-12T12:15:00",
    dia: "2025-11-12"
  },
  {
    id: NumberLong(8),
    refeicao_id: NumberLong(4),
    alimento_id: NumberLong(2),
    quantidade_g: 90.0,
    logado_em: "2025-11-12T12:16:00",
    dia: "2025-11-12"
  },
  {
    id: NumberLong(9),
    refeicao_id: NumberLong(4),
    alimento_id: NumberLong(3),
    quantidade_g: 110.0,
    logado_em: "2025-11-12T12:17:00",
    dia: "2025-11-12"
  }
]);

db.counters.updateOne(
  { _id: "consumos" },
  { $set: { seq: NumberLong(9) } },
  { upsert: true }
);

db.metas_diarias.insertMany([
  {
    id: NumberLong(1),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-11",
    tdee_kcal: 2300.0,
    meta_kcal: 2000.0,
    meta_prot_g: 140.0,
    meta_carb_g: 220.0,
    meta_gord_g: 60.0,
    meta_agua_ml: 2500
  },
  {
    id: NumberLong(2),
    usuario_id: NumberLong(1),
    dia_mes: "2025-11-12",
    tdee_kcal: 2300.0,
    meta_kcal: 2000.0,
    meta_prot_g: 140.0,
    meta_carb_g: 220.0,
    meta_gord_g: 60.0,
    meta_agua_ml: 2500
  }
]);

db.counters.updateOne(
  { _id: "metas_diarias" },
  { $set: { seq: NumberLong(2) } },
  { upsert: true }
);

db.registros_agua.insertMany([
  {
    id: NumberLong(1),
    usuario_id: NumberLong(1),
    ml: 300,
    logado_em: "2025-11-11T08:30:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(2),
    usuario_id: NumberLong(1),
    ml: 500,
    logado_em: "2025-11-11T12:00:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(3),
    usuario_id: NumberLong(1),
    ml: 700,
    logado_em: "2025-11-11T18:00:00",
    dia: "2025-11-11"
  },
  {
    id: NumberLong(4),
    usuario_id: NumberLong(1),
    ml: 600,
    logado_em: "2025-11-12T10:00:00",
    dia: "2025-11-12"
  }
]);

db.counters.updateOne(
  { _id: "registros_agua" },
  { $set: { seq: NumberLong(4) } },
  { upsert: true }
);

print(">> [NutriPlus] Dados de seed inseridos com sucesso.");
