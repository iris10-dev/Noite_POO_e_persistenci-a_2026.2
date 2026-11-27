package negocio;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChamadoDAO implements IPersistencia<ChamadoSuporte> {
    private final ConexaoBD conexao = new ConexaoBD();
    private final AtivoDAO ativoDAO = new AtivoDAO();

    @Override
    public void salvar(ChamadoSuporte chamado) {
        String sql = "INSERT INTO chamados (titulo, descricao, prioridade, aberto, ativo_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, chamado.getTitulo());
            stmt.setString(2, chamado.getDescricao());
            stmt.setString(3, chamado.getPrioridade());
            stmt.setInt(4, chamado.isAberto() ? 1 : 0);
            stmt.setInt(5, chamado.getAtivoRelacionado().getid());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    chamado.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao salvar chamado: " + e.getMessage(), e);
        }
    }

    @Override
    public ChamadoSuporte buscarPorId(int id) throws EquipamentoNaoEncontradoException {
        String sql = "SELECT * FROM chamados WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarChamado(rs);
                }
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao buscar chamado: " + e.getMessage(), e);
        }

        throw new EquipamentoNaoEncontradoException("Chamado #" + id + " não encontrado.");
    }

    @Override
    public List<ChamadoSuporte> listarTodos() {
        List<ChamadoSuporte> lista = new ArrayList<>();
        String sql = "SELECT * FROM chamados";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                try {
                    lista.add(montarChamado(rs));
                } catch (EquipamentoNaoEncontradoException e) {
                    System.err.println("Aviso: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao listar chamados: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizar(ChamadoSuporte chamado) {
        String sql = "UPDATE chamados SET titulo = ?, descricao = ?, prioridade = ?, aberto = ? WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, chamado.getTitulo());
            stmt.setString(2, chamado.getDescricao());
            stmt.setString(3, chamado.getPrioridade());
            stmt.setInt(4, chamado.isAberto() ? 1 : 0);
            stmt.setInt(5, chamado.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao atualizar chamado: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(int id) {
        String sql = "DELETE FROM chamados WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao deletar chamado: " + e.getMessage(), e);
        }
    }

    private ChamadoSuporte montarChamado(ResultSet rs) throws SQLException, EquipamentoNaoEncontradoException {
        int id = rs.getInt("id");
        String titulo = rs.getString("titulo");
        String descricao = rs.getString("descricao");
        String prioridade = rs.getString("prioridade");
        boolean aberto = rs.getInt("aberto") == 1;
        int ativoId = rs.getInt("ativo_id");

        AtivoTI ativo = ativoDAO.buscarPorId(ativoId);
        ChamadoSuporte chamado = new ChamadoSuporte(titulo, descricao, prioridade, LocalDateTime.now(), ativo);
        chamado.setId(id);
        if (!aberto) {
            chamado.fecharChamado();
        }
        return chamado;
    }
}