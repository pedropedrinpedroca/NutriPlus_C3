# README.md

> **Projeto:** NutriPlus — Sistema nutricional em linha de comando (CLI), com **MongoDB** como banco de dados.
>
> **Disciplina:** Banco de Dados — **Período:** 2025/2
>
> **Professor:** Howard Cruz Roatti
>
> **Equipe:** Bruna Santos Soares Aguiar; Pedro Henrique da Silva Teixeira; Pedro Henrique Pontes Pereira

---

## 1) Sobre o sistema

O **NutriPlus** é um aplicativo de console (linha de comando) para acompanhamento nutricional diário.  
Ele permite:

- Cadastrar usuários com sexo, idade, altura, peso, nível de atividade física e objetivo.
- Calcular automaticamente **BMR (Mifflin-St Jeor)** e **TDEE**, gerando **metas diárias** de:
  - Calorias (kcal)
  - Proteínas, carboidratos e gorduras (em gramas)
  - Consumo de água (em mL)
- Cadastrar **alimentos** com tabela nutricional por 100 g.
- Registrar **refeições** e **consumos** (alimento + quantidade em gramas).
- Registrar **ingestão de água** ao longo do dia.
- Consultar **relatórios** em modo texto, como:
  - Calorias por dia em um intervalo.
  - Água por dia em um intervalo.
  - Itens de uma refeição específica.

Esta é a **versão C3**, que utiliza **MongoDB** (via driver Java) em vez da versão relacional anterior, em atendimento ao edital da disciplina.

---

## 2) Tecnologias utilizadas

- **Linguagem:** Java 17+
- **Banco de dados:** MongoDB Community Server
- **Ferramenta gráfica:** **MongoDB Compass** (para visualização e execução dos scripts `.js`)
- **Driver Java para MongoDB (síncrono):**
  - `bson-5.6.1.jar`
  - `mongodb-driver-core-5.6.1.jar`
  - `mongodb-driver-sync-5.6.1.jar`
- **Interface:** CLI (texto) em terminal
- **Sistema operacional alvo:** Linux (Ubuntu).
  > Em outros sistemas (Windows/macOS) o funcionamento é equivalente, ajustando apenas os comandos de terminal.

---

## 3) Estrutura do projeto

```
NutriPlus/
├─ .vscode/
│  ├─ launch.json
│  └─ settings.json
├─ lib/
│  ├─ bson-5.6.1.jar
│  ├─ mongodb-driver-core-5.6.1.jar
│  └─ mongodb-driver-sync-5.6.1.jar
├─ mysql/
│  ├─ 01_schema.js
│  └─ 02_seed.js
├─ src/
│  └─ NutriPlus/
│     ├─ connection/
│     │  ├─ MongoConnection.java
│     │  └─ MongoSequence.java
│     ├─ controller/
│     │  └─ AppController.java
│     ├─ model/
│     │  ├─ Alimento.java
│     │  ├─ Consumo.java
│     │  ├─ MetaDiaria.java
│     │  ├─ NivelAtividade.java
│     │  ├─ NomeRefeicao.java
│     │  ├─ Objetivo.java
│     │  ├─ Refeicao.java
│     │  ├─ RegistroAgua.java
│     │  └─ Usuario.java
│     ├─ reports/
│     │  └─ RelatoriosDAO.java
│     ├─ mongo/
│     │  ├─ AlimentosDAO.java
│     │  ├─ ConsumosDAO.java
│     │  ├─ MetaDiariasDAO.java
│     │  ├─ RefeicoesDAO.java
│     │  ├─ RegistrosAguaDAO.java
│     │  └─ UsuariosDAO.java
│     ├─ utils/
│     │  ├─ InputUtils.java
│     │  └─ TDEEUtils.java
│     └─ Main.java
├─ nutriplus_er.drawio
├─ nutriplus_er.pdf
├─ nutriplus_er.png
└─ README.md
```

---

## 4) Preparando o ambiente no Linux (Ubuntu)

### 4.1) Instalar o Java 17+

No Ubuntu:

```bash
sudo apt update
sudo apt install openjdk-17-jdk
java -version
```

A saída deve indicar **Java 17** ou superior.

### 4.2) Instalar MongoDB Community Server e MongoDB Compass

1. Acesse o site oficial do MongoDB e baixe:

   * O **MongoDB Community Server** para Ubuntu.
   * O **MongoDB Compass** (interface gráfica).

2. Instale os pacotes `.deb` seguindo o instalador gráfico ou via terminal.

Depois da instalação:

* Verifique se o serviço está ativo:

  ```bash
  sudo systemctl status mongod
  ```

  O status deve indicar `active (running)`.

* Abra o **MongoDB Compass** e conecte-se com a URI padrão:

  ```text
  mongodb://127.0.0.1:27017
  ```

  > Esta é a mesma URI que o sistema utiliza por padrão (`NP_MONGO_URI`).

### 4.3) Criar o banco `nutriplus` com os scripts `.js`

Os scripts da pasta `mongodb/` fazem toda a configuração:

* `01_schema.js` — cria o banco `nutriplus`, coleções, índices e a coleção `counters` (para IDs auto-incrementais).
* `02_seed.js` — insere dados iniciais (usuários de exemplo, alimentos base e alguns registros associados) e ajusta os contadores de IDs.

#### Rodando pelo MongoDB Compass

1. Abra o **MongoDB Compass**.
2. Conecte-se na URI: `mongodb://127.0.0.1:27017`.
3. Vá em **Playgrounds** (ou "New Playground").
4. Abra o arquivo `mongodb/01_schema.js` no editor da sua máquina, copie todo o conteúdo e cole no Playground.
5. Execute o Playground (botão **Run**).

   * Isso vai:

     * Selecionar/criar o banco `nutriplus`.
     * Dropar coleções antigas (se existirem).
     * Criar coleções e índices.
6. Repita o processo com o arquivo `mongodb/02_seed.js` para popular os dados iniciais.
7. No painel esquerdo do Compass, atualize a lista de bancos (`Refresh`) e confira se o banco `nutriplus` aparece com as coleções:

   * `usuarios`
   * `alimentos`
   * `refeicoes`
   * `consumos`
   * `metas_diarias`
   * `registros_agua`
   * `counters`

> Sempre que quiser **resetar** o banco para o estado inicial, basta rodar novamente os dois scripts na ordem `01_schema.js` → `02_seed.js`.

---

## 5) Configurando e executando a aplicação

### 5.1) Variáveis de ambiente

A classe `MongoConnection` lê:

* `NP_MONGO_URI` — URI de conexão com o servidor MongoDB.
* `NP_MONGO_DB` — nome do banco de dados (por padrão, `"nutriplus"`).

Se as variáveis **não** estiverem definidas, a aplicação usa:

* `NP_MONGO_URI` padrão: `mongodb://127.0.0.1:27017`
* `NP_MONGO_DB` padrão: `nutriplus`

Para deixar explícito no Ubuntu:

```bash
export NP_MONGO_URI="mongodb://127.0.0.1:27017"
export NP_MONGO_DB="nutriplus"
```

Você pode colocar essas linhas no `~/.bashrc` ou executar no terminal antes de rodar o sistema.

### 5.2) Rodando pelo VS Code

O projeto inclui uma configuração pronta em `.vscode/launch.json`:

* **Run NutriPlus (MongoDB)**

Basta:

1. Abrir a pasta do projeto no VS Code.
2. Instalar a extensão **Extension Pack for Java** (se ainda não tiver).
3. Selecionar a configuração **“Run NutriPlus (MongoDB)”** e iniciar o debug (`F5`).

Essa configuração já injeta `NP_MONGO_URI` e `NP_MONGO_DB` com os valores padrão.

---

## 6) Vídeo demonstrativo (YouTube)

> **https://youtu.be/**

---

## 7) Dicas e resolução de problemas (MongoDB / Java)

* **Erro de conexão (`MongoTimeoutException` / `Connection refused`)**

  * Verifique se o serviço MongoDB está rodando:

    ```bash
    sudo systemctl status mongod
    ```
  * Confirme a URI de conexão:

    * No Compass e na aplicação, utilize a mesma URI, por exemplo:

      ```text
      mongodb://127.0.0.1:27017
      ```
  * Se estiver usando porta diferente, ajuste `NP_MONGO_URI`.

* **Banco ou coleções não encontrados**

  * Confira no Compass se o banco `nutriplus` existe.
  * Se não existir, rode novamente:

    ```bash
    mongosh < mongodb/01_schema.js
    mongosh < mongodb/02_seed.js
    ```

* **Dados estranhos ou “sujos”**

  * Se você fez muitos testes, pode querer voltar ao estado inicial:

    * Execute novamente `01_schema.js` e `02_seed.js` (isso apaga e recria as coleções).
    * Atenção: isso irá **apagar todos os dados** inseridos manualmente.

* **Problemas de compilação (Java)**

  * Garanta que está usando Java 17+ (`java -version`).
  * Confira se o classpath aponta para `lib/*` na compilação e na execução.
  * Se o terminal não entender `$(find ...)`, certifique-se de estar usando `bash` ou compile pelos recursos do VS Code.

* **Caracteres acentuados estranhos no terminal**

  * Certifique-se de que o terminal está usando **UTF-8**.
  * Em alguns terminais, ajustar a fonte/locale resolve problemas de exibição.

---

## 8) Licença

Projeto para uso **acadêmico/educacional**, desenvolvido como trabalho da disciplina de Banco de Dados.
