# Classes Conceituais do SGM

**Universidade Federal de Goiás · Instituto de Informática**
**Bacharelado em Engenharia de Software · Programação Orientada a Objetos**
**Prof. Ana Claudia Bastos Loureiro Monção**

Autores: Fernando Cardoso Houara Brêttas · Filipe Campos Batista Matunaga · Gabriel Freitas Brandão

---

## 1. Visão Geral

O modelo de domínio do SGM é organizado em três eixos:

- **Hierarquia de pessoas** — `Pessoa` (abstrata) é especializada em `Coordenador`, `Professor` e `Aluno`
- **Estrutura curricular** — `Curso` → `Semestre` → `GradeCurricular` → `Disciplina` (com auto-relacionamento de pré-requisitos)
- **Operação do sistema** — `Turma` conecta `Disciplina` + `Semestre` + `Professor`; `Matrícula` conecta `Aluno` + `Turma`

O diagrama de classes está disponível no [README principal](README.md#diagrama-1--modelo-de-domínio).

---

## 2. Classes Identificadas

| Classe | Pacote | Tipo | Responsabilidade principal |
|--------|--------|------|---------------------------|
| `Pessoa` | `model.pessoa` | Abstrata | Base para as três categorias de usuário |
| `Coordenador` | `model.pessoa` | Concreta | Usuário administrativo com acesso total |
| `Professor` | `model.pessoa` | Concreta | Docente vinculado a turmas |
| `Aluno` | `model.pessoa` | Concreta | Estudante que se matricula em turmas |
| `Curso` | `model.academico` | Concreta | Programa de graduação |
| `Semestre` | `model.academico` | Concreta | Período letivo de um curso |
| `Disciplina` | `model.academico` | Concreta | Componente curricular com carga horária |
| `GradeCurricular` | `model.academico` | Associação | Vínculo entre Disciplina e Semestre (+ obrigatoriedade) |
| `Turma` | `model.academico` | Concreta | Oferta de uma disciplina em um semestre por um professor |
| `Matrícula` | `model.academico` | Associação | Vínculo entre Aluno e Turma; registra nota e frequência |

---

## 3. Descrição Detalhada das Classes

### 3.1 Pessoa _(abstrata)_

Superclasse de todas as pessoas do sistema. Concentra os atributos comuns e impede instanciação direta.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único, gerado automaticamente por contador estático |
| `nome` | `String` | Nome completo |
| `cpf` | `String` | CPF validado pelo `ValidadorCPF` |
| `email` | `String` | E-mail institucional |

**Responsabilidades**
- Fornecer estrutura base via herança para `Coordenador`, `Professor` e `Aluno`
- Garantir validação de CPF no construtor das subclasses

---

### 3.2 Coordenador

Usuário administrativo responsável pela gestão de cursos, disciplinas e pessoas.

**Atributos adicionais**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `matriculaFuncional` | `String` | Matrícula funcional na instituição |

---

### 3.3 Professor

Docente que pode ser alocado em turmas.

**Atributos adicionais**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `matriculaFuncional` | `String` | Matrícula funcional na instituição |
| `titulacao` | `TitulacaoEnum` | Graduação, Especialização, Mestrado ou Doutorado |
| `departamento` | `String` | Departamento ao qual está vinculado |

---

### 3.4 Aluno

Estudante que realiza matrículas em turmas.

**Atributos adicionais**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `matricula` | `String` | Matrícula acadêmica (ex: 202400001) |
| `periodoAtual` | `int` | Semestre atual do aluno no curso |
| `cursoId` | `long` | FK para o Curso em que está matriculado |

---

### 3.5 Curso

Representa um programa de graduação.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único |
| `codigo` | `String` | Código único (ex: ENG001) |
| `nome` | `String` | Nome do curso |
| `cargaHorariaTotal` | `int` | CH total exigida para conclusão (em horas) |
| `modalidade` | `ModalidadeEnum` | Presencial, EaD ou Híbrido |

---

### 3.6 Semestre

Período letivo de um curso (ex: 1º semestre de 2025).

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único |
| `numero` | `int` | Número do semestre no curso (1, 2, 3...) |
| `ano` | `int` | Ano letivo |
| `periodo` | `PeriodoEnum` | Primeiro ou Segundo semestre do ano |
| `cursoId` | `long` | FK para o Curso |

---

### 3.7 Disciplina

Componente curricular com carga horária detalhada.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único |
| `codigo` | `String` | Código único (ex: ALG001) |
| `nome` | `String` | Nome da disciplina |
| `chTeorica` | `int` | Carga horária teórica (horas) |
| `chPratica` | `int` | Carga horária prática (horas) |
| `chDistancia` | `int` | Carga horária a distância (horas) |

**Responsabilidades**
- Calcular CH total: `chTeorica + chPratica + chDistancia`
- Manter lista de pré-requisitos (auto-relacionamento)

---

### 3.8 GradeCurricular

Classe de associação que posiciona uma Disciplina em um Semestre de um Curso.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `disciplinaId` | `long` | FK para Disciplina |
| `semestreId` | `long` | FK para Semestre |
| `obrigatoria` | `boolean` | Indica se a disciplina é obrigatória neste semestre |

---

### 3.9 Turma

Oferta concreta de uma disciplina em um semestre por um professor.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único |
| `codigo` | `String` | Código da turma (ex: T001-2025-1) |
| `vagas` | `int` | Número total de vagas |
| `horario` | `String` | Horário das aulas (opcional) |
| `sala` | `String` | Sala de aula (opcional) |
| `status` | `StatusTurmaEnum` | ABERTA ou FECHADA |
| `disciplinaId` | `long` | FK para Disciplina |
| `semestreId` | `long` | FK para Semestre |
| `professorId` | `long` | FK para Professor |

**Responsabilidades**
- Controlar abertura e fechamento de vagas
- Impedir abertura de turma sem vagas disponíveis

---

### 3.10 Matrícula

Classe de associação entre Aluno e Turma. Registra o histórico acadêmico.

**Atributos**

| Nome | Tipo | Descrição |
|------|------|-----------|
| `id` | `long` | Identificador único |
| `dataMatricula` | `LocalDate` | Data em que a matrícula foi realizada |
| `status` | `StatusMatriculaEnum` | ATIVA, CANCELADA ou CONCLUIDA |
| `notaFinal` | `Double` | Nota final (preenchida ao concluir) |
| `frequencia` | `Double` | Frequência em % (preenchida ao concluir) |
| `alunoId` | `long` | FK para Aluno |
| `turmaId` | `long` | FK para Turma |

**Responsabilidades**
- Controlar transições de status: ATIVA → CANCELADA ou ATIVA → CONCLUIDA
- Determinar aprovação: nota ≥ 5,0 **e** frequência ≥ 75%
- Lançar `SgmException` em transições inválidas
- **Não é deletada fisicamente** — preserva o histórico acadêmico do aluno

---

## 4. Relacionamentos

| # | Classes | Tipo | Multiplicidade | Justificativa |
|---|---------|------|----------------|---------------|
| 1 | Coordenador → Curso | Gerencia | 1 para N | Um coordenador pode gerenciar vários cursos |
| 2 | Curso → Semestre | Composição | 1 para N | Semestres pertencem a exatamente um curso |
| 3 | Semestre → GradeCurricular | Composição | 1 para N | A grade define as disciplinas do semestre |
| 4 | Disciplina → GradeCurricular | Associação | N para N | Uma disciplina pode aparecer em vários semestres/cursos |
| 5 | Disciplina → Disciplina | Auto-relacionamento | N para N | Pré-requisitos entre disciplinas |
| 6 | Professor → Turma | Associação | 1 para N | Um professor pode lecionar várias turmas |
| 7 | Semestre → Turma | Associação | 1 para N | Turmas são ofertadas em um semestre específico |
| 8 | Disciplina → Turma | Associação | 1 para N | Uma disciplina pode ter várias turmas abertas |
| 9 | Aluno → Matrícula | Associação | 1 para N | Um aluno pode ter muitas matrículas ao longo do curso |
| 10 | Turma → Matrícula | Composição | 1 para N | Uma turma pode ter múltiplos alunos matriculados |

---

## 5. Código PlantUML

```plantuml
@startuml SGM-Modelo-de-Dominio

skinparam classAttributeIconSize 0
skinparam classFontStyle bold

abstract class Pessoa {
  - id : long
  - nome : String
  - cpf : String
  - email : String
}

class Coordenador {
  - matriculaFuncional : String
}

class Professor {
  - matriculaFuncional : String
  - titulacao : TitulacaoEnum
  - departamento : String
}

class Aluno {
  - matricula : String
  - periodoAtual : int
  - cursoId : long
}

class Curso {
  - id : long
  - codigo : String
  - nome : String
  - cargaHorariaTotal : int
  - modalidade : ModalidadeEnum
}

class Semestre {
  - id : long
  - numero : int
  - ano : int
  - periodo : PeriodoEnum
  - cursoId : long
}

class Disciplina {
  - id : long
  - codigo : String
  - nome : String
  - chTeorica : int
  - chPratica : int
  - chDistancia : int
  + getChTotal() : int
}

class GradeCurricular {
  - disciplinaId : long
  - semestreId : long
  - obrigatoria : boolean
}

class Turma {
  - id : long
  - codigo : String
  - vagas : int
  - horario : String
  - sala : String
  - status : StatusTurmaEnum
  - disciplinaId : long
  - semestreId : long
  - professorId : long
}

class Matricula {
  - id : long
  - dataMatricula : LocalDate
  - status : StatusMatriculaEnum
  - notaFinal : Double
  - frequencia : Double
  - alunoId : long
  - turmaId : long
  + cancelar()
  + concluir(nota, freq)
  + isAprovado() : boolean
}

Pessoa <|-- Coordenador
Pessoa <|-- Professor
Pessoa <|-- Aluno

Curso "1" *-- "N" Semestre
Semestre "1" *-- "N" GradeCurricular
Disciplina "N" -- "N" GradeCurricular
Disciplina "N" -- "N" Disciplina : <<pré-requisito>>

Professor "1" -- "N" Turma
Semestre "1" -- "N" Turma
Disciplina "1" -- "N" Turma

Aluno "1" -- "N" Matricula
Turma "1" *-- "N" Matricula

Coordenador ..> Curso : gerencia

@enduml
```
