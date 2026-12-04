//Uso do claude

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GeradorVoos {
    private static final int DIAS_PERIODO = 50;
    private static final double PROBABILIDADE_VOO = 0.80;
    private static final double PRECO_MINIMO = 200.0;
    private static final double PRECO_MAXIMO = 1500.0;

    private final Random random;

    public GeradorVoos() {
        this(new Random());
    }

    public GeradorVoos(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random inexistente");
        }
        this.random = random;
    }

    public List<Voo> gerar(List<Rota> rotas, LocalDate dataInicial) {
        if (rotas == null || rotas.isEmpty()) {
            throw new IllegalArgumentException("Lista de rotas inexistente ou vazia");
        }
        if (dataInicial == null) {
            throw new IllegalArgumentException("Data inicial inexistente");
        }

        List<Voo> voos = new ArrayList<>();

        for (int dia = 0; dia < DIAS_PERIODO; dia++) {
            LocalDate data = dataInicial.plusDays(dia);

            for (Rota rota : rotas) {
                if (random.nextDouble() < PROBABILIDADE_VOO) {
                    voos.add(new Voo(rota, data, gerarPreco()));
                }
            }
        }

        return voos;
    }

    private double gerarPreco() {
        double preco = PRECO_MINIMO + random.nextDouble() * (PRECO_MAXIMO - PRECO_MINIMO);
        return Math.round(preco * 100) / 100.0;
    }
}
