package negocio;

import java.time.LocalDateTime;

public class ChamadoSuporte implements INotificavel {
    private static int contadorID = 0;

    private int id;
    private String titulo;
    private String descricao;
    private String prioridade; // "Baixa", "Media", "Alta"
    private LocalDateTime dataAbertura;
    private boolean aberto;
    private AtivoTI ativoRelacionado;

    public ChamadoSuporte(String titulo, String descricao, String prioridade,
            LocalDateTime dataAbertura, AtivoTI ativoRelacionado) {
        contadorID++;
        this.id = contadorID;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.dataAbertura = dataAbertura;
        this.aberto = true;
        this.ativoRelacionado = ativoRelacionado;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getPrioridade() {
        return this.prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public LocalDateTime getDataAbertura() {
        return this.dataAbertura;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public boolean isAberto() {
        return this.aberto;
    }

    public void fecharChamado() {
        this.aberto = false;
    }

    public AtivoTI getAtivoRelacionado() {
        return this.ativoRelacionado;
    }

    public void setAtivoRelacionado(AtivoTI ativoRelacionado) {
        this.ativoRelacionado = ativoRelacionado;
    }

    @Override
    public void enviarAlerta(String mensagem) {
        System.out.println("[SISTEMA DE ALERTA - Chamado #" + this.id + "]: " + mensagem);
    }
}