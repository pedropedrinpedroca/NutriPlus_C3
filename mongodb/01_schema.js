use("nutriplus");

db.usuarios.drop();
db.alimentos.drop();
db.refeicoes.drop();
db.consumos.drop();
db.metas_diarias.drop();
db.registros_agua.drop();
db.counters.drop();

db.createCollection("usuarios");
db.createCollection("alimentos");
db.createCollection("refeicoes");
db.createCollection("consumos");
db.createCollection("metas_diarias");
db.createCollection("registros_agua");
db.createCollection("counters");

db.usuarios.createIndex({ id: NumberLong(1) }, { unique: true });
db.alimentos.createIndex({ id: NumberLong(1) }, { unique: true });
db.refeicoes.createIndex({ id: NumberLong(1) }, { unique: true });
db.consumos.createIndex({ id: NumberLong(1) }, { unique: true });
db.metas_diarias.createIndex({ id: NumberLong(1) }, { unique: true });
db.registros_agua.createIndex({ id: NumberLong(1) }, { unique: true });

db.refeicoes.createIndex({ usuario_id: NumberLong(1), dia_mes: NumberLong(1) });
db.consumos.createIndex({ refeicao_id: NumberLong(1) });
db.consumos.createIndex({ dia: NumberLong(1) });
db.metas_diarias.createIndex({ usuario_id: NumberLong(1), dia_mes: NumberLong(1) }, { unique: true });
db.registros_agua.createIndex({ usuario_id: NumberLong(1), dia: NumberLong(1) });

db.counters.insertMany([
  { _id: "usuarios", seq: NumberLong(0) },
  { _id: "alimentos", seq: NumberLong(0) },
  { _id: "refeicoes", seq: NumberLong(0) },
  { _id: "consumos", seq: NumberLong(0) },
  { _id: "metas_diarias", seq: NumberLong(0) },
  { _id: "registros_agua", seq: NumberLong(0) }
]);

print(">> [NutriPlus] Schema Mongo criado com sucesso.");
