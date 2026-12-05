package SuperHeroi;

import SuperHeroi.Exceptions.DadoInvalidoException;

public class Poderes extends SuperHeroi {
    private final SuperPoderes superpoder;
    private final int nivelDeForca;
    private final int nivelDeInteligencia;
    private final Armas arma;


    public Poderes(Armas arma, String nome, boolean temSuperPoder, boolean utilizaArmas,
                   SuperPoderes superpoder, Integer nivelDeForca, Integer nivelDeInteligencia) {
        super(nome, temSuperPoder, utilizaArmas);
        validarNivel(nivelDeForca, "força");
        validarNivel(nivelDeInteligencia, "inteligência");
        validarConsistencia(temSuperPoder, superpoder, "superpoder");
        validarConsistencia(utilizaArmas, arma, "arma");

        this.arma = arma;
        this.superpoder = superpoder;
        this.nivelDeForca = nivelDeForca;
        this.nivelDeInteligencia = nivelDeInteligencia;
    }

    private static void validarNivel(Integer nivel, String atributo) {
        if (nivel == null || nivel < 0 || nivel > 100) {
            throw new DadoInvalidoException("O nível de " + atributo + " deve ser um número entre 0 e 100.");
        }
    }

    private static void validarConsistencia(boolean possui, Object valor, String atributo) {
        if (possui && valor == null) {
            throw new DadoInvalidoException("O herói foi informado como possuidor de " + atributo + ", mas nenhum valor foi fornecido.");
        }
        if (!possui && valor != null) {
            throw new DadoInvalidoException("O herói foi informado como não possuidor de " + atributo + ", portanto o valor deve ser null.");
        }
    }

    @Override
    public SuperPoderes getSuperPoder() {
        validarPossuiSuperPoder();
        return superpoder;
    }

    @Override
    public Armas getArma() {
        validarUtilizaArmas();
        return arma;
    }

    @Override
    public int nivelDeForca() {
        return nivelDeForca;
    }

    @Override
    public int nivelDeInteligencia() {
        return nivelDeInteligencia;
    }
}
