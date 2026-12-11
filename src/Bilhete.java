import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bilhete {
    public static final int MAX_VOOS_PROMO = 2;
    private static final double FATOR_DESCONTO_PROMO = 0.80;

    private static int proximoNumero = 1;
    private int numero;
    private Cliente cliente;
    private TipoBilhete tipo;
    private LocalDate dataCompra;
    private List<Voo> voos = new ArrayList<>();

    public Bilhete(Cliente cliente) {
        this(cliente, TipoBilhete.REGULAR, LocalDate.now());
    }

    public Bilhete(Cliente cliente, TipoBilhete tipo) {
        this(cliente, tipo, LocalDate.now());
    }

    public Bilhete(Cliente cliente, TipoBilhete tipo, LocalDate dataCompra) {
        if (cliente == null) {
            throw new IllegalArgumentException("Erro, cliente inexistente");
        }
        this.cliente = cliente;
        this.tipo = (tipo != null) ? tipo : TipoBilhete.REGULAR;
        this.dataCompra = (dataCompra != null) ? dataCompra : LocalDate.now();
        this.numero = proximoNumero++;
    }

    public boolean atingiuLimiteVoos() {
        return tipo == TipoBilhete.PROMO && voos.size() >= MAX_VOOS_PROMO;
    }

    public boolean adicionarVoo(Voo v) {
        if (v == null) {
            throw new IllegalArgumentException("Voo inexistente");
        }
        if (atingiuLimiteVoos()) {
            return false;
        }
        if (voos.isEmpty()) {
            voos.add(v);
            return true;
        }

        Voo ultimo = voos.get(voos.size() - 1);

        boolean conecta = v.getRota().getOrigem().equals(ultimo.getRota().getDestino());

        LocalDate dataUltimo = ultimo.getData();
        LocalDate dataNovo = v.getData();
        boolean mesmoDiaOuSeguinte = dataNovo.equals(dataUltimo)
                || dataNovo.equals(dataUltimo.plusDays(1));

        if (conecta && mesmoDiaOuSeguinte) {
            voos.add(v);
            return true;
        }
        return false;
    }

    public double calcularValor() {
        if (voos.isEmpty()) {
            return 0.0;
        }

        double valor = calcularPrecoBase() * getDesconto();

        if (tipo == TipoBilhete.PROMO) {
            valor = valor * FATOR_DESCONTO_PROMO;
        }

        IPerfil perfil = cliente.getPerfil();
        if (perfil != null) {
            valor = valor * (1 - perfil.calcularDesconto(cliente, this));
        }
        return valor;
    }

    // Regra 60% / 40% / 10%, ainda sem nenhum desconto
    private double calcularPrecoBase() {
        if (voos.size() == 1) {
            return voos.get(0).getPrecoBase();
        }

        double maior = 0;
        double segundo = 0;
        double soma = 0;

        for (Voo v : voos) {
            double preco = v.getPrecoBase();
            soma += preco;

            if (preco > maior) {
                segundo = maior;
                maior = preco;
            } else if (preco > segundo) {
                segundo = preco;
            }
        }

        double restantes = soma - maior - segundo;
        return maior * 0.60 + segundo * 0.40 + restantes * 0.10;
    }

    public double getDesconto() {
        if (voos.isEmpty()) {
            return 1.0;
        }
        long dias = ChronoUnit.DAYS.between(dataCompra, voos.get(0).getData());

        if (dias >= 120) {
            return 0.92;
        }
        if (dias >= 90) {
            return 0.95;
        }
        if (dias < 7) {
            return 1.10;
        }
        return 1.0;
    }

    public ECidade getOrigem() {
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(0).getRota().getOrigem();
    }

    public ECidade getDestino() {
        if (voos.isEmpty()) {
            return null;
        }
        Voo ultimo = voos.get(voos.size() - 1);
        return ultimo.getRota().getDestino();
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public TipoBilhete getTipo() {
        return tipo;
    }

    public LocalDate getDataCompra() {
        return dataCompra;
    }

    public List<Voo> getVoos() {
        return Collections.unmodifiableList(voos);
    }
}
