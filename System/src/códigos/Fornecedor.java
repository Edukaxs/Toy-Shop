package códigos;

import conexao.Conexao;
import códigos.Interfaces.TelaAviso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Fornecedor {
    private int idFornecedor;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;
    
    
    // Contrutor vazio
    public Fornecedor() {
        
    }
    
    // Contrutor sem ID
    public Fornecedor(String nome, String cnpj, String telefone, String email) {
        this.nome = nome;
        this.cnpj = cnpj;
        this.telefone = telefone;
        this.email = email;
    }
    
    // Getters e Setters
    public int getIdFornecedor() {
        return idFornecedor;
    }
    
    public void setIdFornecedor(int idFornecedor) {
        this.idFornecedor = idFornecedor;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getCnpj() {
        return cnpj;
    }
    
    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }
    
    public String getTelefone() {
        return telefone;
    }
    
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO fornecedor "
                + "(Nome, CNPJ, Telefone, Email) "
                + "VALUES (?,?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.setString(2, cnpj);
            stmt.setString(3, telefone);
            stmt.setString(4, email);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idFornecedor = rs.getInt(1);
                }
            }

            System.out.println("Fornecedor cadastrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar fornecedor: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar o fornecedor.");
            return false;
        }
    }

    public boolean atualizar(Connection conexao) {
        String sql = "UPDATE fornecedor SET "
                + "Nome = ?, CNPJ = ?, Telefone = ?, Email = ? "
                + "WHERE idFornecedor = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, cnpj);
            stmt.setString(3, telefone);
            stmt.setString(4, email);
            stmt.setInt(5, idFornecedor);

            stmt.executeUpdate();

            System.out.println("Fornecedor atualizado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar fornecedor: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar o fornecedor.");
            return false;
        }
    }

    public boolean excluir(Connection conexao) {
        String sql = "DELETE FROM fornecedor WHERE idFornecedor = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idFornecedor);
            stmt.executeUpdate();

            System.out.println("Fornecedor excluído com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir fornecedor: " + e.getMessage());
            if (e.getErrorCode() == 547) {   // 547 = chave estrangeira
                TelaAviso.exibir("erro", "Não foi possível excluir", "Este fornecedor está vinculado a produtos e não pode ser excluído.");
            } else {
                TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível excluir o fornecedor.");
            }
            return false;
        }
    }
}