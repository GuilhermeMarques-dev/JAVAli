import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

public class ClienteTeste {

    private Voo criarVoo(ECidade origem, ECidade destino, LocalDate data, double preco) {
        return new Voo(new Rota(origem, destino, 0), data, preco);
    }

    @Test
    void construtorPadraoInicializaListaDeBilhetesVazia() {
        Cliente cliente = new Cliente();

        assertNotNull(cliente.getBilhetes());
        assertTrue(cliente.getBilhetes().isEmpty());
        assertEquals(0.0, cliente.totalGasto(), 0.001);
    }

    @Test
    void construtorComNomeESobrenomeGeraIdSequencial() {
        Cliente primeiro = new Cliente("Ana", "Silva");
        Cliente segundo = new Cliente("Bruno", "Souza");

        assertEquals("Ana", primeiro.getNome());
        assertEquals("Silva", primeiro.getSobrenome());
        assertTrue(primeiro.getId_registro() > 0);
        assertEquals(primeiro.getId_registro() + 1, segundo.getId_registro());
        assertTrue(primeiro.getBilhetes().isEmpty());
    }

    @Test
    void construtorComIdExplicitoAtualizaProximoIdSequencial() {
        Cliente comIdAlto = new Cliente("Carlos", "Lima", 50000);
        Cliente seguinte = new Cliente("Daniela", "Costa");

        assertEquals(50000, comIdAlto.getId_registro());
        assertEquals(50001, seguinte.getId_registro());
    }

    @Test
    void comprarBilheteAdicionaNaLista() {
        Cliente cliente = new Cliente("Fernanda", "Alves");
        Bilhete bilhete = new Bilhete(cliente);

        cliente.comprarBilhete(bilhete);

        assertEquals(1, cliente.getBilhetes().size());
        assertSame(bilhete, cliente.getBilhetes().get(0));
    }

    @Test
    void comprarBilheteNuloEhIgnorado() {
        Cliente cliente = new Cliente("Fernanda", "Alves");

        cliente.comprarBilhete(null);

        assertTrue(cliente.getBilhetes().isEmpty());
    }

    @Test
    void totalGastoSomaValorDeTodosOsBilhetesComprados() {
        Cliente cliente = new Cliente("Gabriel", "Mendes");
        LocalDate dataCompra = LocalDate.of(2027, 1, 1);
        LocalDate dataVoo = dataCompra.plusDays(30);

        Bilhete b1 = new Bilhete(cliente, TipoBilhete.REGULAR, dataCompra);
        b1.adicionarVoo(criarVoo(ECidade.BH, ECidade.FORTAL, dataVoo, 500.0));

        Bilhete b2 = new Bilhete(cliente, TipoBilhete.REGULAR, dataCompra);
        b2.adicionarVoo(criarVoo(ECidade.FORTAL, ECidade.RECIFE, dataVoo, 500.0));
        b2.adicionarVoo(criarVoo(ECidade.RECIFE, ECidade.NATAL, dataVoo, 300.0)); // 500*0.6 + 300*0.4 = 420.0

        cliente.comprarBilhete(b1);
        cliente.comprarBilhete(b2);

        assertEquals(920.0, cliente.totalGasto(), 0.001);
    }

    @Test
    void toStringContemDadosDoClienteETotalGasto() {
        Cliente cliente = new Cliente("Helena", "Rocha", 60000);
        LocalDate dataCompra = LocalDate.of(2027, 1, 1);
        Bilhete b = new Bilhete(cliente, TipoBilhete.REGULAR, dataCompra);
        b.adicionarVoo(criarVoo(ECidade.BH, ECidade.FORTAL, dataCompra.plusDays(30), 250.0));
        cliente.comprarBilhete(b);

        String texto = cliente.toString();

        assertTrue(texto.contains("ID: 60000"));
        assertTrue(texto.contains("Nome: Helena"));
        assertTrue(texto.contains("Sobrenome: Rocha"));
        assertTrue(texto.contains("Total Gasto: R$ " + String.format("%.2f", 250.0)));
    }
}
