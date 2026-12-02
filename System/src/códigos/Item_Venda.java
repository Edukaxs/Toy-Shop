package códigos;

import códigos.Interfaces.TelaAviso;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Item_Venda {
    private int idItemVenda;
    private int quantidade;
    private BigDecimal precoUnitario;
    private int idVenda;
    private int idProduto;

    // Construtor vazio
    public Item_Venda() {

    }

    // Construtor sem ID
    public Item_Venda(int quantidade, BigDecimal precoUnitario, int idVenda, int idProduto) {
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.idVenda = idVenda;
        this.idProduto = idProduto;
    }

    // Getters e Setters

    public int getIdItemVenda() {
        return idItemVenda;
    }

    public void setIdItemVenda(int idItemVenda) {
        this.idItemVenda = idItemVenda;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(BigDecimal precoUnitario) {
        this.precoUnitario = precoUnitario;
    }

    public int getIdVenda() {
        return idVenda;
    }

    public void setIdVenda(int idVenda) {
        this.idVenda = idVenda;
    }

    public int getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(int idProduto) {
        this.idProduto = idProduto;
    }

    public boolean inserir(Connection conexao) {
        String sql = "INSERT INTO item_venda "
                + "(Quantidade, precoUnitario, idVenda, idProduto) "
                + "VALUES (?,?,?,?)";

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, quantidade);
            stmt.setBigDecimal(2, precoUnitario);
            stmt.setInt(3, idVenda);
            stmt.setInt(4, idProduto);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    this.idItemVenda = rs.getInt(1);
                }
            }

            System.out.println("Item da venda cadastrado com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar item da venda: " + e.getMessage());
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível cadastrar o item da venda.");
            return false;
        }
    }
}