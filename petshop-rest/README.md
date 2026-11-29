# Pet Shop: Web Service REST (Trabalho D)

Servidor REST de um Pet Shop, com o mesmo modelo de **Pets** e **Tutores** do Trabalho B.

**Tecnologias:** Java 21 · Spring Boot 3.5 · JPA/Hibernate · Spring Security + JWT · MariaDB

---

## Como executar

1. Deixe o **MariaDB** rodando em `localhost:3306`.
2. Crie o arquivo `.env` na raiz do projeto, ao lado do `pom.xml`:
   ```
   DB_NAME=petshop
   DB_USER=root
   DB_PASSWORD=sua_senha
   JWT_SECRET=chave_base64_de_64_bytes
   ADMIN_LOGIN=admin
   ADMIN_SENHA=admin123
   ```
   Para gerar a `JWT_SECRET` no PowerShell:
   `[Convert]::ToBase64String([byte[]](1..64 | ForEach-Object { Get-Random -Maximum 256 }))`
3. Rode a classe `PetshopRestApplication`. A API sobe em **http://localhost:8081**.
4. O banco `petshop`, as tabelas e o usuário **admin** são criados automaticamente.
5. Para testar, rode a classe `Client/ClienteRest` com o servidor ligado.

## Estrutura (DAO + MVC)

```
com.petshop
├── PetshopRestApplication   classe principal (também cria o admin)
├── Model/       entidades JPA: Pet, Tutor, Usuario + enums Especie, Papel   → M
├── DAO/         acesso ao banco com EntityManager (GenericDAO + 1 DAO por entidade)
├── Controller/  serviços REST, validação e erros HTTP                         → C
├── Security/    JWT (gera e valida o token) e regras de acesso
└── Client/      ClienteRest: testa toda a API
```

A **View** são as respostas em JSON, geradas a partir das entidades.
O fluxo de uma requisição é **Controller → DAO → banco**.

## Banco de dados

| Tabela | Colunas |
|---|---|
| `pet` | id, nome, peso, idade, especie |
| `tutor` | id, nome, telefone (único), endereco |
| `pet_tutor` | pet_id, tutor_id (relação **N-N**) |
| `usuario` | id, nome, login (único), senha (hash BCrypt), papel |

## Segurança

- `POST /auth/login` com `{"login":"admin","senha":"admin123"}` devolve `{"token":"..."}`.
- Nas rotas protegidas, envie o cabeçalho `Authorization: Bearer <token>`.
- **Consultas (GET) de pets e tutores** são públicas.
- **Insert, update e delete**, e **todos os serviços de usuários**, exigem um usuário com papel **ADMIN**.
- Um usuário **CLIENTE** consegue fazer login, mas recebe **403** ao tentar alterar dados.

## Serviços

### Pets e tutores
| Serviço | Pets | Tutores |
|---|---|---|
| select all | `GET /pets` | `GET /tutores` |
| select by id | `GET /pets/{id}` | `GET /tutores/{id}` |
| insert 🔒 | `POST /pets` | `POST /tutores` |
| update 🔒 | `PUT /pets/{id}` | `PUT /tutores/{id}` |
| delete 🔒 | `DELETE /pets/{id}` | `DELETE /tutores/{id}` |
| select extra 1 | `GET /pets/especie/{ESPECIE}` | `GET /tutores/buscar?nome=` |
| select extra 2 | `GET /pets/buscar?nome=` | `GET /tutores/telefone/{telefone}` |

Vínculo N-N 🔒: `POST /pets/{idPet}/tutores/{idTutor}` cria o vínculo, e `DELETE` na mesma URL remove.

Exemplos de JSON:
- Pet: `{"nome":"Rex","peso":12.5,"idade":3,"especie":"CACHORRO"}`
- Tutor: `{"nome":"Ana","telefone":"47999991111","endereco":"Rua XV, 100"}`

Espécies aceitas, sempre em maiúsculas: CACHORRO, GATO, AVES, ANFIBIOS, ROEDOR, REPTIL, PEIXE, NAO_INFORMADO.

### Usuários 🔒 (somente ADMIN)
| Serviço | URL |
|---|---|
| select all | `GET /usuarios` |
| select by id | `GET /usuarios/{id}` |
| insert | `POST /usuarios`, corpo `{"nome","login","senha","papel"}` |
| update | `PUT /usuarios/{id}` |
| delete | `DELETE /usuarios/{id}` |
| select extra 1 | `GET /usuarios/papel/{ADMIN ou CLIENTE}` |
| select extra 2 | `GET /usuarios/buscar?nome=` |

A senha nunca aparece nas respostas.

## Erros (códigos HTTP)

| Código | Quando |
|---|---|
| 400 | dados inválidos (campo vazio, peso negativo, espécie inexistente, JSON errado) |
| 401 | sem token, token inválido, ou login/senha errados |
| 403 | usuário logado sem permissão (CLIENTE) |
| 404 | registro ou vínculo não encontrado |
| 409 | telefone ou login repetido, ou vínculo já existente |

Exemplo de resposta de erro:
```json
{ "status": 404, "error": "Not Found", "message": "Pet 99 não encontrado", "path": "/pets/99" }
```

## Como o enunciado foi atendido

| Item | Onde |
|---|---|
| a) conexão com o banco | MariaDB (`application.properties` + `.env`) |
| b) relação N-N | `pet` ↔ `tutor` pela tabela `pet_tutor` (`@ManyToMany` em `Pet`) |
| c) DAO + MVC | pacotes `DAO`, `Model` e `Controller`; a view é o JSON |
| d) CRUD em JSON, validado, com erros HTTP | os controllers, com `@Valid` e `ResponseStatusException` |
| e) 2 selects extras por objeto | tabela de serviços acima |
| f) gerenciamento de usuários | `UsuarioController` + `/auth/login` |
| g) insert/update só com autenticação e permissão | JWT + papel ADMIN (`SecurityConfig`) |

## Conferindo no MariaDB

```sql
USE petshop;
SELECT p.nome AS pet, t.nome AS tutor
FROM pet_tutor pt
JOIN pet p   ON p.id = pt.pet_id
JOIN tutor t ON t.id = pt.tutor_id;
```

Para zerar tudo, rode `DROP DATABASE petshop;` com a aplicação parada. Na próxima execução, tudo é recriado.

## Problemas comuns

| Erro no console | Solução |
|---|---|
| `GSS-API authentication exception` ou `Access denied` | O `.env` não foi lido, ou a senha está errada. Em **Run → Edit Configurations**, o **Working directory** precisa ser a pasta do `pom.xml`. |
| `Connection refused` | Inicie o serviço do MariaDB (`services.msc`). |
| `Port 8081 was already in use` | Pare a execução anterior com o ⏹ vermelho. |
| `Could not resolve placeholder 'JWT_SECRET'` | Falta a `JWT_SECRET` no `.env`, ou o `.env` não foi lido (veja a primeira linha). |
| Cliente: `não foi possível conectar` | Suba a `PetshopRestApplication` antes de rodar o cliente. |
