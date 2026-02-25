package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

	// Configurações do banco (padrão do XAMPP geralmente é root sem senha)
	private static final String URL = "jdbc:mysql://localhost:3306/loja";
	private static final String USER = "root";
	private static final String PASSWORD = ""; // Se você configurou senha no XAMPP, coloque aqui

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		Connection conn = null;

		try {
			// 1. CONECTAR AO BANCO
			System.out.println("Conectando ao banco de dados...");
			conn = DriverManager.getConnection(URL, USER, PASSWORD);
			System.out.println("Conexão realizada com sucesso!");

			// 2. INSERIR UM PRODUTO (CREATE)
			System.out.print("\nDigite o nome do produto para cadastrar: ");
			String nome = sc.nextLine();
			System.out.print("Digite o preço: ");
			double preco = sc.nextDouble();

			String sqlInserir = "INSERT INTO produtos (nome, preco) VALUES (?, ?)";

			// PreparedStatement é mais seguro e evita SQL Injection
			PreparedStatement st = conn.prepareStatement(sqlInserir);
			st.setString(1, nome); // Substitui o primeiro ?
			st.setDouble(2, preco); // Substitui o segundo ?

			int linhasAfetadas = st.executeUpdate(); // Executa o comando
			System.out.println("Sucesso! " + linhasAfetadas + " produto(s) adicionado(s).");

			st.close(); // Fecha o statement de inserção

			// 3. LER OS DADOS (READ)
			System.out.println("\n--- LISTA DE PRODUTOS NO BANCO ---");
			String sqlLer = "SELECT * FROM produtos";
			PreparedStatement st2 = conn.prepareStatement(sqlLer);
			ResultSet rs = st2.executeQuery(); // Executa a consulta e guarda o resultado

			while (rs.next()) {
				// Pega os dados de cada coluna
				int id = rs.getInt("id");
				String nomeDb = rs.getString("nome");
				double precoDb = rs.getDouble("preco");

				System.out.println(id + " - " + nomeDb + " | R$ " + String.format("%.2f", precoDb));
			}

			// Fechar recursos de leitura
			rs.close();
			st2.close();

		} catch (SQLException e) {
			System.out.println("Erro na operação com o banco: " + e.getMessage());
		} finally {
			// 4. FECHAR CONEXÃO FINAL
			try {
				if (conn != null)
					conn.close();
				if (sc != null)
					sc.close();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
}
