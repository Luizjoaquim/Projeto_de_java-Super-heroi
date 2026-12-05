package SuperHeroi;

import SuperHeroi.Exceptions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistroSuperHeroisTest {
    private RegistroSuperHerois registro;

    @BeforeEach
    void configurar() {
        registro = new RegistroSuperHerois();
        registro.cadastrar(new Poderes(Armas.METRALHADORA, "Homem de Ferro", true, true,
                SuperPoderes.VOAR, 75, 98));
        registro.cadastrar(new Poderes(Armas.ESCUDO, "Capitão América", false, true,
                null, 85, 80));
        registro.cadastrar(new Poderes(null, "Superman", true, false,
                SuperPoderes.SUPER_FORCA, 100, 90));
    }

    @Test
    void cadastraEListaHerois() {
        assertEquals(3, registro.listarTodos().size());
    }

    @Test
    void rejeitaHeroiNulo() {
        assertThrows(SuperHeroiNuloException.class, () -> registro.cadastrar(null));
    }

    @Test
    void rejeitaNomeDuplicadoIgnorandoCaixa() {
        SuperHeroi duplicado = new Poderes(null, "HOMEM DE FERRO", false, false, null, 1, 1);
        assertThrows(SuperHeroiJaCadastradoException.class, () -> registro.cadastrar(duplicado));
    }

    @Test
    void buscaPorSuperPoder() {
        assertEquals("Homem de Ferro", registro.buscarPorSuperPoder(SuperPoderes.VOAR).get(0).getNome());
    }

    @Test
    void buscaPorArma() {
        assertEquals("Capitão América", registro.buscarPorArma(Armas.ESCUDO).get(0).getNome());
    }

    @Test
    void buscaNomeParcialIgnoraCaixaEAcento() {
        assertEquals("Capitão América", registro.buscarPorNome("CAPITAO").get(0).getNome());
    }

    @Test
    void filtraNivelExato() {
        assertEquals("Superman", registro.listarPorNivelForca(100).get(0).getNome());
    }

    @Test
    void rejeitaNivelForaDaFaixa() {
        assertThrows(NivelInvalidoException.class, () -> registro.listarPorNivelInteligencia(101));
    }

    @Test
    void informaQuandoBuscaNaoTemResultado() {
        assertThrows(SuperHeroiNaoEncontradoException.class,
                () -> registro.buscarPorSuperPoder(SuperPoderes.CONTROLE_DO_TEMPO));
    }

    @Test
    void heroiSemPoderLancaExcecaoEspecifica() {
        SuperHeroi capitao = registro.buscarPorNome("Capitão").get(0);
        assertThrows(NaoTemSuperPoderesException.class, capitao::getSuperPoder);
    }

    @Test
    void construtorRejeitaNivelNuloOuInvalido() {
        assertThrows(DadoInvalidoException.class,
                () -> new Poderes(null, "Inválido", false, false, null, null, 10));
    }

    @Test
    void heroiQueNaoUtilizaArmasLancaExcecaoEspecifica() {
        SuperHeroi superman = registro.buscarPorNome("Superman").get(0);
        assertThrows(NaoUtilizaArmasException.class, superman::getArma);
    }

    @Test
    void buscaPorNomeVazioERejeitada() {
        assertThrows(DadoInvalidoException.class, () -> registro.buscarPorNome("   "));
    }

    @Test
    void enumNulaERejeitadaNaBusca() {
        assertThrows(DadoInvalidoException.class, () -> registro.buscarPorArma(null));
    }

    @Test
    void listaRetornadaNaoPodeSerAlterada() {
        assertThrows(UnsupportedOperationException.class,
                () -> registro.listarTodos().add(new Poderes(null, "Outro", false, false, null, 1, 1)));
    }
}
