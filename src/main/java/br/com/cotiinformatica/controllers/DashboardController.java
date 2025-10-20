package br.com.cotiinformatica.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cotiinformatica.repositories.ProdutoRepository;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

	@GetMapping("categoria-quantidade")
	public ResponseEntity<?> getCategoriaQuantidade() {
		try {
			var produtoRepository = new ProdutoRepository();
			var lista = produtoRepository.groupByQuantidadeCategoria();
			
			return ResponseEntity.ok(lista);
		}
		catch(Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}
	
	@GetMapping("categoria-mediapreco")
	public ResponseEntity<?> getCategoriaMediaPreco() {
		try {
			var produtoRepository = new ProdutoRepository();
			var lista = produtoRepository.groupByMediaCategoria();
			
			return ResponseEntity.ok(lista);
		}
		catch(Exception e) {
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}
}
