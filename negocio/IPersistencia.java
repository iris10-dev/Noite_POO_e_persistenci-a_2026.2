package negocio;

import java.util.List;

public interface IPersistencia<T> {
    void salvar(T entidade);
    T buscarPorId(int id) throws EquipamentoNaoEncontradoException;
    List<T> listarTodos();
    void atualizar(T entidade);
    void deletar(int id);
}