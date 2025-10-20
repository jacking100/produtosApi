package br.com.cotiinformatica.dtos.responses;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SomaQtdCategoriaResponseDto {

	private String nomeCategoria;
	private Integer totalQuantidade;
}
