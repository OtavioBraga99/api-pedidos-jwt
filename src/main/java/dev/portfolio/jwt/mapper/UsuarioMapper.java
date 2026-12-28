package dev.portfolio.jwt.mapper;

import dev.portfolio.jwt.dto.usuarios.UsuarioResponseDTO;
import dev.portfolio.jwt.model.Usuario;

public class UsuarioMapper {

    private UsuarioMapper() {
    }
    public static UsuarioResponseDTO toDto(Usuario usuario){
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getIdade(),
                usuario.getRole()
        );
    }
}
