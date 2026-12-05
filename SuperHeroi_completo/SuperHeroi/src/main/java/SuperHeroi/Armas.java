package SuperHeroi;

/** Catálogo de armas/equipamentos disponíveis no domínio do projeto. */
public enum Armas {
    METRALHADORA("Metralhadora"),
    ESPADA("Espada"),
    ESCUDO("Escudo"),
    MACHADO("Machado"),
    FACAS("Facas"),
    ARCO_E_FLECHA("Arco e flecha"),
    BOOMERANGUE("Bumerangue"),
    TRIDENTE("Tridente"),
    ARMADURA("Armadura");

    private final String nome;

    Armas(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
