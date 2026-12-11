import java.util.List;

public class ClienteRegular implements IPerfil {
    private static final int SERIE = 5;
    private static final double DESCONTO = 0.13;

    @Override
    public double calcularDesconto(Cliente cliente, Bilhete bilhete) {
        List<Bilhete> comprados = cliente.getBilhetes();

        int indice = comprados.indexOf(bilhete);
        int posicao = (indice == -1) ? comprados.size() + 1 : indice + 1;

        if (posicao % SERIE == 0) {
            return DESCONTO;
        }
        return 0.0;
    }
}