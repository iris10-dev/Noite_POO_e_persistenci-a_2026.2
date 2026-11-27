package negocio;

import java.time.LocalDateTime;

public class Servidor extends AtivoTI {
    private String ipEstatico;
    private String sistemaOperacional;
    private int capacidadeRAM;

    public Servidor(String codigoPatrimonio, String modelo, String status,
            LocalDateTime dataAquisicao, String ipEstatico, String sistemaOperacional, int capacidadeRAM) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        this.ipEstatico = ipEstatico;
        this.sistemaOperacional = sistemaOperacional;
        this.capacidadeRAM = capacidadeRAM;
    }

    public String getIpEstatico() {
        return this.ipEstatico;
    }

    public void setIpEstatico(String ipEstatico) {
        this.ipEstatico = ipEstatico;
    }

    public String getSistemaOperacional() {
        return this.sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    public int getCapacidadeRAM() {
        return this.capacidadeRAM;
    }

    public void setCapacidadeRAM(int capacidadeRAM) {
        this.capacidadeRAM = capacidadeRAM;
    }

    @Override
    public double calcularCustoManutencaoMensal() {
        return 200.0 + (this.capacidadeRAM * 50.0);
    }
}