package dev.portfolio.jwt.controller;

import dev.portfolio.jwt.dto.pedidos.PedidoRequestDTO;
import dev.portfolio.jwt.dto.pedidos.PedidoResponseDTO;
import dev.portfolio.jwt.dto.status.StatusPedidoRequestDTO;
import dev.portfolio.jwt.model.Pedido;
import dev.portfolio.jwt.model.Usuario;
import dev.portfolio.jwt.services.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.bind.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> criarPedido(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody PedidoRequestDTO dto)
    {
        Pedido pedido = service.criarPedido(usuario, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(PedidoResponseDTO.from(pedido));
    }

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> listarMeusPedidos(
            @AuthenticationPrincipal Usuario usuario)
    {
        List<PedidoResponseDTO> pedidos = service
                .listarPedidosDoUsuario(usuario.getId())
                .stream()
                .map(PedidoResponseDTO::from)
                .toList();

        return ResponseEntity.ok(pedidos);
    }
    
    @GetMapping("/todos")
    public ResponseEntity<List<PedidoResponseDTO>> listarTodos()
    {
        List<PedidoResponseDTO> pedidos = service
                .listarTodosPedidos()
                .stream()
                .map(PedidoResponseDTO::from)
                .toList();

        return ResponseEntity.ok(pedidos);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusPedidoRequestDTO dto
    ) {
        var pedido = service.atualizarStatus(id, dto.status());
        return ResponseEntity.ok(PedidoResponseDTO.from(pedido));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<PedidoResponseDTO> cancelar(
            @AuthenticationPrincipal Usuario usuario,
            @PathVariable Long id)
    {
        var pedido = service.cancelarPedido(usuario, id);
        return ResponseEntity.ok(PedidoResponseDTO.from(pedido));
    }
}
