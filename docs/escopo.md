# Definição do Problema e do Escopo do SGM

**Universidade Federal de Goiás · Instituto de Informática**
**Bacharelado em Engenharia de Software · Programação Orientada a Objetos**
**Prof. Ana Claudia Bastos Loureiro Monção**

Autores: Fernando Cardoso Houara Brêttas · Filipe Campos Batista Matunaga · Gabriel Freitas Brandão

---

## 1. Definição do Problema

Instituições de ensino superior enfrentam desafios crescentes na gestão de suas estruturas curriculares. O controle manual ou fragmentado de disciplinas, cargas horárias, turmas e matrículas é altamente propenso a erros, consome tempo da equipe administrativa e dificulta o acesso rápido às informações por parte de coordenadores, professores e alunos.

Em particular, a instituição enfrentava os seguintes problemas concretos:

| # | Problema |
|---|----------|
| i | Inconsistências no registro de cargas horárias teóricas e práticas das disciplinas |
| ii | Dificuldade em montar e visualizar a grade curricular de cada curso |
| iii | Ausência de controle de pré-requisitos no momento da matrícula |
| iv | Falta de rastreabilidade das turmas ofertadas por semestre e por professor |
| v | Inexistência de relatórios consolidados de carga horária |

Para resolver esses problemas, propõe-se o desenvolvimento do **Sistema de Gerenciamento Matricial (SGM)**, uma aplicação Java orientada a objetos que centralize e automatize o gerenciamento de matrizes curriculares — desde o cadastro de cursos e disciplinas até o controle de turmas, matrículas e pré-requisitos.

---

## 2. Escopo da Aplicação

O SGM é uma aplicação desktop Java que abrange as seguintes áreas funcionais:

### 2.1 Gestão de Estrutura Curricular

- Cadastro, edição, exclusão e listagem de **Cursos**
- Cadastro, edição, exclusão e listagem de **Semestres** por Curso
- Cadastro, edição, exclusão e listagem de **Disciplinas** (com carga horária dividida em teórica, prática e a distância)
- Definição de relações de **pré-requisito** entre disciplinas
- Composição da **Grade Curricular** vinculando disciplinas a semestres de um curso, com indicação de obrigatoriedade

### 2.2 Gestão de Pessoas

- Cadastro, edição, exclusão e listagem de **Professores** (com titulação e departamento)
- Cadastro, edição, exclusão e listagem de **Alunos** (vinculados a um curso e a um período atual)

### 2.3 Gestão de Turmas e Matrículas

- Abertura de **Turmas** associando uma Disciplina a um Semestre e a um Professor
- **Matrícula** de Alunos em Turmas, com verificação automática de pré-requisitos
- **Cancelamento** de Matrícula

### 2.4 Consultas e Relatórios

- Consulta de disciplinas por semestre de um curso
- Consulta de carga horária total por semestre, com detalhamento teórico, prático e a distância
- Consulta de turmas de um professor
- Geração de relatório de grade curricular completa de um curso
