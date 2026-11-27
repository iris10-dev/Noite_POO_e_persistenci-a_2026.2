package negocio;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AtivoDAO implements IPersistencia<AtivoTI> {
    private final ConexaoBD conexao = new ConexaoBD();

    @Override
    public void salvar(AtivoTI ativo) {
        String sql = "INSERT INTO ativos (patrimonio, modelo, status, categoria, detalhe_especifico) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ativo.getcodigoPatrimonio());
            stmt.setString(2, ativo.getmodelo());
            stmt.setString(3, ativo.getstatus());
            stmt.setString(4, ativo.getClass().getSimpleName());
            stmt.setString(5, extrairDetalheEspecifico(ativo));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    ativo.setid(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao salvar ativo no banco: " + e.getMessage(), e);
        }
    }

    @Override
    public AtivoTI buscarPorId(int id) throws EquipamentoNaoEncontradoException {
        String sql = "SELECT * FROM ativos WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarAtivo(rs);
                }
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao consultar ativo por ID: " + e.getMessage(), e);
        }

        throw new EquipamentoNaoEncontradoException("Ativo com ID " + id + " não foi localizado no inventário.");
    }

    @Override
    public List<AtivoTI> listarTodos() {
        List<AtivoTI> lista = new ArrayList<>();
        String sql = "SELECT * FROM ativos";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montarAtivo(rs));
            }
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao listar ativos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizar(AtivoTI ativo) {
        String sql = "UPDATE ativos SET patrimonio = ?, modelo = ?, status = ?, detalhe_especifico = ? WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ativo.getcodigoPatrimonio());
            stmt.setString(2, ativo.getmodelo());
            stmt.setString(3, ativo.getstatus());
            stmt.setString(4, extrairDetalheEspecifico(ativo));
            stmt.setInt(5, ativo.getid());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao atualizar ativo: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(int id) {
        String sql = "DELETE FROM ativos WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao deletar ativo: " + e.getMessage(), e);
        }
    }

    private String extrairDetalheEspecifico(AtivoTI ativo) {
        if (ativo instanceof Servidor s) {
            return s.getIpEstatico() + ";" + s.getSistemaOperacional() + ";" + s.getCapacidadeRAM();
        } else if (ativo instanceof EstacaoTrabalho e) {
            return e.getUsuario() + ";" + e.getDepartamento();
        } else if (ativo instanceof DispositivoRede d) {
            return String.valueOf(d.getNumeroPortas());
        }
        return "";
    }

    private AtivoTI montarAtivo(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String patrimonio = rs.getString("patrimonio");
        String modelo = rs.getString("modelo");
        String status = rs.getString("status");
        String categoria = rs.getString("categoria");
        String detalhe = rs.getString("detalhe_especifico");

        AtivoTI ativo;
        switch (categoria) {
            case "Servidor" -> {
                String[] partes = detalhe.split(";");
                ativo = new Servidor(patrimonio, modelo, status, LocalDateTime.now(),
                        partes[0], partes[1], Integer.parseInt(partes[2]));
            }
            case "EstacaoTrabalho" -> {
                String[] partes = detalhe.split(";");
                ativo = new EstacaoTrabalho(patrimonio, modelo, status, LocalDateTime.now(),
                        partes[0], partes[1]);
            }
            default -> ativo = new DispositivoRede(patrimonio, modelo, status, LocalDateTime.now(),
                    Integer.parseInt(detalhe));
        }
        ativo.setid(id);
        return ativo;
    }
}