package códigos;

import códigos.Interfaces.TelaAviso;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class Venda {
    private int idVenda;
    private LocalDateTime dataVenda;
    private BigDecimal valorTotal;
    private int idCliente;
    private int idFuncionario;

    // Construtor vazio
    public Venda() {

    }

    // Construtor sem ID
    public Venda(LocalDateTime dataVenda, BigDecimal valorTotal, int idCliente, int idFuncionario) {
        this.dataVenda = dataVenda;
        this.valorTotal = valorTotal;
        this.idCliente = idCliente;
        this.idFuncionario = idFuncionario;
    }

    // Getters e Setters

    public int getIdVenda() {
        return idVenda;
    }

    public void setIdVenda(int idVenda) {
        this.idVenda = idVenda;
    }

    public LocalDateTime getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDateTime dataVenda) {
        this.dataVenda = dataVenda;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(int idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    // Grava a venda, o item e o desconto de estoque numa TRANSAÇÃO:
    // ou tudo é gravado, ou nada (se algo falhar, volta tudo atrás)
    public boolean inserir(Connection conexao, Item_Venda item) {
        String sql = "INSERT INTO venda "
                + "(dataVenda, ValorTotal, idCliente, idFuncionario) "
                + "VALUES (?,?,?,?)";

        try {
            conexao.setAutoCommit(false);   // inicia a transação

            try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                stmt.setTimestamp(1, Timestamp.valueOf(dataVenda));
                stmt.setBigDecimal(2, valorTotal);
                stmt.setInt(3, idCliente);
                stmt.setInt(4, idFuncionario);

                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        this.idVenda = rs.getInt(1);
                    }
                }
            }

            // item da venda (precisa do ID da venda que acabou de ser gerado)
            item.setIdVenda(idVenda);
            if (!item.inserir(conexao)) {
                conexao.rollback();
                return false;
            }

            // desconta do estoque (só desconta se houver quantidade suficiente)
            Produto produto = new Produto();
            produto.setIdProduto(item.getIdProduto());
            if (!produto.baixarEstoque(conexao, item.getQuantidade())) {
                conexao.rollback();
                return false;
            }

            conexao.commit();   // tudo certo: confirma
            System.out.println("Venda cadastrada com sucesso!");
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao cadastrar venda: " + e.getMessage());
            try {
                conexao.rollback();
            } catch (SQLException erroRollback) {
                System.err.println("Erro ao desfazer a venda: " + erroRollback.getMessage());
            }
            TelaAviso.exibir("erro", "Erro no banco de dados", "Não foi possível registrar a venda.");
            return false;

        } finally {
            try {
                conexao.setAutoCommit(true);   // volta ao normal
            } catch (SQLException e) {
                System.err.println("Erro ao restaurar a conexão: " + e.getMessage());
            }
        }
    }
}