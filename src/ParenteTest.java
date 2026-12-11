import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ParenteTest {
    private Parente parente;
    private Cliente cliente;

    @BeforeEach
    void criarCliente() {
        parente = new Parente();
        cliente = new Cliente("Ana", "Silva", parente);
    }

    private Bilhete comprar(LocalDate data) {
        Bilhete bilhete = new Bilhete(cliente);
        bilhete.adicionarVoo(new Voo(new Rota(ECidade.BH, ECidade.RECIFE, 0), data, 1000));
        cliente.comprarBilhete(bilhete);
        return bilhete;
    }

    @Test
    void doisPrimeirosBilhetesDoAnoTem75PorCento() {
        Bilhete primeiro = comprar(LocalDate.of(2027, 3, 1));
        Bilhete segundo = comprar(LocalDate.of(2027, 5, 1));

        assertEquals(0.75, parente.calcularDesconto(cliente, primeiro), 0.001);
        assertEquals(0.75, parente.calcularDesconto(cliente, segundo), 0.001);
    }

    @Test
    void terceiroBilheteDoAnoNaoTemDesconto() {
        comprar(LocalDate.of(2027, 3, 1));
        comprar(LocalDate.of(2027, 5, 1));
        Bilhete terceiro = comprar(LocalDate.of(2027, 7, 1));

        assertEquals(0.0, parente.calcularDesconto(cliente, terceiro), 0.001);
    }

    @Test
    void descontoVoltaNoAnoSeguinte() {
        comprar(LocalDate.of(2027, 3, 1));
        comprar(LocalDate.of(2027, 5, 1));
        Bilhete anoNovo = comprar(LocalDate.of(2028, 1, 10));

        assertEquals(0.75, parente.calcularDesconto(cliente, anoNovo), 0.001);
    }

    @Test
    void bilheteAindaNaoCompradoConsideraAProximaPosicao() {
        comprar(LocalDate.of(2027, 3, 1));
        comprar(LocalDate.of(2027, 5, 1));

        Bilhete novo = new Bilhete(cliente);
        novo.adicionarVoo(new Voo(new Rota(ECidade.BH, ECidade.RECIFE, 0), LocalDate.of(2027, 8, 1), 1000));

        assertEquals(0.0, parente.calcularDesconto(cliente, novo), 0.001);
    }

    @Test
    void calcularDuasVezesDaOMesmoResultado() {
        Bilhete primeiro = comprar(LocalDate.of(2027, 3, 1));

        assertEquals(parente.calcularDesconto(cliente, primeiro), parente.calcularDesconto(cliente, primeiro), 0.001);
    }

    @Test
    void clienteSemPerfilInformadoEhRegular() {
        assertInstanceOf(ClienteRegular.class, new Cliente("Bruno", "Souza").getPerfil());
        assertInstanceOf(ClienteRegular.class, new Cliente().getPerfil());
        assertInstanceOf(ClienteRegular.class, new Cliente("Carla", "Lima", (IPerfil) null).getPerfil());
    }
}
