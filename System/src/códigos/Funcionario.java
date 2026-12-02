package códigos;

import conexao.Conexao;
import códigos.Interfaces.TelaAviso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Funcionario {
    private int idFuncionario;
    private int nivelPermissao;
    private String nome;
    private String cargo;
    private String login;
    private String senha;
    
    // Construtor vazio
    public Funcionario() {
    
    }
    
    // Contrutor sem ID
    public Funcionario(int nivelPermissao, String nome, String cargo, String login, String senha) {
        this.nivelPermissao = nivelPermissao;
        this.nome = nome;
        this.cargo = cargo;
        this.login = login;
        this.senha = senha;
    }
    
    // Getters e Setters
    
    public int getIdFuncionario() {
        return idFuncionario;
    }
    
    public void setIdFuncionario(int idFuncionario) {
        this.idFuncionario = idFuncionario;
    }
    
    public int getNivelPermissao() {
        return nivelPermissao;
    }
    
    public void setNivel(int nivelPermissao) {
        this.nivelPermissao = nivelPermissao;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public String getCargo() {
        return cargo;
    }
    
    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
    
    public String getLogin() {
        return login;
    }
    
    public void setLogin(String login) {
        this.login = login;
    }
    
    public String getSenha() {
        return senha;
    }
    
    public void setSenha(String senha) {
        this.senha = senha;
    }
    
    public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO funcionario "
                + "(Nome, Cargo, Login, Senha, nivelPermissao) "
                + "VALUES (?,?,?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.setString(2, cargo);
            stmt.setString(3, login);
            stmt.setString(4, senha);
            stmt.setInt(5, nivelPermissao);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idFuncionario = rs.getInt(1);
                }
            }

            System.out.println("Funcionário cadastrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar funcionario: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar o funcionário.");
            return false;
        }
    }

    public boolean atualizar(Connection conexao) {
        String sql = "UPDATE funcionario SET "
                + "Nome = ?, Cargo = ?, Login = ?, Senha = ?, nivelPermissao = ? "
                + "WHERE idFuncionario = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setString(2, cargo);
            stmt.setString(3, login);
            stmt.setString(4, senha);
            stmt.setInt(5, nivelPermissao);
            stmt.setInt(6, idFuncionario);

            stmt.executeUpdate();

            System.out.println("Funcionário atualizado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar funcionario: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar o funcionário.");
            return false;
        }
    }

    public boolean excluir(Connection conexao) {
        String sql = "DELETE FROM funcionario WHERE idFuncionario = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idFuncionario);
            stmt.executeUpdate();

            System.out.println("Funcionário excluído com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir funcionario: " + e.getMessage());
            if (e.getErrorCode() == 547) {   // 547 = chave estrangeira
                TelaAviso.exibir("erro", "Não foi possível excluir", "Este funcionário está vinculado a vendas e não pode ser excluído.");
            } else {
                TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível excluir o funcionário.");
            }
            return false;
        }
    }
}