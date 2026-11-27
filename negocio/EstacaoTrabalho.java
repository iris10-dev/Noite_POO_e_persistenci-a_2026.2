 package negocio;

import java.time.LocalDateTime;

public class EstacaoTrabalho extends AtivoTI {
    private String usuario;
    private String departamento;

    public EstacaoTrabalho(String codigoPatrimonio, String modelo, String status,
            LocalDateTime dataAquisicao, String usuario, String departamento) {
        super(codigoPatrimonio, modelo, status, dataAquisicao);
        this.usuario = usuario;
        this.departamento = departamento;
    }

    public String getUsuario() {
        return this.usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getDepartamento() {
        return this.departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    @Override
    public double calcularCustoManutencaoMensal() {
        return 80.0;
    }
}