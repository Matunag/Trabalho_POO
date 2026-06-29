# Requisitos do SGM

**Universidade Federal de Goiás · Instituto de Informática**
**Bacharelado em Engenharia de Software · Programação Orientada a Objetos**
**Prof. Ana Claudia Bastos Loureiro Monção**

Autores: Fernando Cardoso Houara Brêttas · Filipe Campos Batista Matunaga · Gabriel Freitas Brandão

---

## 1. Requisitos Funcionais

| ID | Requisito | Prioridade |
|----|-----------|-----------|
| RF01 | O sistema deve permitir o cadastro, edição, listagem e exclusão de cursos | Alta |
| RF02 | O sistema deve permitir o cadastro, edição, listagem e exclusão de semestres associados a um curso | Alta |
| RF03 | O sistema deve permitir o cadastro, edição, listagem e exclusão de disciplinas, incluindo carga horária teórica, prática e a distância | Alta |
| RF04 | O sistema deve permitir a definição de pré-requisitos entre disciplinas | Alta |
| RF05 | O sistema deve permitir a composição da grade curricular, vinculando disciplinas a semestres de um curso com flag de obrigatoriedade | Alta |
| RF06 | O sistema deve permitir o cadastro, edição, listagem e exclusão de professores | Alta |
| RF07 | O sistema deve permitir o cadastro, edição, listagem e exclusão de alunos | Alta |
| RF08 | O sistema deve permitir a abertura de turmas, associando disciplina, semestre e professor | Alta |
| RF09 | O sistema deve permitir a matrícula de alunos em turmas, com verificação automática de pré-requisitos e disponibilidade de vagas | Alta |
| RF10 | O sistema deve permitir o cancelamento de matrícula de um aluno em uma turma | Alta |
| RF11 | O sistema deve exibir a grade curricular completa de um curso, organizada por semestre | Alta |
| RF12 | O sistema deve calcular e exibir a carga horária por semestre, detalhando horas teóricas, práticas e a distância | Média |
| RF13 | O sistema deve permitir listar turmas de um professor | Média |
| RF14 | O sistema deve permitir listar matrículas de um aluno | Média |
| RF15 | O sistema deve impedir a exclusão de entidades com dependências cadastradas (ex: curso com semestres, disciplina com pré-requisitos) | Alta |

---

## 2. Requisitos Não-Funcionais

| ID | Requisito | Categoria |
|----|-----------|-----------|
| RNF01 | A aplicação deve ser desenvolvida em Java com paradigma orientado a objetos: uso de herança, polimorfismo, encapsulamento e interfaces | Tecnologia |
| RNF02 | A persistência de dados deve ser implementada via JDBC com banco de dados SQLite; o uso de ORM é opcional | Tecnologia |
| RNF03 | A interface com o usuário deve ser intuitiva e implementada com `JOptionPane` (Swing) | Usabilidade |
| RNF04 | Os dados informados pelo usuário devem ser validados, com mensagens de erro claras | Confiabilidade |
| RNF05 | O sistema deve manter a integridade referencial, impedindo deleção de registros com dependências | Confiabilidade |
| RNF06 | A arquitetura deve ser em camadas: modelo (entidades), persistência (DAOs), serviço e interface | Manutenibilidade |
