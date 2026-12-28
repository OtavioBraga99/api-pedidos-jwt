package dev.portfolio.jwt.services;

import dev.portfolio.jwt.dto.item_pedido.ItemRequestDTO;
import dev.portfolio.jwt.dto.pedidos.PedidoRequestDTO;
import dev.portfolio.jwt.exceptions.EstoqueInsuficienteException;
import dev.portfolio.jwt.exceptions.ProdutoNaoEncontradoException;
import dev.portfolio.jwt.model.ItemPedido;
import dev.portfolio.jwt.model.Pedido;
import dev.portfolio.jwt.model.Produtos;
import dev.portfolio.jwt.model.Usuario;
import dev.portfolio.jwt.repositories.PedidoRepository;
import dev.portfolio.jwt.repositories.ProdutosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final ProdutosRepository produtosRepository;

    public PedidoService(PedidoRepository repository, ProdutosRepository produtosRepository) {
        this.repository = repository;
        this.produtosRepository = produtosRepository;
    }

    @Transactional
    public Pedido criarPedido(Usuario usuario, PedidoRequestDTO dto) {
        Pedido pedido = new Pedido(usuario);

        for (Map.Entry<Long, Integer> entrada : agruparItens(dto).entrySet()) {
            Long produtoId = entrada.getKey();
            Integer quantidade = entrada.getValue();

            Produtos produtos = produtosRepository.findbyIdComLock(produtoId)
                    .orElseThrow(() -> new ProdutoNaoEncontradoException(
                            "Produto não encontrado com: id " + produtoId));

            if (produtos.getQuantidade() < quantidade) {
                throw new EstoqueInsuficienteException(
                        "Estoque insuficiente para '" + produtos.getNome()
                        + "': disponivel " + produtos.getQuantidade()
                        + ", solicitado " + quantidade);
            }

            produtos.abaixarEstoque(quantidade);

            ItemPedido item = new ItemPedido(
                    pedido,
                    produtos,
                    quantidade,
                    produtos.getPreco()
            );

            pedido.adicionarItem(item);
        }

        return repository.save(pedido);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPedidosDoUsuario(Long usuarioId) {
        return repository.findByUsuarioIdOrderByDataPedidoDesc(usuarioId);
    }

    private Map<Long, Integer> agruparItens(PedidoRequestDTO dto){
        Map<Long, Integer> itensAgrupados = new TreeMap<>();

        for (ItemRequestDTO item : dto.itens()) {
            itensAgrupados.merge(
                    item.produtoId(),
                    item.quantidade(),
                    Integer::sum
            );
        }
        return itensAgrupados;
    }
}
