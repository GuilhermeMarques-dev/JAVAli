public enum TipoBilhete {
    REGULAR("Regular"),
    PROMO("Promocional");

    private final String descricao;

    TipoBilhete(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
