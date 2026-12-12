package br.com.aluguelcarros.service;

import br.com.aluguelcarros.entity.TokenRecuperacaoSenha;
import br.com.aluguelcarros.entity.Usuario;
import br.com.aluguelcarros.exception.TokenRecuperacaoInvalidoException;
import br.com.aluguelcarros.repository.TokenRecuperacaoSenhaRepository;
import br.com.aluguelcarros.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private EmailService emailService;

    private RecuperacaoSenhaService recuperacaoSenhaService;

    @BeforeEach
    void setUp() {
        recuperacaoSenhaService = new RecuperacaoSenhaService(
                usuarioRepository,
                tokenRecuperacaoSenhaRepository,
                encoder,
                emailService,
                "http://localhost:4200",
                15L
        );
    }

    @Test
    void deveSolicitarRecuperacaoDeSenhaComSucesso() {

        Usuario usuario = new Usuario();
        usuario.setNome("João Silva");
        usuario.setEmail("joao@email.com");

        when(usuarioRepository.findByEmailAndAtivoTrue("joao@email.com"))
                .thenReturn(Optional.of(usuario));

        recuperacaoSenhaService.solicitarRecuperacao("joao@email.com");

        verify(tokenRecuperacaoSenhaRepository)
                .deleteAllByUsuarioId(usuario.getId());

        ArgumentCaptor<TokenRecuperacaoSenha> tokenCaptor =
                ArgumentCaptor.forClass(TokenRecuperacaoSenha.class);

        verify(tokenRecuperacaoSenhaRepository).save(tokenCaptor.capture());

        TokenRecuperacaoSenha tokenSalvo = tokenCaptor.getValue();

        assertSame(usuario, tokenSalvo.getUsuario());
        assertNotNull(tokenSalvo.getTokenHash());
        assertEquals(64, tokenSalvo.getTokenHash().length());
        assertNotNull(tokenSalvo.getCriadoEm());
        assertNotNull(tokenSalvo.getExpiraEm());
        assertFalse(tokenSalvo.isUtilizado());

        assertEquals(
                15,
                Duration.between(
                        tokenSalvo.getCriadoEm(),
                        tokenSalvo.getExpiraEm()
                ).toMinutes()
        );

        verify(emailService).enviarEmail(
                eq("joao@email.com"),
                eq("Recuperação de senha"),
                argThat(mensagem ->
                        mensagem.contains("http://localhost:4200/redefinir-senha?token="))
        );
    }

    @Test
    void naoDeveSolicitarRecuperacaoQuandoUsuarioNaoForEncontrado() {

        when(usuarioRepository.findByEmailAndAtivoTrue("inexistente@email.com"))
                .thenReturn(Optional.empty());

        recuperacaoSenhaService.solicitarRecuperacao("inexistente@email.com");

        verify(usuarioRepository).findByEmailAndAtivoTrue("inexistente@email.com");

        verify(tokenRecuperacaoSenhaRepository, never())
                .deleteAllByUsuarioId(any());

        verify(tokenRecuperacaoSenhaRepository, never())
                .save(any(TokenRecuperacaoSenha.class));

        verify(emailService, never())
                .enviarEmail(anyString(), anyString(), anyString());
    }

    @Test
    void naoDeveRedefinirSenhaComTokenInexistente() {

        when(tokenRecuperacaoSenhaRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.empty());

        assertThrows(
                TokenRecuperacaoInvalidoException.class,
                () -> recuperacaoSenhaService.redefinirSenha(
                        "token-inexistente",
                        "novasenha123"
                )
        );

        verify(tokenRecuperacaoSenhaRepository).findByTokenHash(anyString());

        verify(encoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(tokenRecuperacaoSenhaRepository, never())
                .save(any(TokenRecuperacaoSenha.class));
    }

    @Test
    void naoDeveRedefinirSenhaComTokenExpirado() {

        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");

        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash("hash-token");
        token.setCriadoEm(OffsetDateTime.now().minusMinutes(20));
        token.setExpiraEm(OffsetDateTime.now().minusMinutes(5));
        token.setUtilizado(false);

        when(tokenRecuperacaoSenhaRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                TokenRecuperacaoInvalidoException.class,
                () -> recuperacaoSenhaService.redefinirSenha(
                        "token-expirado",
                        "novasenha123"
                )
        );

        verify(encoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(tokenRecuperacaoSenhaRepository, never())
            .save(any(TokenRecuperacaoSenha.class));
    }

    @Test
    void naoDeveRedefinirSenhaComTokenJaUtilizado() {

        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");

        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash("hash-token");
        token.setCriadoEm(OffsetDateTime.now().minusMinutes(5));
        token.setExpiraEm(OffsetDateTime.now().plusMinutes(10));
        token.setUtilizado(true);

        when(tokenRecuperacaoSenhaRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                TokenRecuperacaoInvalidoException.class,
                () -> recuperacaoSenhaService.redefinirSenha(
                        "token-ja-utilizado",
                        "novasenha123"
                )
        );

        verify(encoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(tokenRecuperacaoSenhaRepository, never())
                .save(any(TokenRecuperacaoSenha.class));
    }

    @Test
    void naoDeveRedefinirSenhaQuandoUsuarioEstiverInativo() {

        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");
        usuario.setAtivo(false);

        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash("hash-token");
        token.setCriadoEm(OffsetDateTime.now().minusMinutes(5));
        token.setExpiraEm(OffsetDateTime.now().plusMinutes(10));
        token.setUtilizado(false);

        when(tokenRecuperacaoSenhaRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        assertThrows(
                TokenRecuperacaoInvalidoException.class,
                () -> recuperacaoSenhaService.redefinirSenha(
                        "token-usuario-inativo",
                        "novasenha123"
                )
        );

        verify(encoder, never()).encode(anyString());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(tokenRecuperacaoSenhaRepository, never())
                .save(any(TokenRecuperacaoSenha.class));
    }

    @Test
    void deveRedefinirSenhaComSucesso() {

        Usuario usuario = new Usuario();
        usuario.setEmail("joao@email.com");
        usuario.setSenha("senha-antiga");

        TokenRecuperacaoSenha token = new TokenRecuperacaoSenha();
        token.setUsuario(usuario);
        token.setTokenHash("hash-token");
        token.setCriadoEm(OffsetDateTime.now().minusMinutes(5));
        token.setExpiraEm(OffsetDateTime.now().plusMinutes(10));
        token.setUtilizado(false);

        when(tokenRecuperacaoSenhaRepository.findByTokenHash(anyString()))
                .thenReturn(Optional.of(token));

        when(encoder.encode("novasenha123"))
                .thenReturn("senha-criptografada");

        recuperacaoSenhaService.redefinirSenha(
                "token-valido",
                "novasenha123"
        );

        assertEquals("senha-criptografada", usuario.getSenha());
        assertTrue(token.isUtilizado());

        verify(encoder).encode("novasenha123");
        verify(usuarioRepository).save(usuario);
        verify(tokenRecuperacaoSenhaRepository).save(token);
    }
}
