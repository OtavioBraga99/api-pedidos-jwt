package dev.portfolio.jwt.dto.produtos;

import dev.portfolio.jwt.model.Produtos;

import java.math.BigDecimal;

public record ProdutosResponseDTO(
        Long id,
        String nome,
        BigDecimal preco,
        Integer quantidade,
        String imagemUrl
) {
    public ProdutosResponseDTO(Produtos produtos) {
        this(
                produtos.getId(),
                produtos.getNome(),
                produtos.getPreco(),
                produtos.getQuantidade(),
                produtos.getImagemUrl()
        );
    }
}
