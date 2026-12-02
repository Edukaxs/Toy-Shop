package códigos;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import códigos.Interfaces.TelaAviso;

public class Cliente {
    private int idCliente;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;
    private String endereco;
    
    
    // Contrutor vazio
    public Cliente() {
        
    }
    
    // Contrutor sem ID
    public Cliente(String nome, String cpf, String telefone, String email, String endereco) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.email = email;
        this.endereco = endereco;
    }
    
    // Getters e Setters
    
    public int getIdCliente() {
        return idCliente;
    }
    
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getCpf() {
        return cpf;
    }
    
    public void setCpf(String cpf) {
        this.cpf = cpf;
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
    
    public String getEndereco() {
        return endereco;
    }
    
    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }
    
        public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO cliente "
                + "(Nome, CPF, Telefone, Email, Endereco) "
                + "VALUES (?,?,?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.setString(2, cpf);
            stmt.setString(3, telefone);
            stmt.setString(4, email);
            stmt.setString(5, endereco);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idCliente = rs.getInt(1);
                }
            }

            System.out.println("Cliente cadastrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar cliente: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar o cliente.");
            return false;
        }
    }

    public boolean atualizar(Connection conexao) {
        String sql = "UPDATE cliente SET "
                + "Nome = ?, CPF = ?, Telefone = ?, Email = ?, Endereco = ? "
                + "WHERE idCliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, cpf);
            stmt.setString(3, telefone);
            stmt.setString(4, email);
            stmt.setString(5, endereco);
            stmt.setInt(6, idCliente);

            stmt.executeUpdate();

            System.out.println("Cliente atualizado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar cliente: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar o cliente.");
            return false;
        }
    }

    public boolean excluir(Connection conexao) {
        String sql = "DELETE FROM cliente WHERE idCliente = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCliente);
            stmt.executeUpdate();

            System.out.println("Cliente excluído com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir cliente: " + e.getMessage());
            if (e.getErrorCode() == 547) {   // 547 = chave estrangeira
                TelaAviso.exibir("erro", "Não foi possível excluir", "Este cliente está vinculado a vendas e não pode ser excluído.");
            } else {
                TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível excluir o cliente.");
            }
            return false;
        }
    }
}