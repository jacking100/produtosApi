package br.com.cotiinformatica.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cotiinformatica.repositories.CategoriaRepository;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

	@GetMapping
	public ResponseEntity<?> getAll() {
		try {
			var categoriaRepository = new CategoriaRepository();
			var lista = categoriaRepository.findAll();
			
			//retornar sucesso (HTTP 200 - OK)
			return ResponseEntity.status(200).body(lista);
		}
		catch(Exception e) {
			//retornar erro (HTTP 500 - INTERNAL SERVER ERROR)
			return ResponseEntity.status(500).body(e.getMessage());
		}
	}
}
