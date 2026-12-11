import java.time.LocalDate;
import java.util.List;

public class Parente implements IPerfil {
    private static final int LIMITE_POR_ANO = 2;
    private static final double DESCONTO = 0.75;

    @Override
    public double calcularDesconto(Cliente cliente, Bilhete bilhete) {
        int ano = anoDoBilhete(bilhete);
        List<Bilhete> doAno = cliente.getBilhetes().stream()
                .filter(b -> anoDoBilhete(b) == ano)
                .toList();

        int indice = doAno.indexOf(bilhete);
        int posicao = (indice == -1) ? doAno.size() + 1 : indice + 1;

        if (posicao <= LIMITE_POR_ANO) {
            return DESCONTO;
        }
        return 0.0;
    }

    private int anoDoBilhete(Bilhete bilhete) {
        if (bilhete.getVoos().isEmpty()) {
            return LocalDate.now().getYear();
        }
        return bilhete.getVoos().get(0).getData().getYear();
    }
}
