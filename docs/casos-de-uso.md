# Casos de Uso do SGM

**Universidade Federal de Goiás · Instituto de Informática**
**Bacharelado em Engenharia de Software · Programação Orientada a Objetos**
**Prof. Ana Claudia Bastos Loureiro Monção**

Autores: Fernando Cardoso Houara Brêttas · Filipe Campos Batista Matunaga · Gabriel Freitas Brandão

---

## 1. Atores

| Ator | Descrição |
|------|-----------|
| **Coordenador** | Usuário administrativo com acesso total ao sistema. Gerencia cursos, semestres, disciplinas, grades, professores, alunos e turmas. |
| **Professor** | Docente que consulta suas turmas e os alunos matriculados. |
| **Aluno** | Estudante que realiza e cancela matrículas, e consulta sua situação acadêmica. |

O diagrama de casos de uso está disponível no [README principal](README.md#diagrama-0--visão-geral-de-pacotes).

---

## 2. Relação de Casos de Uso × Requisitos

| Caso de Uso | Nome | Ator Principal | Requisitos |
|-------------|------|----------------|------------|
| UC01 | Gerenciar Cursos | Coordenador | RF01 |
| UC02 | Gerenciar Semestres | Coordenador | RF02 |
| UC03 | Gerenciar Disciplinas | Coordenador | RF03 |
| UC04 | Definir Pré-Requisitos | Coordenador | RF04 |
| UC05 | Compor Grade Curricular | Coordenador | RF05 |
| UC06 | Gerenciar Professores | Coordenador | RF06 |
| UC07 | Gerenciar Alunos | Coordenador | RF07 |
| UC08 | Abrir Turma | Coordenador | RF08 |
| UC09 | Fechar Turma | Coordenador | RF08 |
| UC10 | Realizar Matrícula | Aluno | RF09 |
| UC11 | Cancelar Matrícula | Aluno | RF10 |
| UC12 | Consultar Grade Curricular | Coordenador, Aluno | RF11 |
| UC13 | Consultar Carga Horária por Semestre | Coordenador | RF12 |
| UC14 | Consultar Turmas do Professor | Professor | RF13 |
| UC15 | Consultar Matrículas do Aluno | Coordenador, Aluno | RF14 |

---

## 3. Descrição Detalhada dos Casos de Uso

### UC01 — Gerenciar Cursos

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF01 |
| **Descrição** | O coordenador pode cadastrar, editar, listar e excluir cursos. |
| **Pré-condição** | O coordenador está autenticado no sistema. |

**Fluxo Principal — Cadastrar**
1. O coordenador seleciona "Gerenciar Cursos" → "Cadastrar Curso"
2. O sistema solicita: código, nome, carga horária total e modalidade
3. O coordenador informa os dados e confirma
4. O sistema valida os dados (código único, campos obrigatórios, CH > 0)
5. O sistema persiste o curso e exibe confirmação

**Fluxo Alternativo — Editar**
- O coordenador seleciona um curso existente e altera os dados desejados

**Fluxo Alternativo — Excluir**
- O coordenador seleciona um curso existente e confirma a exclusão

**Fluxo de Exceção**
- Se o código já existe, o sistema exibe mensagem de erro e solicita novo código
- Se o curso possui semestres cadastrados, a exclusão é bloqueada (RF15)

**Pós-condição:** O curso foi criado, atualizado ou excluído no banco de dados.

---

### UC02 — Gerenciar Semestres

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF02 |
| **Descrição** | O coordenador gerencia semestres letivos associados a um curso. |
| **Pré-condição** | Ao menos um curso cadastrado. |

**Fluxo Principal — Cadastrar**
1. O coordenador seleciona um curso
2. O sistema solicita: número do semestre, ano e período (1º ou 2º)
3. O coordenador informa os dados e confirma
4. O sistema persiste o semestre e exibe confirmação

**Fluxo de Exceção**
- Se já existe um semestre com o mesmo número para o curso, o sistema informa o conflito

**Pós-condição:** O semestre foi criado, atualizado ou excluído.

---

### UC03 — Gerenciar Disciplinas

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF03 |
| **Descrição** | O coordenador gerencia disciplinas com suas cargas horárias detalhadas. |
| **Pré-condição** | O coordenador está autenticado. |

**Fluxo Principal — Cadastrar**
1. O coordenador seleciona "Gerenciar Disciplinas" → "Cadastrar Disciplina"
2. O sistema solicita: código, nome, CH teórica, CH prática e CH a distância
3. O coordenador informa os dados e confirma
4. O sistema valida (código único, CH total > 0) e persiste

**Fluxo de Exceção**
- Se a disciplina está vinculada à grade curricular, a exclusão é bloqueada (RF15)
- Se código duplicado, o sistema solicita novo valor

**Pós-condição:** A disciplina foi criada, atualizada ou excluída.

---

### UC04 — Definir Pré-Requisitos

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF04 |
| **Descrição** | O coordenador associa disciplinas como pré-requisito de outras. |
| **Pré-condição** | Ao menos duas disciplinas cadastradas. |

**Fluxo Principal**
1. O coordenador seleciona uma disciplina
2. O sistema exibe as disciplinas disponíveis para ser pré-requisito
3. O coordenador seleciona uma ou mais disciplinas e confirma
4. O sistema persiste a relação

**Fluxo de Exceção**
- Se a relação já existe, o sistema ignora e informa

**Pós-condição:** A relação de pré-requisito foi registrada.

---

### UC05 — Compor Grade Curricular

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF05 |
| **Descrição** | O coordenador vincula disciplinas a semestres de um curso, com indicação de obrigatoriedade. |
| **Pré-condição** | Curso, semestres e disciplinas cadastrados. |

**Fluxo Principal**
1. O coordenador seleciona um curso e um semestre
2. O sistema lista as disciplinas disponíveis
3. O coordenador seleciona uma disciplina e indica se é obrigatória
4. O sistema persiste o vínculo

**Fluxo de Exceção**
- Se a disciplina já está na grade daquele semestre, o sistema informa o conflito

**Pós-condição:** A grade curricular do curso está atualizada.

---

### UC06 — Gerenciar Professores

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF06 |
| **Descrição** | O coordenador gerencia o cadastro de professores. |
| **Pré-condição** | O coordenador está autenticado. |

**Fluxo Principal — Cadastrar**
1. O sistema solicita: nome, CPF, e-mail, matrícula funcional, titulação e departamento
2. O coordenador informa os dados e confirma
3. O sistema valida o CPF e persiste o professor

**Fluxo de Exceção**
- CPF inválido → mensagem de erro e nova solicitação
- Professor com turmas ativas → exclusão bloqueada (RF15)

**Pós-condição:** O professor foi criado, atualizado ou excluído.

---

### UC07 — Gerenciar Alunos

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF07 |
| **Descrição** | O coordenador gerencia o cadastro de alunos. |
| **Pré-condição** | Ao menos um curso cadastrado. |

**Fluxo Principal — Cadastrar**
1. O sistema solicita: nome, CPF, e-mail, matrícula acadêmica, período atual e curso
2. O coordenador informa os dados e confirma
3. O sistema valida o CPF e persiste o aluno

**Fluxo de Exceção**
- CPF inválido → mensagem de erro
- Matrícula acadêmica duplicada → mensagem de erro

**Pós-condição:** O aluno foi criado, atualizado ou excluído.

---

### UC08 — Abrir Turma

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF08 |
| **Descrição** | O coordenador cria uma turma associando disciplina, semestre e professor. |
| **Pré-condição** | Disciplina, semestre e professor cadastrados. |

**Fluxo Principal**
1. O coordenador seleciona disciplina, semestre e professor
2. O sistema solicita: código da turma, número de vagas, horário e sala (opcionais)
3. O coordenador confirma
4. O sistema persiste a turma com status ABERTA

**Fluxo de Exceção**
- Vagas ≤ 0 → erro de validação
- Código de turma duplicado → erro de validação

**Pós-condição:** A turma está disponível para matrículas.

---

### UC09 — Fechar Turma

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF08 |
| **Descrição** | O coordenador fecha uma turma, impedindo novas matrículas. |
| **Pré-condição** | A turma está com status ABERTA. |

**Fluxo Principal**
1. O coordenador seleciona uma turma com status ABERTA
2. O coordenador confirma o fechamento
3. O sistema atualiza o status para FECHADA

**Fluxo de Exceção**
- Turma já FECHADA → mensagem informativa

**Pós-condição:** A turma não aceita novas matrículas.

---

### UC10 — Realizar Matrícula

| Campo | Descrição |
|-------|-----------|
| **Ator** | Aluno |
| **Requisito** | RF09 |
| **Descrição** | O aluno realiza matrícula em uma turma, sujeito à verificação de pré-requisitos e vagas. |
| **Pré-condição** | Aluno e turma cadastrados; turma com status ABERTA. |

**Fluxo Principal**
1. O aluno seleciona uma turma disponível
2. O sistema verifica se o aluno já está matriculado naquela turma
3. O sistema verifica se todos os pré-requisitos da disciplina foram cumpridos pelo aluno
4. O sistema verifica se há vagas disponíveis
5. O sistema cria a matrícula com status ATIVA e data atual

**Fluxo de Exceção — Pré-requisito não cumprido**
- O sistema exibe quais disciplinas pré-requisito ainda não foram cursadas e aprovadas
- A matrícula é bloqueada

**Fluxo de Exceção — Turma sem vagas**
- O sistema informa que a turma está lotada e a matrícula não é realizada

**Fluxo de Exceção — Turma fechada**
- O sistema informa que a turma não está aberta para matrículas

**Pós-condição:** A matrícula foi criada com status ATIVA e o número de vagas disponíveis foi decrementado.

---

### UC11 — Cancelar Matrícula

| Campo | Descrição |
|-------|-----------|
| **Ator** | Aluno |
| **Requisito** | RF10 |
| **Descrição** | O aluno cancela uma matrícula ativa. |
| **Pré-condição** | O aluno possui ao menos uma matrícula com status ATIVA. |

**Fluxo Principal**
1. O aluno seleciona uma matrícula ativa
2. O aluno confirma o cancelamento
3. O sistema atualiza o status para CANCELADA
4. A vaga é liberada na turma

**Fluxo de Exceção**
- Matrícula já cancelada → `SgmException` é lançada; sistema exibe mensagem de erro

**Pós-condição:** A matrícula está com status CANCELADA e a vaga foi liberada.

---

### UC12 — Consultar Grade Curricular

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador, Aluno |
| **Requisito** | RF11 |
| **Descrição** | Exibe a grade curricular de um curso organizada por semestre. |
| **Pré-condição** | Curso com grade curricular cadastrada. |

**Fluxo Principal**
1. O usuário seleciona um curso
2. O sistema agrupa as disciplinas da grade por semestre
3. O sistema exibe, para cada semestre: código e nome das disciplinas, CH total e flag de obrigatoriedade

**Pós-condição:** A grade curricular é exibida ao usuário.

---

### UC13 — Consultar Carga Horária por Semestre

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador |
| **Requisito** | RF12 |
| **Descrição** | Exibe o total de horas por semestre (teórico, prático, a distância e total). |
| **Pré-condição** | Curso com grade curricular populada. |

**Fluxo Principal**
1. O coordenador seleciona um curso
2. O sistema calcula, por semestre: soma de CH teórica, prática, a distância e total
3. O sistema exibe o relatório em formato tabular com linha de totais

**Pós-condição:** O relatório de carga horária é exibido.

---

### UC14 — Consultar Turmas do Professor

| Campo | Descrição |
|-------|-----------|
| **Ator** | Professor |
| **Requisito** | RF13 |
| **Descrição** | O professor consulta as turmas em que está alocado. |
| **Pré-condição** | O professor está cadastrado no sistema. |

**Fluxo Principal**
1. O professor (ou coordenador) seleciona um professor
2. O sistema lista as turmas associadas (com disciplina, semestre e status)

**Pós-condição:** A lista de turmas do professor é exibida.

---

### UC15 — Consultar Matrículas do Aluno

| Campo | Descrição |
|-------|-----------|
| **Ator** | Coordenador, Aluno |
| **Requisito** | RF14 |
| **Descrição** | Lista todas as matrículas de um aluno com seu status atual. |
| **Pré-condição** | O aluno está cadastrado no sistema. |

**Fluxo Principal**
1. O usuário seleciona um aluno
2. O sistema lista todas as matrículas (ativas, canceladas e concluídas) com disciplina, turma e status

**Pós-condição:** O histórico de matrículas do aluno é exibido.

---

## 4. Código PlantUML

```plantuml
@startuml SGM-Casos-de-Uso

left to right direction
skinparam packageStyle rectangle

actor Coordenador as C
actor Professor as P
actor Aluno as A

package "Gestão de Estrutura Curricular" {
  usecase "Gerenciar Cursos" as UC01
  usecase "Gerenciar Semestres" as UC02
  usecase "Gerenciar Disciplinas" as UC03
  usecase "Definir Pré-Requisitos" as UC04
  usecase "Compor Grade Curricular" as UC05
}

package "Gestão de Pessoas" {
  usecase "Gerenciar Professores" as UC06
  usecase "Gerenciar Alunos" as UC07
}

package "Gestão de Turmas" {
  usecase "Abrir Turma" as UC08
  usecase "Fechar Turma" as UC09
}

package "Matrículas" {
  usecase "Realizar Matrícula" as UC10
  usecase "Cancelar Matrícula" as UC11
}

package "Consultas e Relatórios" {
  usecase "Consultar Grade Curricular" as UC12
  usecase "Consultar Carga Horária" as UC13
  usecase "Consultar Turmas do Professor" as UC14
  usecase "Consultar Matrículas do Aluno" as UC15
}

C --> UC01
C --> UC02
C --> UC03
C --> UC04
C --> UC05
C --> UC06
C --> UC07
C --> UC08
C --> UC09
C --> UC12
C --> UC13
C --> UC15

A --> UC10
A --> UC11
A --> UC12
A --> UC15

P --> UC14

@enduml
```
