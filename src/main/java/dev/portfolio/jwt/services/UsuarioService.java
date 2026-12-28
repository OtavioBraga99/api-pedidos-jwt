package dev.portfolio.jwt.services;

import dev.portfolio.jwt.dto.usuarios.UsuarioRequestDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioResponseDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioUpdateDTO;
import dev.portfolio.jwt.mapper.UsuarioMapper;
import dev.portfolio.jwt.model.Usuario;
import dev.portfolio.jwt.repositories.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioRequestDTO dto) {
        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome());
        usuario.setIdade(dto.idade());

        return UsuarioMapper.toDto(repository.save(usuario));
    }

    @Transactional(readOnly = true)
    public Usuario buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado com esse id: " + id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id){
        return UsuarioMapper.toDto(buscarEntidade(id));
    }

    public List<UsuarioResponseDTO> listar(){
        return repository.findAll()
                .stream()
                .map(UsuarioMapper::toDto)
                .toList();
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioUpdateDTO dto){

        Usuario usuario = buscarEntidade(id);

        usuario.setNome(dto.nome());
        usuario.setIdade(dto.idade());

        return UsuarioMapper.toDto(usuario);
    }

    @Transactional
    public void deletar(Long id){
        repository.delete(buscarEntidade(id));
    }

}
