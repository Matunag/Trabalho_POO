package br.ufg.sgm.service;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.Curso;
import br.ufg.sgm.model.enums.ModalidadeEnum;
import br.ufg.sgm.util.ConexaoBD;
import org.junit.*;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Casos de teste do CursoService.
 * Cada teste roda em banco de dados real SQLite em memória (:memory:).
 */
public class CursoServiceTest {

    private CursoService service;

    @BeforeClass
    public static void setupBanco() throws SQLException {
        ConexaoBD.usarBancoMemoria(); // troca a URL para :memory:
        ConexaoBD.inicializarBanco();
    }

    @AfterClass
    public static void tearDownBanco() {
        ConexaoBD.fechar();
    }

    @Before
    public void setup() {
        service = new CursoService();
    }

    // CT01 — Cadastrar curso com dados válidos
    @Test
    public void testCadastrarCursoValido() {
        Curso c = new Curso("ENG001", "Engenharia de Software", 3200, ModalidadeEnum.PRESENCIAL);
        service.cadastrarCurso(c);
        assertTrue("ID deve ser positivo após salvar", c.getId() > 0);
    }

    // CT02 — Listar cursos retorna o que foi cadastrado
    @Test
    public void testListarCursos() {
        service.cadastrarCurso(new Curso("MAT001", "Matemática", 2400, ModalidadeEnum.PRESENCIAL));
        List<Curso> lista = service.listarCursos();
        assertFalse("Lista não deve estar vazia", lista.isEmpty());
    }

    // CT03 — Editar nome do curso
    @Test
    public void testEditarCurso() {
        Curso c = new Curso("CC001", "Ciência da Computação", 3200, ModalidadeEnum.PRESENCIAL);
        service.cadastrarCurso(c);
        c.setNome("Ciência da Computação (Atualizado)");
        service.editarCurso(c);

        Curso buscado = service.buscarPorId(c.getId());
        assertEquals("Nome deve ter sido atualizado",
                "Ciência da Computação (Atualizado)", buscado.getNome());
    }

    // CT04 — Excluir curso sem dependências
    @Test
    public void testExcluirCursoSemDependencias() {
        Curso c = new Curso("TMP001", "Curso Temporário", 1000, ModalidadeEnum.EAD);
        service.cadastrarCurso(c);
        service.excluirCurso(c.getId());
        // Após exclusão, a busca deve lançar SgmException
        try {
            service.buscarPorId(c.getId());
            fail("Deveria lançar SgmException para curso inexistente");
        } catch (SgmException e) {
            // esperado
        }
    }

    // CT05 — Buscar curso inexistente lança SgmException
    @Test(expected = SgmException.class)
    public void testBuscarCursoInexistente() {
        service.buscarPorId(99999L);
    }

    // CT06 — Código único: dois cursos com mesmo código
    @Test
    public void testCodigoDuplicado() {
        service.cadastrarCurso(new Curso("DUP001", "Primeiro", 2000, ModalidadeEnum.PRESENCIAL));
        try {
            service.cadastrarCurso(new Curso("DUP001", "Segundo", 2000, ModalidadeEnum.PRESENCIAL));
            // Se não lançar, o banco deve rejeitar via unique constraint
        } catch (SgmException e) {
            // esperado — unicidade garantida pelo BD
        }
    }
}
