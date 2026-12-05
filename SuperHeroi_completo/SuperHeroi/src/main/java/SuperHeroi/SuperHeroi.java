package SuperHeroi;

import SuperHeroi.Exceptions.NaoTemSuperPoderesException;
import SuperHeroi.Exceptions.NaoUtilizaArmasException;
import SuperHeroi.Exceptions.DadoInvalidoException;

public abstract class SuperHeroi {
    private final String nome;
    private final boolean temSuperPoder;
    private final boolean utilizaArmas;

    protected SuperHeroi(String nome, boolean temSuperPoder, boolean utilizaArmas) {
        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException("O nome do super-herói não pode ser nulo ou vazio.");
        }
        this.nome = nome.trim();
        this.temSuperPoder = temSuperPoder;
        this.utilizaArmas = utilizaArmas;
    }

    public abstract int nivelDeForca();

    public abstract int nivelDeInteligencia();

    public abstract SuperPoderes getSuperPoder();

    public abstract Armas getArma();

    public String getNome() {
        return nome;
    }

    public boolean temSuperPoder() {
        return temSuperPoder;
    }

    public boolean utilizaArmas() {
        return utilizaArmas;
    }

    protected void validarPossuiSuperPoder() {
        if (!temSuperPoder) {
            throw new NaoTemSuperPoderesException("O super-herói '" + nome + "' não possui superpoder.");
        }
    }

    protected void validarUtilizaArmas() {
        if (!utilizaArmas) {
            throw new NaoUtilizaArmasException("O super-herói '" + nome + "' não utiliza armas.");
        }
    }
}
