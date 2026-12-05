package SuperHeroi;

/** Catálogo de superpoderes disponíveis no domínio do projeto. */
public enum SuperPoderes {
    SUPER_FORCA("Super força"),
    SUPER_VELOCIDADE("Super velocidade"),
    INVISIBILIDADE("Invisibilidade"),
    VOAR("Voar"),
    TELEPATIA("Telepatia"),
    TELETRANSPORTE("Teletransporte"),
    REGENERACAO("Regeneração"),
    MANIPULACAO_DO_FOGO("Manipulação do fogo"),
    CONTROLE_DA_AGUA("Controle da água"),
    RAIO_LASER("Raio laser"),
    SUPER_RESISTENCIA("Super resistência"),
    CONTROLE_DO_TEMPO("Controle do tempo");

    private final String nome;

    SuperPoderes(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
