package dev.portfolio.jwt.dto.produtos;

import java.math.BigDecimal;

public record ProdutosResponseDTO(
        Long id,
        String nome,
        BigDecimal preco,
        Integer quantidade
) {
}
