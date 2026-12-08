# FinWise

API REST para gerenciamento financeiro pessoal. O projeto permite organizar entradas e saídas, associá-las a categorias e formas de pagamento e manter os dados vinculados a cada usuário.

> **Escopo deste repositório:** o arquivo disponibilizado contém o backend Java/Spring Boot. A interface frontend não está incluída neste repositório/arquivo, portanto este README documenta somente o que foi possível verificar no código da API.

## Objetivo

O Finwise tem como finalidade auxiliar o usuário no controle da própria vida financeira, centralizando:

- Cadastro e autenticação de usuários.
- Registro de receitas e despesas.
- Organização das movimentações por categorias.
- Associação de cada movimentação a uma forma de pagamento.
- Consulta, atualização e exclusão de registros.
- Persistência dos dados em banco de dados relacional.

## Tecnologias utilizadas

| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem da aplicação |
| Spring Boot 4.1.0 | Estrutura principal da API |
| Spring Web MVC | Criação dos endpoints REST |
| Spring Security | Configuração de autenticação e autorização |
| Spring Data JPA / Hibernate | Persistência e mapeamento objeto-relacional |
| MySQL 8 | Banco de dados principal |
| H2 | Banco em memória utilizado nos testes |
| Auth0 java-jwt | Geração e validação de JWT |
| BCrypt | Hash das senhas dos usuários |
| Maven | Gerenciamento de dependências e build |
| Springdoc OpenAPI | Documentação interativa da API no perfil `dev` |
| Lombok | Redução de código repetitivo |
| JUnit 5 / Mockito | Testes automatizados |
| Docker / Docker Compose | Empacotamento e execução em containers |

## Requisitos mínimos

### Para executar localmente

- Java Development Kit (JDK) 21.
- MySQL 8.0 ou compatível.
- Maven 3.9 ou superior. O projeto também contém Maven Wrapper (`mvnw`).
- Git, para clonar o repositório.

### Para executar com Docker

- Docker Engine.
- Docker Compose v2 (comando `docker compose`).

Os requisitos de memória e armazenamento dependem do ambiente e da quantidade de dados. Não há um dimensionamento mínimo de hardware definido pelo projeto.

## Organização do projeto

A aplicação segue uma separação por responsabilidades:

```text
src/
├── main/
│   ├── java/com/project/finwise/
│   │   ├── config/        # Configurações adicionais, como OpenAPI
│   │   ├── controller/    # Endpoints HTTP
│   │   ├── dto/           # Objetos usados na entrada e saída de dados
│   │   ├── exception/     # Exceções e tratamento global de erros
│   │   ├── model/         # Entidades JPA e enums
│   │   ├── repository/    # Acesso ao banco de dados
│   │   ├── security/      # JWT, refresh token e configuração de segurança
│   │   ├── seed/          # Dados iniciais
│   │   ├── service/       # Regras de negócio
│   │   └── FinwiseApplication.java
│   └── resources/
│       ├── certificate/   # Chaves RSA usadas pelo JWT
│       ├── application.properties
│       └── application-dev.properties
└── test/
    ├── java/              # Testes automatizados
    └── resources/
        └── application-test.properties
```

### Responsabilidade das camadas

- **Controller:** recebe as requisições HTTP, encaminha os dados para os serviços e retorna as respostas.
- **DTO:** define os dados aceitos ou retornados pela API, evitando depender diretamente das entidades em todas as operações.
- **Service:** concentra as regras de negócio.
- **Repository:** executa consultas e operações de persistência por meio do Spring Data JPA.
- **Model:** representa as entidades persistidas no banco.
- **Security:** configura a autenticação, validação de JWT e gerenciamento de refresh tokens.
- **Exception:** centraliza exceções da aplicação e sua conversão em respostas HTTP.

## Funcionalidades implementadas

### Usuários

- Cadastro de usuário.
- Verificação de e-mail já cadastrado.
- Armazenamento da senha com BCrypt.
- Busca de usuário pelo identificador.
- Atualização de dados por meio do serviço de usuário.

### Autenticação

- Login com e-mail e senha.
- JWT de acesso assinado com RSA.
- Validação do JWT por meio da chave pública.
- Refresh token persistido no banco.
- Refresh token composto por UUID e hash HMAC.
- Verificação de expiração e revogação do refresh token.
- Cookie `HttpOnly` para transportar o refresh token.

O JWT de acesso utiliza o emissor `login-auth-api` e o e-mail do usuário como `subject`. A duração é configurada por variável de ambiente.

### Categorias

Cada categoria possui nome, tipo e vínculo com um usuário.

Tipos de categoria definidos no código:

- `Monthly`
- `Daily`

Operações disponíveis: criação, listagem por usuário, consulta por identificador, atualização e exclusão.

### Transações

Cada transação contém:

- Descrição.
- Valor (`BigDecimal`).
- Tipo.
- Data.
- Usuário relacionado.
- Categoria.
- Forma de pagamento.

Tipos de transação:

- `Income` — receita/entrada.
- `Expense` — despesa/saída.

O DTO de criação e atualização recebe a data no formato `dd/MM/yyyy`. O valor deve ser maior que zero e aceita até duas casas decimais.

Operações disponíveis: criação, listagem por usuário, consulta por identificador, atualização e exclusão.

### Formas de pagamento

O projeto possui uma entidade para formas de pagamento e um serviço de consulta. Na inicialização, o `PaymentMethodSeed` cadastra os seguintes valores caso ainda não existam:

- Débito
- Cartão de Crédito
- Cartão de Débito
- Pix
- Transferência Bancária

No código disponibilizado, não há um controller REST específico para formas de pagamento.

## Modelo de dados

As principais entidades são:

| Entidade | Finalidade | Relacionamentos principais |
|---|---|---|
| `UserModel` | Armazena os dados do usuário | Possui categorias, transações e refresh token |
| `CategoryModel` | Classifica as movimentações | Pertence a um usuário |
| `TransactionsModel` | Registra receitas e despesas | Relaciona usuário, categoria e forma de pagamento |
| `PaymentMethodModel` | Armazena formas de pagamento | Pode ser referenciada por transações |
| `RefreshTokenModel` | Mantém os refresh tokens | Relaciona-se a um usuário |

O Hibernate está configurado com `spring.jpa.hibernate.ddl-auto=update`, portanto atualiza o esquema do banco conforme os mapeamentos das entidades. Para ambientes de produção, recomenda-se adotar migrations e uma estratégia controlada de evolução do banco.

## Endpoints da API

A aplicação utiliza a porta `8080` por padrão.

### Autenticação — `/auth`

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| POST | `/auth/signing` | Cadastra usuário e retorna JWT e cookie de refresh | Público |
| POST | `/auth/login` | Autentica usuário | Público |
| POST | `/auth/refresh` | Solicita novo JWT usando o cookie `refresh` | Público |
| POST | `/auth/logout` | Executa o fluxo de logout e limpa o cookie | Autenticado pela configuração geral |

### Usuários — `/user`

| Método | Rota | Parâmetro | Descrição |
|---|---|---|---|
| GET | `/user/search` | `id` | Busca usuário pelo identificador |

### Categorias — `/category`

| Método | Rota | Parâmetro/corpo | Descrição |
|---|---|---|---|
| POST | `/category/create` | JSON | Cria uma categoria |
| GET | `/category` | `id_user` | Lista categorias de um usuário |
| GET | `/category/` | `id` | Busca categoria pelo identificador |
| PUT | `/category/update` | JSON | Atualiza uma categoria |
| DELETE | `/category/delete` | Corpo com o ID | Exclui uma categoria |

### Transações — `/transaction`

| Método | Rota | Parâmetro/corpo | Descrição |
|---|---|---|---|
| POST | `/transaction/create` | JSON | Cria uma transação |
| GET | `/transaction` | `id_user` | Lista transações de um usuário |
| GET | `/transaction/` | `id` | Busca transação pelo identificador |
| PUT | `/transaction/update` | JSON | Atualiza uma transação |
| DELETE | `/transaction/delete` | Corpo com o ID | Exclui uma transação |

As rotas e os formatos acima refletem os mapeamentos encontrados no código. Consulte os DTOs para os campos obrigatórios e os tipos aceitos.

### Exemplos de payload

Cadastro (`POST /auth/signing`):

```json
{
  "name": "Nome do usuário",
  "email": "usuario@email.com",
  "password": "SenhaForte!"
}
```

Login (`POST /auth/login`):

```json
{
  "email": "usuario@email.com",
  "password": "SenhaForte!"
}
```

Criação de categoria (`POST /category/create`):

```json
{
  "id_user": 1,
  "name": "Alimentação",
  "type": "Monthly"
}
```

Criação de transação (`POST /transaction/create`):

```json
{
  "description": "Compra no mercado",
  "amount": 150.50,
  "type": "Expense",
  "date": "08/12/2026",
  "id_user": 1,
  "id_category": 1,
  "id_paymentMethod": 1
}
```

Atualização de transação (`PUT /transaction/update`):

```json
{
  "id": 1,
  "description": "Compra no mercado",
  "amount": 145.90,
  "type": "Expense",
  "date": "08/12/2026",
  "id_category": 1,
  "id_paymentMethod": 1
}
```

As respostas são objetos JSON. O formato exato depende do endpoint e da entidade retornada.

## Instalação e execução local

### 1. Clonar o repositório

```bash
git clone <URL_DO_REPOSITORIO>
cd finwise
```

### 2. Configurar o MySQL

Crie um banco de dados:

```sql
CREATE DATABASE finwise;
```

Crie um usuário para a aplicação e conceda acesso ao banco:

```sql
CREATE USER 'finwise_user'@'localhost' IDENTIFIED BY 'sua_senha';
GRANT ALL PRIVILEGES ON finwise.* TO 'finwise_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configurar as variáveis de ambiente

A aplicação lê configurações sensíveis por variáveis de ambiente. Configure-as no ambiente em que a aplicação será iniciada:

```env
DB_USER=finwise_user
DB_PASSWORD=sua_senha

JWT_SECRET=uma_chave_de_configuracao
JWT_EXPIRATION=900
JWT_REFRESH_EXPIRATION=604800
JWT_REFRESH_ALGORITHM=HmacSHA256
JWT_REFRESH_SECRET=uma_chave_secreta_forte
```

Os tempos de expiração são interpretados pelo código como **segundos**. Os valores acima representam 15 minutos para o JWT de acesso e 7 dias para o refresh token.

O arquivo `application.properties` aponta o banco para `localhost:3306/finwise`. Se seu MySQL estiver em outra porta ou endereço, ajuste `spring.datasource.url` no arquivo de configuração ou forneça a configuração equivalente por variável de ambiente do Spring (`SPRING_DATASOURCE_URL`).

### 4. Conferir as chaves RSA

O JWT de acesso utiliza os arquivos:

```text
src/main/resources/certificate/private.pem
src/main/resources/certificate/public.pem
```

A chave privada deve ser mantida em sigilo. Não publique chaves privadas reais em repositórios públicos. Em um ambiente real, gere e configure seu próprio par de chaves e proteja a chave privada por meio de um mecanismo seguro de configuração.

### 5. Compilar e executar

Linux/macOS:

```bash
chmod +x mvnw
./mvnw clean package
./mvnw spring-boot:run
```

Windows:

```powershell
mvnw.cmd clean package
mvnw.cmd spring-boot:run
```

Com Maven instalado, também é possível usar:

```bash
mvn clean package
mvn spring-boot:run
```

A API ficará disponível em:

```text
http://localhost:8080
```

## Perfis e documentação OpenAPI

A configuração OpenAPI está associada ao perfil `dev`. Para iniciar com esse perfil:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No perfil `dev`, a interface Swagger UI fica disponível em:

```text
http://localhost:8080/swagger-ui.html
```

E o documento OpenAPI em:

```text
http://localhost:8080/v3/api-docs
```

No perfil padrão, `springdoc.api-docs.enabled` e `springdoc.swagger-ui.enabled` estão desabilitados.

## Testes

Os testes utilizam JUnit 5, Mockito, Spring Boot Test e H2 em memória.

Para executar todos os testes:

```bash
./mvnw test
```

Para gerar o pacote e executar os testes:

```bash
./mvnw clean verify
```

O perfil de teste está configurado em `src/test/resources/application-test.properties` e utiliza um banco H2 em modo de compatibilidade com MySQL, recriando as tabelas a cada execução.

## Segurança

Os mecanismos identificados no código incluem:

- Senhas armazenadas com BCrypt.
- JWT de acesso assinado com RSA256.
- Verificação do emissor `login-auth-api`.
- Refresh token com UUID e HMAC, validado por comparação segura (`MessageDigest.isEqual`).
- Persistência, expiração e revogação de refresh tokens.
- Cookie de refresh configurado como `HttpOnly`, `SameSite=Lax` e `Path=/`.
- Aplicação configurada como stateless.
- Rotas de login, cadastro e refresh liberadas; demais requisições exigem autenticação.
- CORS configurado para aceitar credenciais e a origem `http://localhost:3000`.

### Recomendações antes de produção

A configuração atual deve passar por revisão antes de ser exposta publicamente:

- Usar HTTPS e configurar `Secure` no cookie de refresh em produção.
- Não versionar `.env`, senhas ou chaves privadas.
- Gerar chaves RSA próprias e armazená-las fora do repositório.
- Restringir CORS às origens reais do frontend.
- Revisar o fluxo de refresh e logout e cobrir os cenários com testes.
- Validar a autorização por proprietário dos recursos: os endpoints de categoria e transação recebem IDs de usuário/registro, então a API deve garantir que o usuário autenticado só consulte ou altere dados que lhe pertencem.
- Substituir `ddl-auto=update` por migrations controladas em produção.
- Desabilitar logs SQL sensíveis em produção.

## Configurações importantes

| Propriedade/variável | Finalidade |
|---|---|
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco |
| `SPRING_DATASOURCE_URL` | URL JDBC, quando fornecida externamente |
| `JWT_SECRET` | Segredo de configuração referenciado pela aplicação |
| `JWT_EXPIRATION` | Validade do JWT de acesso, em segundos |
| `JWT_REFRESH_EXPIRATION` | Validade do refresh token, em segundos |
| `JWT_REFRESH_ALGORITHM` | Algoritmo HMAC usado no refresh token |
| `JWT_REFRESH_SECRET` | Segredo usado para gerar o HMAC do refresh token |
| `APP_PORT` | Porta publicada da API no Compose |
| `MYSQL_PUBLISH_PORT` | Porta publicada do MySQL no host |
| `DB_NAME` | Nome do banco usado pelo Compose |

## Licença

Consulte o arquivo [`LICENSE`](LICENSE) para informações sobre a licença do projeto.
