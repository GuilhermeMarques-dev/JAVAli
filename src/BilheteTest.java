import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BilheteTest {
    private Cliente cliente;

    @BeforeEach
    void criarCliente() {
        cliente = new Cliente("Ana", "Silva");
    }

    private Voo voo(ECidade origem, ECidade destino, int dias, double preco) {
        return new Voo(new Rota(origem, destino, 0), LocalDate.now().plusDays(dias), preco);
    }

    @Test
    void construtorComClienteNuloLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new Bilhete(null));
    }

    @Test
    void naoAceitaVooQueNaoConecta() {
        Bilhete bilhete = new Bilhete(cliente);
        assertTrue(bilhete.adicionarVoo(voo(ECidade.BH, ECidade.FORTAL, 10, 500)));

        assertFalse(bilhete.adicionarVoo(voo(ECidade.RECIFE, ECidade.NATAL, 10, 300)));
    }

    @Test
    void origemEDestinoSaoDoPrimeiroEDoUltimoVoo() {
        Bilhete bilhete = new Bilhete(cliente);
        bilhete.adicionarVoo(voo(ECidade.BH, ECidade.FORTAL, 10, 500));
        bilhete.adicionarVoo(voo(ECidade.FORTAL, ECidade.SL, 11, 300));

        assertEquals(ECidade.BH, bilhete.getOrigem());
        assertEquals(ECidade.SL, bilhete.getDestino());
    }

    @Test
    void valorSegueRegra60_40_10() {
        Bilhete bilhete = new Bilhete(cliente);
        bilhete.adicionarVoo(voo(ECidade.BH, ECidade.FORTAL, 10, 500));
        bilhete.adicionarVoo(voo(ECidade.FORTAL, ECidade.SL, 10, 300));
        bilhete.adicionarVoo(voo(ECidade.SL, ECidade.NATAL, 11, 200));

        assertEquals(440.0, bilhete.calcularValor(), 0.001);
    }

    @Test
    void compraCom120DiasOuMaisTem8PorCentoDeDesconto() {
        Bilhete bilhete = new Bilhete(cliente);
        bilhete.adicionarVoo(voo(ECidade.BH, ECidade.RECIFE, 130, 1000));

        assertEquals(920.0, bilhete.calcularValor(), 0.001);
    }

    @Test
    void quintoBilheteDoClienteRegularTem13PorCentoDeDesconto() {
        for (int i = 0; i < 4; i++) {
            cliente.comprarBilhete(new Bilhete(cliente));
        }

        Bilhete quinto = new Bilhete(cliente);
        quinto.adicionarVoo(voo(ECidade.BH, ECidade.RECIFE, 10, 1000));
        cliente.comprarBilhete(quinto);

        assertEquals(870.0, quinto.calcularValor(), 0.001);
    }

    @Test
    void funcionarioTem90PorCentoDeDesconto() {
        Bilhete bilhete = new Bilhete(cliente);
        assertEquals(0.90, new Funcionario().calcularDesconto(cliente, bilhete), 0.001);
    }
}