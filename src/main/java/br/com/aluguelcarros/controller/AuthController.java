package br.com.aluguelcarros.controller;

import br.com.aluguelcarros.dto.*;
import br.com.aluguelcarros.service.AuthService;
import br.com.aluguelcarros.service.RecuperacaoSenhaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(
        name = "Autenticação",
        description = "Endpoints para login e cadastro de clientes."
)
public class AuthController {

    private final AuthService authService;
    private final RecuperacaoSenhaService recuperacaoSenhaService;

    public AuthController(AuthService authService,
                          RecuperacaoSenhaService recuperacaoSenhaService) {
        this.authService = authService;
        this.recuperacaoSenhaService = recuperacaoSenhaService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Realizar login",
            description = "Autentica um usuário e retorna um token JWT."
    )
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Cadastrar cliente",
            description = "Realiza o cadastro de um novo cliente na aplicação."
    )
    public void cadastrarCliente(@Valid @RequestBody CadastroClienteRequest request) {
        authService.cadastrarCliente(request);
    }

    @PostMapping("/recuperar-senha")
    @Operation(
            summary = "Solicitar recuperação de senha",
            description = "Envia um link para redefinição de senha ao e-mail informado."
    )
    public ResponseEntity<MensagemResponse> recuperarSenha(@Valid @RequestBody RecuperarSenhaRequest request) {

        recuperacaoSenhaService.solicitarRecuperacao(request.getEmail());

        return ResponseEntity.ok(
                new MensagemResponse(
                        "Se o e-mail estiver cadastrado, você receberá as instruções para recuperar a senha.")
        );
    }

    @PostMapping("/redefinir-senha")
    @Operation(
            summary = "Redefinir senha",
            description = "Redefine a senha utilizando um token de recuperação válido."
    )
    public ResponseEntity<MensagemResponse> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {

        recuperacaoSenhaService.redefinirSenha(request.getToken(), request.getNovaSenha());

        return ResponseEntity.ok(
                new MensagemResponse("Senha redefinida com sucesso"));
    }
}
