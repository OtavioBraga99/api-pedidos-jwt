package dev.portfolio.jwt.controller;

import dev.portfolio.jwt.dto.usuarios.UsuarioRequestDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioResponseDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioUpdateDTO;
import dev.portfolio.jwt.services.UsuarioService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    public UsuarioResponseDTO criar(@RequestBody UsuarioRequestDTO dto){
        return service.criar(dto);
    }

    @GetMapping
    public List<UsuarioResponseDTO> listar(){
        return service.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id){
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(@PathVariable Long id, @RequestBody UsuarioUpdateDTO dto){
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }

}
