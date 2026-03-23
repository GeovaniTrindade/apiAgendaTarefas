package br.com.cotiinformatica.repositories;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.cotiinformatica.entities.Tarefa;
import br.com.cotiinformatica.enums.Prioridade;
import br.com.cotiinformatica.factories.ConnectionFactory;

public class TarefaRepository {

	private ConnectionFactory connectionFactory = new ConnectionFactory();

	/*
	 * Método para inserir uma tarefa no banco de dados
	 */
	public void insert(Tarefa tarefa) {

		try {

			// Abrir conexão com o banco de dados
			var connection = connectionFactory.getConnection();

			// escrever o comando SQL que será executado no banco de dados
			var sql = "insert into tarefa(id, nome, data, prioridade, finalizado, categoria_id) values(?,?,?,?,?,?)";

			// executar o comando SQL no banco de dados passando os parâmetros
			var statement = connection.prepareStatement(sql);
			statement.setObject(1, tarefa.getId());
			statement.setString(2, tarefa.getNome());
			statement.setDate(3, java.sql.Date.valueOf(tarefa.getData()));
			statement.setString(4, tarefa.getPrioridade().toString());
			statement.setBoolean(5, tarefa.getFinalizado());
			statement.setObject(6, tarefa.getCategoria().getId());
			statement.execute();

			// fechando a conexão com o banco de dados
			connection.close();
		}

		catch (Exception e) {
			e.printStackTrace();

		}
	}

	/*
	 * Método para atualizar uma tarefa no banco de dados
	 */
	public boolean update(Tarefa tarefa) {

		try {

			// Abrir conexão com o banco de dados
			var connection = connectionFactory.getConnection();

			// Escrever o comando SQL
			var sql = "update tarefa set nome = ?, data = ?, prioridade = ?, finalizado = ?, categoria_id = ? where id = ?";

			// Executando o comando SQL no banco de dados
			var statement = connection.prepareStatement(sql);
			statement.setString(1, tarefa.getNome());
			statement.setDate(2, java.sql.Date.valueOf(tarefa.getData()));
			statement.setString(3, tarefa.getPrioridade().toString());
			statement.setBoolean(4, tarefa.getFinalizado());
			statement.setObject(5, tarefa.getCategoria().getId());
			statement.setObject(6, tarefa.getId());
			var rowsAffected = statement.executeUpdate();

			// fechar a conexão do banco de dados
			connection.close();

			return rowsAffected > 0;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}

	}

	/*
	 * Método para excluir uma tarefa no banco de dados
	 */
	public boolean delete(UUID id) {

		try {

			// Abrir conexão com o banco de dados
			var connection = connectionFactory.getConnection();

			var sql = "delete from tarefa where id = ?";

			var statement = connection.prepareStatement(sql);
			statement.setObject(1, id);
			var rowsAffectted = statement.executeUpdate();

			connection.close();

			return rowsAffectted > 0;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}

	}

	/*
	 * /* Método para consultar todas as tarefas no banco de dados
	 */
	public List<Tarefa> findAll() {
		try {

			// Abrir conexão com o banco de dados
			var connection = connectionFactory.getConnection();

			// Escrever o comando SQL
			var sql = " select id, nome, data, prioridade, finalizado from tarefa order by data ";

			// Executar o comando sql no banco de dados
			var statement = connection.prepareStatement(sql);
			var result = statement.executeQuery();

			// Criando uma lista de tarefas vazia
			var lista = new ArrayList<Tarefa>();
			// Ler cada registro (linha) obtido do banco de dados
			while (result.next()) {

				// Criando um objeto da classe de entidade e ler os campos do banco
				var tarefa = new Tarefa();

				tarefa.setId(UUID.fromString(result.getString("id")));
				tarefa.setNome(result.getString("nome"));
				tarefa.setData(LocalDate.parse(result.getString("data")));
				tarefa.setPrioridade(Prioridade.valueOf(result.getString("prioridade")));
				tarefa.setFinalizado(result.getBoolean("finalizado"));

				lista.add(tarefa);
				// Adicionar a tarefa na lista
			}

			// fechando a conexão com o banco de dados
			connection.close();

			// retornar a lista
			return lista;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
