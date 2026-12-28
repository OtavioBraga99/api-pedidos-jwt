package dev.portfolio.jwt.infra.security;

import dev.portfolio.jwt.dto.LoginResponseDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioLoginDTO;
import dev.portfolio.jwt.dto.usuarios.UsuarioRequestDTO;
import dev.portfolio.jwt.enums.UsuarioRole;
import dev.portfolio.jwt.model.Usuario;
import dev.portfolio.jwt.repositories.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UsuarioRepository repository;

    @Autowired
    private TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody UsuarioLoginDTO dto){
        var usernamePassword = new UsernamePasswordAuthenticationToken(dto.login(), dto.senha());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        var token = tokenService.generatToken((Usuario) auth.getPrincipal());

        return ResponseEntity.ok(new LoginResponseDTO(token));
    }

    @PostMapping("/registrar")
    public ResponseEntity registrar(@RequestBody @Valid UsuarioRequestDTO dto) {
        if (this.repository.findByLogin(dto.login()) != null)
            return ResponseEntity.badRequest().build();

        String encryptedPassword = new BCryptPasswordEncoder().encode(dto.senha());
        Usuario novoUsuario = new Usuario(
                dto.nome(),
                dto.idade(),
                dto.login(),
                encryptedPassword,
                UsuarioRole.USUARIO
        );

        this.repository.save(novoUsuario);

        return ResponseEntity.ok().build();
    }
}
