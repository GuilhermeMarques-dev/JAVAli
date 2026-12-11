public class Funcionario implements IPerfil {
    private static final double DESCONTO = 0.90;

    @Override
    public double calcularDesconto(Cliente cliente, Bilhete bilhete) {
        return DESCONTO;
    }
}