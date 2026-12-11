import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


// Foi utilizado a ferramenta de IA claude code Modelo Opus 5.5 para auxiliar na lógica do gerador de bilhetes e seus testes.

public class GeradorBilhetes {
    public static final int TOTAL_BILHETES = 1000;
    private static final int MAX_TENTATIVAS = TOTAL_BILHETES * 10;

    // {quantidade de voos, quantidade de bilhetes}: 50% com 1, 30% com 2, 10% com 3 e 10% com 4.
    private static final int[][] DISTRIBUICAO = {
            {1, 500},
            {2, 300},
            {3, 100},
            {4, 100}
    };

    private final Random random;

    public GeradorBilhetes() {
        this(new Random());
    }

    public GeradorBilhetes(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random inexistente");
        }
        this.random = random;
    }

    /**
     * Gera 1000 bilhetes aleatórios a partir dos voos existentes, reservando um assento
     * em cada voo usado. Cada bilhete tem um cliente próprio, que já o recebe como comprado.
     */
    public List<Bilhete> gerar(List<Voo> voos) {
        if (voos == null || voos.isEmpty()) {
            throw new IllegalArgumentException("Nenhum voo disponível. Gere os voos antes dos bilhetes.");
        }

        List<Integer> quantidades = montarQuantidades();
        List<Bilhete> bilhetes = new ArrayList<>();
        int tentativas = 0;

        while (bilhetes.size() < TOTAL_BILHETES) {
            if (tentativas++ >= MAX_TENTATIVAS) {
                throw new IllegalStateException("Não foi possível gerar " + TOTAL_BILHETES
                        + " bilhetes com os voos disponíveis (gerados: " + bilhetes.size() + ").");
            }

            int qtdVoos = quantidades.get(bilhetes.size());
            Bilhete bilhete = tentarGerarBilhete(voos, qtdVoos);
            if (bilhete != null) {
                bilhetes.add(bilhete);
            }
        }

        return bilhetes;
    }

    private List<Integer> montarQuantidades() {
        List<Integer> quantidades = new ArrayList<>();
        for (int[] faixa : DISTRIBUICAO) {
            for (int i = 0; i < faixa[1]; i++) {
                quantidades.add(faixa[0]);
            }
        }
        Collections.shuffle(quantidades, random);
        return quantidades;
    }

    // Tenta montar um bilhete com origem aleatória; se não conseguir, libera os assentos e devolve null.
    private Bilhete tentarGerarBilhete(List<Voo> voos, int qtdVoos) {
        ECidade[] cidades = ECidade.values();
        ECidade origem = cidades[random.nextInt(cidades.length)];

        Cliente cliente = new Cliente("Cliente", "Aleatorio");
        Bilhete bilhete = new Bilhete(cliente);
        List<Voo> reservados = new ArrayList<>();
        Voo ultimo = null;

        for (int i = 0; i < qtdVoos; i++) {
            List<Voo> candidatos = (ultimo == null)
                    ? voosSaindoDe(voos, origem)
                    : voosCompativeis(voos, ultimo.getRota().getDestino(), ultimo.getData());

            if (candidatos.isEmpty()) {
                liberarAssentos(reservados);
                return null;
            }

            Voo voo = candidatos.get(random.nextInt(candidatos.size()));
            if (!bilhete.adicionarVoo(voo) || !voo.reservarAssento()) {
                liberarAssentos(reservados);
                return null;
            }
            reservados.add(voo);
            ultimo = voo;
        }

        cliente.comprarBilhete(bilhete);
        return bilhete;
    }

    private void liberarAssentos(List<Voo> reservados) {
        for (Voo v : reservados) {
            v.cancelarReserva();
        }
    }

    private List<Voo> voosSaindoDe(List<Voo> voos, ECidade origem) {
        List<Voo> candidatos = new ArrayList<>();
        for (Voo v : voos) {
            if (v.temVaga() && v.getRota().getOrigem() == origem) {
                candidatos.add(v);
            }
        }
        return candidatos;
    }

    // Mesma regra do Bilhete.adicionarVoo: sai da cidade atual, no mesmo dia ou no dia seguinte.
    private List<Voo> voosCompativeis(List<Voo> voos, ECidade cidadeAtual, LocalDate dataAtual) {
        List<Voo> candidatos = new ArrayList<>();
        for (Voo v : voos) {
            boolean mesmaOrigem = v.getRota().getOrigem() == cidadeAtual;
            boolean dataValida = v.getData().equals(dataAtual) || v.getData().equals(dataAtual.plusDays(1));
            if (v.temVaga() && mesmaOrigem && dataValida) {
                candidatos.add(v);
            }
        }
        return candidatos;
    }
}
