package br.com.cotiinformatica.repositories;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.cotiinformatica.dtos.responses.MediaPrecoCategoriaResponseDto;
import br.com.cotiinformatica.dtos.responses.SomaQtdCategoriaResponseDto;
import br.com.cotiinformatica.entities.Categoria;
import br.com.cotiinformatica.entities.Produto;
import br.com.cotiinformatica.factories.ConnectionFactory;

public class ProdutoRepository {

	/*
	 * Método para inserir um produto no banco de dados
	 */
	public void insert(Produto produto) throws Exception {
		
		//Abrindo conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		//escrever o comando SQL (query) que será executado no banco de dados
		var sql = """
					insert into produto(id, nome, preco, quantidade, datahoracriacao, ativo, categoria_id)
					values(?,?,?,?,?,?,?)
				""";
		
		//Executando o comando SQL no banco de dados
		var statement = connection.prepareStatement(sql);
		statement.setObject(1, produto.getId());
		statement.setString(2, produto.getNome());
		statement.setDouble(3, produto.getPreco().doubleValue());
		statement.setInt(4, produto.getQuantidade());
		statement.setTimestamp(5, Timestamp.valueOf(produto.getDataHoraCriacao()));
		statement.setBoolean(6, produto.getAtivo());
		statement.setObject(7, produto.getCategoria().getId());
		statement.execute(); //executando
		
		//fechando a conexão
		connection.close();
	}
	
	/*
	 * Método para atualizar os dados de um produto no banco de dados
	 */
	public boolean update(Produto produto) throws Exception {
		
		//Abrindo conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					update produto
					set
						nome = ?,
						preco = ?,
						quantidade = ?,
						categoria_id = ?
					where
						id = ?
					and
						ativo = true
				""";
		
		//executando o comando SQL no banco de dados
		var statement = connection.prepareStatement(sql);
		statement.setString(1, produto.getNome());
		statement.setDouble(2, produto.getPreco().doubleValue());
		statement.setInt(3, produto.getQuantidade());
		statement.setObject(4, produto.getCategoria().getId());
		statement.setObject(5, produto.getId());
		var rowsAffected = statement.executeUpdate();
		
		connection.close();
		
		return rowsAffected > 0;
	}
	
	/*
	 * Método para fazer a exclusão virtual do produto, ou seja,
	 * alterar a flag 'ativo' do produto para valor 'falso'
	 */
	public boolean delete(UUID id) throws Exception {
		
		//Abrindo a conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					update produto
					set
						ativo = false
					where 
						id = ?
					and
						ativo = true
				""";
		
		var statement = connection.prepareStatement(sql);
		statement.setObject(1, id);
		var rowsAffected = statement.executeUpdate();
		
		connection.close();
		
		return rowsAffected > 0;
	}
	
	/*
	 * Método para consultar todos os produtos ativos do banco de dados
	 */
	public List<Produto> findAll() throws Exception {
		
		//Abrindo conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					select 
						p.id,
						p.nome,
						p.preco,
						p.quantidade,
						p.datahoracriacao,
						p.ativo,
						c.id as idcategoria,
						c.nome as nomecategoria
					from produto p
					inner join categoria c
					on c.id = p.categoria_id
					where p.ativo = true
					order by p.nome
				""";
		
		var statement = connection.prepareStatement(sql);
		var result = statement.executeQuery();
		
		var lista = new ArrayList<Produto>();
		
		while(result.next()) {
			
			var produto = new Produto();
			produto.setCategoria(new Categoria());
			
			produto.setId(UUID.fromString(result.getString("id")));
			produto.setNome(result.getString("nome"));
			produto.setPreco(BigDecimal.valueOf(result.getDouble("preco")));
			produto.setQuantidade(result.getInt("quantidade"));
			produto.setDataHoraCriacao(result.getTimestamp("datahoracriacao").toLocalDateTime());
			produto.setAtivo(result.getBoolean("ativo"));
			
			produto.getCategoria().setId(UUID.fromString(result.getString("idcategoria")));
			produto.getCategoria().setNome(result.getString("nomecategoria"));
			
			lista.add(produto); //adicionar o produto dentro da lista
		}
		
		connection.close();
		return lista;
	}
	
	/*
	 * Método para consultar 1 produto no banco de dados através do ID
	 */
	public Produto findById(UUID id) throws Exception {
		
		//Abrindo conexão com o banco de dados
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					select 
						p.id,
						p.nome,
						p.preco,
						p.quantidade,
						p.datahoracriacao,
						p.ativo,
						c.id as idcategoria,
						c.nome as nomecategoria
					from produto p
					inner join categoria c
					on c.id = p.categoria_id
					where p.ativo = true
					and p.id = ?
				""";
		
		var statement = connection.prepareStatement(sql);
		statement.setObject(1, id);
		var result = statement.executeQuery();
		
		Produto produto = null;
		
		if(result.next()) {
			
			produto = new Produto();
			produto.setCategoria(new Categoria());
			
			produto.setId(UUID.fromString(result.getString("id")));
			produto.setNome(result.getString("nome"));
			produto.setPreco(BigDecimal.valueOf(result.getDouble("preco")));
			produto.setQuantidade(result.getInt("quantidade"));
			produto.setDataHoraCriacao(result.getTimestamp("datahoracriacao").toLocalDateTime());
			produto.setAtivo(result.getBoolean("ativo"));
			
			produto.getCategoria().setId(UUID.fromString(result.getString("idcategoria")));
			produto.getCategoria().setNome(result.getString("nomecategoria"));
		}
		
		connection.close();
		return produto;
	}	
	
	/*
	 * Consulta para retornar o total da quantidade 
	 * de produtos por cada categoria
	 */	
	public List<SomaQtdCategoriaResponseDto> groupByQuantidadeCategoria() throws Exception {
		
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					select 	
						c.nome as nome_categoria,
						sum(p.quantidade) as quantidade_total
					from
						produto p
					inner join
						categoria c
					on c.id = p.categoria_id
					where p.ativo = true
					group by
						nome_categoria
					order by
						quantidade_total desc;
				""";
		
		var statement = connection.prepareStatement(sql);
		var result = statement.executeQuery();
		
		var lista = new ArrayList<SomaQtdCategoriaResponseDto>();
		
		while(result.next()) {
			var response = new SomaQtdCategoriaResponseDto();
			response.setNomeCategoria(result.getString("nome_categoria"));
			response.setTotalQuantidade(result.getInt("quantidade_total"));
			
			lista.add(response);
		}
	
		connection.close();
		
		return lista;
	}	
	
	/*
	 * Consulta para retornar a média de preços 
	 * de produtos por cada categoria
	 */	
	public List<MediaPrecoCategoriaResponseDto> groupByMediaCategoria() throws Exception {
		
		var connection = ConnectionFactory.getConnection();
		
		var sql = """
					select
						c.nome as nome_categoria,
						round(avg(p.preco),2) as media_preco
					from
						produto p
					inner join 
						categoria c
					on
						c.id = p.categoria_id
					where p.ativo = true
					group by
						nome_categoria
					order by
						media_preco desc;
				""";
		
		var statement = connection.prepareStatement(sql);
		var result = statement.executeQuery();
		
		var lista = new ArrayList<MediaPrecoCategoriaResponseDto>();
		
		while(result.next()) {
			var response = new MediaPrecoCategoriaResponseDto();
			response.setNomeCategoria(result.getString("nome_categoria"));
			response.setMediaPreco(result.getDouble("media_preco"));
			
			lista.add(response);
		}
	
		connection.close();
		
		return lista;
	}	
	
}
