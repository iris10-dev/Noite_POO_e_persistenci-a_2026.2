package negocio;

import java.time.LocalDateTime;

public class DispositivoRede extends AtivoTI {
    private int numeroPortas;

    public DispositivoRede(String codigoPatrimonio, String modelo, String status,
            LocalDateTime dataAquisicao, int numeroPortas) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        this.numeroPortas = numeroPortas;
    }

    public int getNumeroPortas() {
        return this.numeroPortas;
    }

    public void setNumeroPortas(int numeroPortas) {
        this.numeroPortas = numeroPortas;
    }

    @Override
    public double calcularCustoManutencaoMensal() {
        return this.numeroPortas * 200.0;
    }
}