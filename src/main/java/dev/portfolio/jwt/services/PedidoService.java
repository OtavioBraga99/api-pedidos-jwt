package dev.portfolio.jwt.services;

import dev.portfolio.jwt.dto.item_pedido.ItemRequestDTO;
import dev.portfolio.jwt.dto.pedidos.PedidoRequestDTO;
import dev.portfolio.jwt.enums.StatusPedido;
import dev.portfolio.jwt.enums.UsuarioRole;
import dev.portfolio.jwt.exceptions.EstoqueInsuficienteException;
import dev.portfolio.jwt.exceptions.PedidoNaoEncontradoException;
import dev.portfolio.jwt.exceptions.PedidoNaoPodeSerCanceladoException;
import dev.portfolio.jwt.exceptions.ProdutoNaoEncontradoException;
import dev.portfolio.jwt.model.ItemPedido;
import dev.portfolio.jwt.model.Pedido;
import dev.portfolio.jwt.model.Produtos;
import dev.portfolio.jwt.model.Usuario;
import dev.portfolio.jwt.repositories.PedidoRepository;
import dev.portfolio.jwt.repositories.ProdutosRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    @Transactional
    public Pedido cancelarPedido(Usuario usuario, Long pedidoId) {
        var pedido = repository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNaoEncontradoException(
                        "Pedido não encontrado: " + pedidoId
                ));

        boolean dono = pedido.getUsuario().getId().equals(usuario.getId());
        boolean admin = usuario.getRole() == UsuarioRole.ADMIN;

        if (!dono && !admin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Este pedido não é seu"
            );
        }

        switch (pedido.getStatus()) {
            case CRIADO, PAGO -> {/*PEDIDO PODE SER CANCELADO*/}

            case CANCELADO -> throw new PedidoNaoPodeSerCanceladoException(
                    "Este pedido já foi cancelado");
            case ENVIADO -> throw new PedidoNaoPodeSerCanceladoException(
                    "Este pedido já foi enviado e não pode ser cancelado");
            case ENTREGUE -> throw new PedidoNaoPodeSerCanceladoException(
                    "Este pedido já foi entregue");
        }

        pedido.getItens().forEach(
                item -> item.getProdutos()
                        .reporEstoque(item.getQuantidade()));

        pedido.setStatus(StatusPedido.CANCELADO);

        return pedido;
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

    public List<Pedido> listarTodosPedidos() {
        return repository.findAllByOrderByDataPedidoDesc();
    }

    public Pedido atualizarStatus(Long id, StatusPedido novoStatus){
        Pedido pedido = repository.findById(id)
                .orElseThrow(() -> new PedidoNaoEncontradoException(
                        "Pedido não encontrado"));

        boolean transacaoValida = switch (pedido.getStatus()) {
            case CRIADO -> novoStatus == StatusPedido.PAGO;
            case PAGO -> novoStatus == StatusPedido.ENVIADO;
            case ENVIADO -> novoStatus == StatusPedido.ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };

        if (!transacaoValida) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Não é possível mudar de " + pedido.getStatus() + " para " + novoStatus);
        }

        pedido.setStatus(novoStatus);
        return repository.save(pedido);
    }
}
