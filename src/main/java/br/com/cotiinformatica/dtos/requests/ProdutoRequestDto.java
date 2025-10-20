package br.com.cotiinformatica.dtos.requests;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ProdutoRequestDto {

	private String nome; //nome do produto
	private Double preco; //preço do produto
	private Integer quantidade; //quantidade do produto
	private UUID categoriaId; //id da categoria
}
