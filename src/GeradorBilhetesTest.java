import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GeradorBilhetesTest {
    private static final LocalDate INICIO = LocalDate.of(2027, 1, 1);

    private List<Voo> voos;

    // Um voo por rota por dia, durante 50 dias: garante voos suficientes sem depender do GeradorVoos.
    @BeforeEach
    void montarVoos() {
        voos = new ArrayList<>();
        for (int dia = 0; dia < 50; dia++) {
            for (ECidade origem : ECidade.values()) {
                for (ECidade destino : ECidade.values()) {
                    if (origem != destino) {
                        voos.add(new Voo(new Rota(origem, destino, 0), INICIO.plusDays(dia), 500.0));
                    }
                }
            }
        }
    }

    @Test
    void gerarComVoosNulosLancaExcecao() {
        GeradorBilhetes gerador = new GeradorBilhetes(new Random(42));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerar(null));
    }

    @Test
    void gerarComListaVaziaLancaExcecao() {
        GeradorBilhetes gerador = new GeradorBilhetes(new Random(42));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerar(new ArrayList<>()));
    }

    @Test
    void criarComRandomNuloLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new GeradorBilhetes(null));
    }

    @Test
    void gera1000Bilhetes() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);
        assertEquals(1000, bilhetes.size());
    }

    @Test
    void distribuicaoDeVoosPorBilheteEh50_30_10_10() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);

        Map<Integer, Integer> contagem = new HashMap<>();
        for (Bilhete b : bilhetes) {
            contagem.merge(b.getVoos().size(), 1, Integer::sum);
        }

        assertEquals(500, contagem.get(1));
        assertEquals(300, contagem.get(2));
        assertEquals(100, contagem.get(3));
        assertEquals(100, contagem.get(4));
    }

    @Test
    void conexoesSaemDoDestinoAnteriorNoMesmoDiaOuNoSeguinte() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);

        for (Bilhete b : bilhetes) {
            List<Voo> trechos = b.getVoos();
            for (int i = 1; i < trechos.size(); i++) {
                Voo anterior = trechos.get(i - 1);
                Voo atual = trechos.get(i);
                assertEquals(anterior.getRota().getDestino(), atual.getRota().getOrigem());
                LocalDate data = anterior.getData();
                assertTrue(atual.getData().equals(data) || atual.getData().equals(data.plusDays(1)));
            }
        }
    }

    @Test
    void reservaUmAssentoPorVooDeCadaBilhete() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);

        int trechos = 0;
        for (Bilhete b : bilhetes) {
            trechos += b.getVoos().size();
        }
        int ocupados = 0;
        for (Voo v : voos) {
            ocupados += 150 - v.getVagasDisponiveis();
        }

        assertEquals(1800, trechos);
        assertEquals(trechos, ocupados);
    }

    @Test
    void cadaBilheteJaEstaCompradoPeloSeuCliente() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);

        for (Bilhete b : bilhetes) {
            assertTrue(b.getCliente().getBilhetes().contains(b));
        }
    }

    @Test
    void origensSaoVariadas() {
        List<Bilhete> bilhetes = new GeradorBilhetes(new Random(42)).gerar(voos);

        long origensDistintas = bilhetes.stream().map(Bilhete::getOrigem).distinct().count();
        assertEquals(ECidade.values().length, origensDistintas);
    }
}
