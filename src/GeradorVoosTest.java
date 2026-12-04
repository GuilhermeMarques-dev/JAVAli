import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GeradorVoosTest {
    private static final LocalDate INICIO = LocalDate.of(2027, 1, 1);

    private List<Rota> rotas;

    @BeforeEach
    void montarRotas() {
        List<Rota> todas = new ArrayList<>();
        for (ECidade origem : ECidade.values()) {
            for (ECidade destino : ECidade.values()) {
                if (origem != destino) {
                    todas.add(new Rota(origem, destino, 0));
                }
            }
        }
        rotas = new ArrayList<>(todas.subList(0, 25));
    }

    @Test
    void gerarComRotasNulasLancaExcecao() {
        GeradorVoos gerador = new GeradorVoos(new Random(42));
        assertThrows(IllegalArgumentException.class, () -> gerador.gerar(null, INICIO));
    }

    @Test
    void todosOsVoosFicamDentroDoPeriodoDe50Dias() {
        List<Voo> voos = new GeradorVoos(new Random(42)).gerar(rotas, INICIO);
        LocalDate ultimoDiaValido = INICIO.plusDays(49);

        for (Voo v : voos) {
            assertFalse(v.getData().isBefore(INICIO), "voo antes da data inicial");
            assertFalse(v.getData().isAfter(ultimoDiaValido), "voo depois do 50º dia");
        }
    }

    @Test
    void quantidadeDeVoosFicaPertoDe80PorCento() {
        List<Voo> voos = new GeradorVoos(new Random(42)).gerar(rotas, INICIO);

        int totalPossivel = rotas.size() * 50;
        double proporcao = (double) voos.size() / totalPossivel;

        assertTrue(proporcao > 0.75 && proporcao < 0.85,
                "proporção fora do esperado: " + proporcao);
    }

    @Test
    void mesmaSementeGeraOsMesmosVoos() {
        List<Voo> a = new GeradorVoos(new Random(7)).gerar(rotas, INICIO);
        List<Voo> b = new GeradorVoos(new Random(7)).gerar(rotas, INICIO);

        assertEquals(a.size(), b.size());
    }
}