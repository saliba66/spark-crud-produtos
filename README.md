# Spark + PostgreSQL CRUD (Produtos)

Projeto de exemplo do **Exercício 3: Integração Spark** — CRUD simples de produtos usando:
- Java (17+ recomendado)
- Spark Framework (Java)
- Maven
- PostgreSQL (JDBC + HikariCP)
- Formulário HTML (método POST) para **leitura de dados**

## Como rodar

### 1) Requisitos
- Java 17+ (ajuste `maven.compiler.source/target` no `pom.xml` se usar 11)
- Maven 3.8+
- PostgreSQL 13+

### 2) Banco de dados
Crie o banco (ou use Docker). Exemplo local:

```sql
CREATE DATABASE sparkdb;
CREATE USER sparkuser WITH ENCRYPTED PASSWORD 'sparkpass';
GRANT ALL PRIVILEGES ON DATABASE sparkdb TO sparkuser;
```

Depois, dentro do banco `sparkdb`, crie a tabela (ou deixe o app criar automaticamente):

```sql
-- schema.sql (também incluso no projeto)
CREATE TABLE IF NOT EXISTS products (
  id SERIAL PRIMARY KEY,
  name TEXT NOT NULL,
  price NUMERIC(10,2) NOT NULL CHECK (price >= 0)
);
```

### 3) Configure as variáveis de ambiente (ou edite `application.properties`)
O app lê **primeiro** variáveis de ambiente e, se não encontrar, tenta `src/main/resources/application.properties`.

Variáveis esperadas:
```
DB_URL=jdbc:postgresql://localhost:5432/sparkdb
DB_USER=sparkuser
DB_PASSWORD=sparkpass
PORT=4567
```

> Dica: você pode criar um arquivo `.env` local (não commitado) e exportar:
> `export $(grep -v '^#' .env | xargs)`

### 4) Rodar
```bash
mvn clean package
java -jar target/spark-crud-produtos-1.0.0.jar
# ou: mvn exec:java -Dexec.mainClass="app.Main"
```
Acesse: `http://localhost:${PORT-4567}`

### 5) Endpoints principais
- `GET /` → redireciona para `/products`
- `GET /products` → lista produtos (HTML)
- `GET /products/:id` → detalhe (HTML)
- `GET /products/:id/edit` → formulário de edição (HTML preenchido)
- `POST /products` → cria (vindo do formulário **/public/new.html**)
- `POST /products/:id` → atualiza (vindo do form de edição)
- `POST /products/:id/delete` → exclui (botão na lista)

### 6) Formulário HTML (leitura via POST)
Arquivo: `src/main/resources/public/new.html`  
Envio `application/x-www-form-urlencoded` para `/products` com campos `name` e `price`.

---

## Estrutura
```
src/
  main/
    java/
      app/
        Main.java
        db/Database.java
        product/
          Product.java
          ProductDAO.java
          ProductRoutes.java
    resources/
      public/
        new.html
      application.properties (opcional - NÃO commitar credenciais reais)
schema.sql
pom.xml
```

---

## Deploy (opcional)
- Ajuste `PORT` via variável de ambiente (Heroku-like)
- Use `maven-shade-plugin` (já configurado) para gerar JAR executável único

---

## Autoavaliação (preencha ao entregar)
- **Completude**: [0-10] —
- **Clareza do código**: [0-10] —
- **Boas práticas (DAO, pooling, validação)**: [0-10] —
- **Documentação (README, schema, instruções)**: [0-10] —

**Nota sugerida:** —/10