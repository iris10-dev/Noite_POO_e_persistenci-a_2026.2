package negocio;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class AtivoTI {
    protected static int contadorID = 0;

    protected int id;
    protected String codigoPatrimonio;
    protected String modelo;
    protected String status;
    protected LocalDateTime dataAquisicao;

    // Construtor 1: Completo
    public AtivoTI(String codigoPatrimonio, String modelo, String status, LocalDateTime dataAquisicao) {
        contadorID++;
        this.id = contadorID;
        this.codigoPatrimonio = codigoPatrimonio;
        this.modelo = modelo;
        this.status = status;
        this.dataAquisicao = dataAquisicao;
    }

    // Construtor 2: Status e Data padrão
    public AtivoTI(String codigoPatrimonio, String modelo) {
        this(codigoPatrimonio, modelo, "Ativo", LocalDateTime.now());
    }

    // Construtor 3: Mínimo (apenas patrimônio)
    public AtivoTI(String codigoPatrimonio) {
        this(codigoPatrimonio, "Modelo Não Informado", "Ativo", LocalDateTime.now());
    }

    public int getid() { return this.id; }
    public String getcodigoPatrimonio() { return this.codigoPatrimonio; }
    public String getmodelo() { return this.modelo; }
    public String getstatus() { return this.status; }
    public LocalDateTime getdataAquisicao() { return this.dataAquisicao; }

    public void setid(int id) { this.id = id; }
    public void setcodigoPatrimonio(String codigoPatrimonio) { this.codigoPatrimonio = codigoPatrimonio; }
    public void setmodelo(String modelo) { this.modelo = modelo; }
    public void setstatus(String status) { this.status = status; }
    public void setdataAquisicao(LocalDateTime dataAquisicao) { this.dataAquisicao = dataAquisicao; }

    public abstract double calcularCustoManutencaoMensal();

    @Override
    public String toString() {
        return String.format("[%s] ID: %d | Patrimônio: %s | Modelo: %s | Status: %s | Manutenção: R$ %.2f",
                this.getClass().getSimpleName(), id, codigoPatrimonio, modelo, status, calcularCustoManutencaoMensal());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof AtivoTI outro)) return false;
        return Objects.equals(this.codigoPatrimonio, outro.codigoPatrimonio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoPatrimonio);
    }
}