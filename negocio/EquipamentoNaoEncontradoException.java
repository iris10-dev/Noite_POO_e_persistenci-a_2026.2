package negocio;

public class EquipamentoNaoEncontradoException extends Exception {
    public EquipamentoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}