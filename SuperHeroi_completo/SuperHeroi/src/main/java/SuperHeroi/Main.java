package SuperHeroi;

import SuperHeroi.Exceptions.ErroDominioException;

public class Main {
    public static void main(String[] args) {
        RegistroSuperHerois registro = new RegistroSuperHerois();

        SuperHeroi homemDeFerro = new Poderes(Armas.METRALHADORA, "Homem de Ferro", true, true,
                SuperPoderes.VOAR, 75, 98);
        SuperHeroi capitaoAmerica = new Poderes(Armas.ESCUDO, "Capitão América", false, true,
                null, 85, 80);
        SuperHeroi superman = new Poderes(null, "Superman", true, false,
                SuperPoderes.SUPER_FORCA, 100, 90);
        SuperHeroi batman = new Poderes(Armas.BOOMERANGUE, "Batman", false, true,
                null, 70, 100);

        registro.cadastrar(homemDeFerro);
        registro.cadastrar(capitaoAmerica);
        registro.cadastrar(superman);
        registro.cadastrar(batman);

        System.out.println("=== HERÓIS CADASTRADOS ===");
        registro.listarTodos().forEach(heroi -> System.out.println(heroi.getNome()));

        System.out.println("\n=== HERÓIS QUE SABEM VOAR ===");
        registro.buscarPorSuperPoder(SuperPoderes.VOAR)
                .forEach(heroi -> System.out.println(heroi.getNome()));

        System.out.println("\n=== HERÓIS QUE UTILIZAM ESCUDO ===");
        registro.buscarPorArma(Armas.ESCUDO)
                .forEach(heroi -> System.out.println(heroi.getNome()));

        System.out.println("\n=== BUSCA PARCIAL POR NOME ===");
        registro.buscarPorNome("hom").forEach(heroi -> System.out.println(heroi.getNome()));

        System.out.println("\n=== INTELIGÊNCIA 100 ===");
        registro.listarPorNivelInteligencia(100).forEach(heroi -> System.out.println(heroi.getNome()));

        System.out.println("\n=== TRATAMENTO DE ERROS ===");
        try {
            registro.cadastrar(new Poderes(null, "Batman", false, false, null, 70, 100));
        } catch (ErroDominioException e) {
            System.out.println("Cadastro recusado: " + e.getMessage());
        }

        try {
            registro.buscarPorSuperPoder(SuperPoderes.CONTROLE_DO_TEMPO);
        } catch (ErroDominioException e) {
            System.out.println("Busca sem resultado: " + e.getMessage());
        }

        try {
            registro.listarPorNivelForca(150);
        } catch (ErroDominioException e) {
            System.out.println("Filtro inválido: " + e.getMessage());
        }
    }
}
