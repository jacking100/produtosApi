package br.com.cotiinformatica.controllers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cotiinformatica.dtos.requests.ProdutoRequestDto;
import br.com.cotiinformatica.entities.Categoria;
import br.com.cotiinformatica.entities.Produto;
import br.com.cotiinformatica.repositories.ProdutoRepository;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProdutoController {

	@PostMapping
	public ResponseEntity<?> post(@RequestBody ProdutoRequestDto request) {
		try {
						
			var produto = new Produto(); //instanciando produto
			produto.setCategoria(new Categoria()); //instanciando categoria
			
			produto.setId(UUID.randomUUID()); //gerando um ID aleatório
			produto.setNome(request.getNome()); //capturando o nome do produto
			produto.setPreco(BigDecimal.valueOf(request.getPreco())); //capturando o preço do produto
			produto.setQuantidade(request.getQuantidade()); //capturando a quantidade do produto
			produto.getCategoria().setId(request.getCategoriaId()); //capturando o id da categoria
			produto.setDataHoraCriacao(LocalDateTime.now()); //gerando a data e hora atual
			produto.setAtivo(true); //preenchendo o campo ativo = true
			
			//gravando no banco de dados
			var produtoRepository = new ProdutoRepository();
			produtoRepository.insert(produto);
			
			//HTTP 200 (OK)
			return ResponseEntity.ok().body("Produto cadastrado com sucesso.");
		}
		catch(Exception e) {
			//HTTP 500 (INTERNAL SERVER ERROR)
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@PutMapping("{id}")
	public ResponseEntity<?> put(@PathVariable UUID id, @RequestBody ProdutoRequestDto request) {
		try {
			
			var produto = new Produto(); //instanciando produto
			produto.setCategoria(new Categoria()); //instanciando categoria
			
			produto.setId(id); //capturando o id do produto
			produto.setNome(request.getNome()); //capturando o nome do produto
			produto.setPreco(BigDecimal.valueOf(request.getPreco())); //capturando o preço do produto
			produto.setQuantidade(request.getQuantidade()); //capturando a quantidade do produto
			produto.getCategoria().setId(request.getCategoriaId()); //capturando o id da categoria
			
			var produtoRepository = new ProdutoRepository();
			
			//atualizando no banco de dados
			if(produtoRepository.update(produto)) {
				//HTTP 200 (OK)
				return ResponseEntity.ok().body("Produto atualizado com sucesso.");		
			}
			else {
				//HTTP 404 (NOT FOUND)
				return ResponseEntity.status(404).body("Produto não encontrado para edição.");
			}	
		}
		catch(Exception e) {
			//HTTP 500 (INTERNAL SERVER ERROR)
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@DeleteMapping("{id}")
	public ResponseEntity<?> delete(@PathVariable UUID id) {
		try {
			
			var produtoRepository = new ProdutoRepository();
			
			//excluindo o produto
			if(produtoRepository.delete(id)) {
				//HTTP 200 (OK)
				return ResponseEntity.ok().body("Produto excluído com sucesso.");		
			}
			else {
				//HTTP 404 (NOT FOUND)
				return ResponseEntity.status(404).body("Produto não encontrado para exclusão.");
			}
		}
		catch(Exception e) {
			//HTTP 500 (INTERNAL SERVER ERROR)
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@GetMapping
	public ResponseEntity<?> getAll() {
		try {
			
			//Fazendo a consulta de produtos
			var produtoRepository = new ProdutoRepository();
			var lista = produtoRepository.findAll();
			
			//HTTP 200 (OK)
			return ResponseEntity.ok().body(lista);
		}
		catch(Exception e) {
			//HTTP 500 (INTERNAL SERVER ERROR)
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}
	
	@GetMapping("{id}")
	public ResponseEntity<?> getById(@PathVariable UUID id) {
		
		try {
			
			var produtoRepository = new ProdutoRepository();
			var produto = produtoRepository.findById(id);
			
			if(produto != null) {
				//HTTP 200 (OK)
				return ResponseEntity.ok().body(produto);
			}
			else {
				//HTTP 404 (NOT FOUND)
				return ResponseEntity.status(404).body("Produto não encontrado.");
			}		
		}
		catch(Exception e) {
			//HTTP 500 (INTERNAL SERVER ERROR)
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}
	
}









