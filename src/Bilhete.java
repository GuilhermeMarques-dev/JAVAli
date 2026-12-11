import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bilhete {
    private static int proximoNumero = 1;
    private int numero;
    private Cliente cliente;
    private List<Voo> voos = new ArrayList<>();

    public Bilhete(Cliente cliente){
        if(cliente == null){
            throw new IllegalArgumentException("Erro, cliente inexistente");
        }
        this.cliente = cliente;
        this.numero = proximoNumero++;
    }

    public boolean adicionarVoo(Voo v){
        if(v == null){
            throw new IllegalArgumentException("Voo inexistente");
        }
        if(voos.isEmpty()) {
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

        double valor = calcularPrecoBase();
        valor = valor * getDesconto(); 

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

    public double getDesconto(){
        if (voos.isEmpty()) {
            return 1;
        }

        long dias = ChronoUnit.DAYS.between(LocalDate.now(), this.voos.get(0).getData());

        if(dias >= 120){
            return 0.92;
        } else if(dias >= 90){
            return 0.95;
        }
        return 1;
    }

    public ECidade getOrigem(){
        if (voos.isEmpty()) {
            return null;
        }
        return voos.get(0).getRota().getOrigem();
    }

    public ECidade getDestino(){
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

    public List<Voo> getVoos() {
        return Collections.unmodifiableList(voos);
    }

}