package códigos;

import java.math.BigDecimal;
import códigos.Interfaces.TelaAviso;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Produto {
    private int idProduto;
    private String nome;
    private BigDecimal preco;
    private int quantidadeEstoque;
    private int idFornecedor;
    private int idCategoria;

    // Construtor vazio
    public Produto() {

    }

    // Construtor sem ID
    public Produto(String nome, BigDecimal preco, int quantidadeEstoque, int idFornecedor, int idCategoria) {
        this.nome = nome;
        this.preco = preco;
        this.quantidadeEstoque = quantidadeEstoque;
        this.idFornecedor = idFornecedor;
        this.idCategoria = idCategoria;
    }

    // Getters e Setters

    public int getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(int quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getIdFornecedor() {
        return idFornecedor;
    }

    public void setIdFornecedor(int idFornecedor) {
        this.idFornecedor = idFornecedor;
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        this.idCategoria = idCategoria;
    }

    public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO produto "
                + "(Nome, Preco, quantidadeEstoque, idFornecedor, idCategoria) "
                + "VALUES (?,?,?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, nome);
            stmt.setBigDecimal(2, preco);
            stmt.setInt(3, quantidadeEstoque);
            stmt.setInt(4, idFornecedor);
            stmt.setInt(5, idCategoria);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idProduto = rs.getInt(1);
                }
            }

            System.out.println("Produto cadastrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar produto: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar o produto.");
            return false;
        }
    }

    public boolean atualizar(Connection conexao) {
        String sql = "UPDATE produto SET "
                + "Nome = ?, Preco = ?, quantidadeEstoque = ?, idFornecedor = ?, idCategoria = ? "
                + "WHERE idProduto = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, nome);
            stmt.setBigDecimal(2, preco);
            stmt.setInt(3, quantidadeEstoque);
            stmt.setInt(4, idFornecedor);
            stmt.setInt(5, idCategoria);
            stmt.setInt(6, idProduto);

            stmt.executeUpdate();

            System.out.println("Produto atualizado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar o produto.");
            return false;
        }
    }

    public boolean excluir(Connection conexao) {
        String sql = "DELETE FROM produto WHERE idProduto = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);
            stmt.executeUpdate();

            System.out.println("Produto excluído com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir produto: " + e.getMessage());
            if (e.getErrorCode() == 547) {   // 547 = chave estrangeira
                TelaAviso.exibir("erro", "Não foi possível excluir", "Este produto está vinculado a vendas e não pode ser excluído.");
            } else {
                TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível excluir o produto.");
            }
            return false;
        }
    }
        // Desconta a quantidade vendida. Só desconta se houver estoque suficiente.
    public boolean baixarEstoque(Connection conexao, int quantidade) {
        String sql = "UPDATE produto SET quantidadeEstoque = quantidadeEstoque - ? "
                + "WHERE idProduto = ? AND quantidadeEstoque >= ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, quantidade);
            stmt.setInt(2, idProduto);
            stmt.setInt(3, quantidade);

            int linhas = stmt.executeUpdate();

            if (linhas == 0) {   // nenhuma linha alterada = estoque insuficiente
                TelaAviso.exibir("erro", "Estoque insuficiente", "Não há estoque suficiente deste produto para a quantidade informada.");
                return false;
            }

            System.out.println("Estoque atualizado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar estoque: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível atualizar o estoque.");
            return false;
        }
    }
}