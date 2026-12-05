package SuperHeroi;

import SuperHeroi.Exceptions.NivelInvalidoException;
import SuperHeroi.Exceptions.DadoInvalidoException;
import SuperHeroi.Exceptions.SuperHeroiJaCadastradoException;
import SuperHeroi.Exceptions.SuperHeroiNaoEncontradoException;
import SuperHeroi.Exceptions.SuperHeroiNuloException;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RegistroSuperHerois {
    private final List<SuperHeroi> superHerois = new ArrayList<>();

    public void cadastrar(SuperHeroi superHeroi) {
        if (superHeroi == null) {
            throw new SuperHeroiNuloException("Não é possível cadastrar um super-herói nulo.");
        }
        String nomeNormalizado = normalizar(superHeroi.getNome());
        boolean duplicado = superHerois.stream()
                .anyMatch(atual -> normalizar(atual.getNome()).equals(nomeNormalizado));
        if (duplicado) {
            throw new SuperHeroiJaCadastradoException(
                    "Já existe um super-herói cadastrado com o nome '" + superHeroi.getNome() + "'.");
        }
        superHerois.add(superHeroi);
    }

    public List<SuperHeroi> buscarPorSuperPoder(SuperPoderes superPoder) {
        validarEnum(superPoder, "superpoder");
        validarCadastroNaoVazio();
        List<SuperHeroi> encontrados = superHerois.stream()
                .filter(SuperHeroi::temSuperPoder)
                .filter(heroi -> heroi.getSuperPoder() == superPoder)
                .toList();
        validarResultado(encontrados, "Nenhum super-herói cadastrado possui o superpoder " + superPoder.getNome() + ".");
        return encontrados;
    }

    public List<SuperHeroi> buscarPorArma(Armas arma) {
        validarEnum(arma, "arma");
        validarCadastroNaoVazio();
        List<SuperHeroi> encontrados = superHerois.stream()
                .filter(SuperHeroi::utilizaArmas)
                .filter(heroi -> heroi.getArma() == arma)
                .toList();
        validarResultado(encontrados, "Nenhum super-herói cadastrado utiliza " + arma.getNome() + ".");
        return encontrados;
    }

    public List<SuperHeroi> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("O termo de busca por nome não pode ser nulo ou vazio.");
        }
        validarCadastroNaoVazio();
        String termo = normalizar(nome.trim());
        List<SuperHeroi> encontrados = superHerois.stream()
                .filter(heroi -> normalizar(heroi.getNome()).contains(termo))
                .toList();
        validarResultado(encontrados, "Nenhum super-herói encontrado para o nome/trecho '" + nome.trim() + "'.");
        return encontrados;
    }

    public List<SuperHeroi> listarPorNivelInteligencia(int nivel) {
        validarNivel(nivel, "inteligência");
        validarCadastroNaoVazio();
        List<SuperHeroi> encontrados = superHerois.stream()
                .filter(heroi -> heroi.nivelDeInteligencia() == nivel)
                .toList();
        validarResultado(encontrados, "Nenhum super-herói possui nível de inteligência igual a " + nivel + ".");
        return encontrados;
    }

    public List<SuperHeroi> listarPorNivelForca(int nivel) {
        validarNivel(nivel, "força");
        validarCadastroNaoVazio();
        List<SuperHeroi> encontrados = superHerois.stream()
                .filter(heroi -> heroi.nivelDeForca() == nivel)
                .toList();
        validarResultado(encontrados, "Nenhum super-herói possui nível de força igual a " + nivel + ".");
        return encontrados;
    }

    public List<SuperHeroi> listarTodos() {
        validarCadastroNaoVazio();
        return List.copyOf(superHerois);
    }

    public int quantidadeCadastrada() {
        return superHerois.size();
    }

    private void validarCadastroNaoVazio() {
        if (superHerois.isEmpty()) {
            throw new SuperHeroiNaoEncontradoException("Não há super-heróis cadastrados para realizar a consulta.");
        }
    }

    private static void validarResultado(List<SuperHeroi> resultado, String mensagem) {
        if (resultado.isEmpty()) {
            throw new SuperHeroiNaoEncontradoException(mensagem);
        }
    }

    private static void validarEnum(Enum<?> valor, String campo) {
        if (valor == null) {
            throw new DadoInvalidoException("O parâmetro '" + campo + "' não pode ser nulo.");
        }
    }

    private static void validarNivel(int nivel, String campo) {
        if (nivel < 0 || nivel > 100) {
            throw new NivelInvalidoException("O nível de " + campo + " deve estar entre 0 e 100. Valor recebido: " + nivel + ".");
        }
    }

    private static String normalizar(String texto) {
        String semAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcentos.toLowerCase(Locale.ROOT).trim();
    }
}
