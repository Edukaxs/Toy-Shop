package códigos;

import conexao.Conexao;
import códigos.Interfaces.TelaAviso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Categoria {
    private int idCategoria;
    private String nome;
    private String descricao;
    
    
    // Contrutor vazio
    public Categoria() {
        
    }
    
    // Contrutor sem ID
    public Categoria(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }
    
    // Getters e Setters
    public int getIdCategoria() {
        return idCategoria;
    }
    
    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getDescricao() {
        return descricao;
    }
    
    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
    
    public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO categoria "
                + "(Nome, Descricao) "
                + "VALUES (?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.setString(2, descricao);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idCategoria = rs.getInt(1);
                }
            }

            System.out.println("Categoria cadastrada com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar categoria: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar a categoria.");
            return false;
        }
    }

    public boolean atualizar(Connection conexao) {
        String sql = "UPDATE categoria SET "
                + "Nome = ?, Descricao = ? "
                + "WHERE idCategoria = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, descricao);
            stmt.setInt(3, idCategoria);

            stmt.executeUpdate();

            System.out.println("Categoria atualizada com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar categoria: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar a categoria.");
            return false;
        }
    }

    public boolean excluir(Connection conexao) {
        String sql = "DELETE FROM categoria WHERE idCategoria = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCategoria);
            stmt.executeUpdate();

            System.out.println("Categoria excluída com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir categoria: " + e.getMessage());
            if (e.getErrorCode() == 547) {   // 547 = chave estrangeira
                TelaAviso.exibir("erro", "Não foi possível excluir", "Esta categoria está vinculada a produtos e não pode ser excluída.");
            } else {
                TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível excluir a categoria.");
            }
            return false;
        }
    }
}