package br.com.cotiinformatica.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.cotiinformatica.entities.Categoria;
import br.com.cotiinformatica.factories.ConnectionFactory;

public class CategoriaRepository {

	/*
	 * Método para consultar todas as categorias
	 * cadastradas no banco de dados
	 */
	public List<Categoria> findAll() throws Exception {
		
		//Abrir conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		//Escrever a instrução SQL
		var sql = """
					select id, nome from categoria
					order by nome
				""";
		
		//Executando a instrução SQL no banco de dados
		var statement = connection.prepareStatement(sql);
		var result = statement.executeQuery();
		
		//Criando uma lista de categorias
		var lista = new ArrayList<Categoria>();
		
		//Percorrendo cada registro obtido do banco de dados
		while(result.next()) {
			var categoria = new Categoria();
			categoria.setId(UUID.fromString(result.getString("id")));
			categoria.setNome(result.getString("nome"));
			lista.add(categoria); //adicionando na lista
		}
		
		//Fechando a conexão do banco de dados
		connection.close();
		
		//retornar a lista
		return lista;
	}
}
