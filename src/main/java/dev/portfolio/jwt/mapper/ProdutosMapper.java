package dev.portfolio.jwt.mapper;

import dev.portfolio.jwt.dto.produtos.ProdutosResponseDTO;
import dev.portfolio.jwt.model.Produtos;

public class ProdutosMapper {

    public ProdutosMapper() {
    }

    public static ProdutosResponseDTO toDTO(Produtos produtos) {
        return new ProdutosResponseDTO(
                produtos.getId(),
                produtos.getNome(),
                produtos.getPreco(),
                produtos.getQuantidade(),
                produtos.getImagemUrl()
        );
    }
}
