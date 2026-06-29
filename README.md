# SGM — Sistema de Gerenciamento Matricial

Trabalho prático da disciplina de **Programação Orientada a Objetos** — UFG  
Implementado em **Java 21** com **SQLite** como banco de dados embutido.

---

## Sobre o sistema

O SGM é um sistema desktop para gerenciamento acadêmico que cobre:

| Módulo | Funcionalidades |
|---|---|
| Cursos e Semestres | Cadastro, edição, exclusão com integridade referencial |
| Disciplinas | Cadastro, pré-requisitos com **detecção de ciclo (BFS)**, grade curricular |
| Professores e Alunos | Cadastro com validação de CPF |
| Turmas | Abertura, fechamento, controle de vagas |
| Matrículas | Realização com verificação de pré-requisitos, cancelamento, conclusão com nota |
| Relatórios | Grade curricular e carga horária por semestre |

A interface é inteiramente em **JOptionPane** (javax.swing), sem dependências de frameworks externos.

---

## Como executar

### Opção 1 — JAR executável (sem precisar do IntelliJ)

Requer apenas **Java 21+** instalado.

```bash
java -jar dist/SGM.jar
```

O banco de dados (`data/sgm.db`) é criado automaticamente na pasta onde o JAR for executado.

### Opção 2 — Pelo IntelliJ IDEA

1. Abra o projeto (`File → Open → Trabalho_POO`)
2. Aguarde o Maven indexar as dependências
3. Execute `src/main/java/br/ufg/sgm/ui/MainMenu.java` → botão ▶

---

## Dados de demonstração

Ao abrir o sistema, selecione **"9 — Carregar Dados Demo"** para popular o banco com:

- 1 curso · 4 semestres · 8 disciplinas · 5 pré-requisitos
- Grade curricular completa (8 vínculos)
- 3 professores · 3 alunos · 5 turmas · 8 matrículas

Isso permite testar todos os módulos imediatamente, sem precisar cadastrar dados manualmente.

---

## Como compilar e gerar os artefatos

Requer **Java 21** e **Maven 3.8+**.

```bash
# Compilar e rodar os testes
mvn test

# Gerar o JAR executável (em target/SGM.jar)
mvn package -DskipTests

# Gerar o Javadoc (em docs/javadoc/apidocs/index.html)
mvn javadoc:javadoc
```

---

## Testes

28 testes JUnit 4 cobrindo DAOs e serviços com banco em memória (`:memory:`).

```bash
mvn test
```

---

## Estrutura do projeto

```
Trabalho_POO/
├── src/
│   ├── main/java/br/ufg/sgm/
│   │   ├── dao/          # Acesso ao banco (JDBC + SQLite)
│   │   ├── dto/          # Objetos de transferência de dados
│   │   ├── exception/    # Hierarquia de exceções customizadas
│   │   ├── model/        # Entidades de domínio
│   │   ├── service/      # Regras de negócio e integridade
│   │   └── ui/           # Interface JOptionPane
│   └── test/             # Testes JUnit 4
├── docs/
│   └── javadoc/          # Documentação gerada (item O)
├── dist/
│   └── SGM.jar           # JAR executável (item P)
└── pom.xml
```

---

## Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 | Linguagem principal |
| SQLite JDBC | 3.45.3.0 | Banco de dados embutido |
| JUnit | 4.13.2 | Testes automatizados |
| Maven | 3.8+ | Build e gerenciamento de dependências |

---

## Autores

Trabalho desenvolvido por estudantes do curso de Engenharia de Software — UFG, 2025:

- Fernando Cardoso Houara Brêttas
- Filipe Campos Matunaga Batista
- Gabriel Freitas Brandão
