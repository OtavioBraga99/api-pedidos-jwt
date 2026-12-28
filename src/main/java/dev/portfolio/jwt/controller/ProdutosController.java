package dev.portfolio.jwt.controller;

import dev.portfolio.jwt.dto.produtos.ProdutosRequestDTO;
import dev.portfolio.jwt.dto.produtos.ProdutosResponseDTO;
import dev.portfolio.jwt.dto.produtos.ProdutosUpdateDTO;
import dev.portfolio.jwt.services.ProdutoService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutosController {

    private final ProdutoService service;

    public ProdutosController(ProdutoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutosResponseDTO criar(@RequestBody ProdutosRequestDTO dto) {
        return service.criar(dto);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProdutosResponseDTO buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProdutosResponseDTO> listar() {
        return service.listar();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProdutosResponseDTO atualizar(@PathVariable Long id, @RequestBody ProdutosUpdateDTO dto){
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void deletar(@PathVariable Long id){
        service.deletar(id);
    }
}
