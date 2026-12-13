package br.com.aluguelcarros.service;

import br.com.aluguelcarros.entity.TokenRecuperacaoSenha;
import br.com.aluguelcarros.entity.Usuario;
import br.com.aluguelcarros.exception.TokenRecuperacaoInvalidoException;
import br.com.aluguelcarros.exception.UsuarioNaoEncontradoException;
import br.com.aluguelcarros.repository.TokenRecuperacaoSenhaRepository;
import br.com.aluguelcarros.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RecuperacaoSenhaService {

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository;
    private final PasswordEncoder encoder;
    private final EmailService emailService;

    private final String frontendUrl;
    private final long expiracaoTokenMinutos;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaService.class);


    public RecuperacaoSenhaService(UsuarioRepository usuarioRepository,
                                   TokenRecuperacaoSenhaRepository tokenRecuperacaoSenhaRepository,
                                   PasswordEncoder encoder,
                                   EmailService emailService,
                                   @Value("${app.frontend.url}") String frontendUrl,
                                   @Value("${app.password-reset.token-expiration-minutes}") long expiracaoTokenMinutos)
    {
        this.usuarioRepository = usuarioRepository;
        this.tokenRecuperacaoSenhaRepository = tokenRecuperacaoSenhaRepository;
        this.encoder = encoder;
        this.emailService = emailService;
        this.frontendUrl = frontendUrl;
        this.expiracaoTokenMinutos = expiracaoTokenMinutos;
    }

    @Transactional
    public void solicitarRecuperacao(String email) {

        log.info("Solicitação de recuperação de senha recebida.");

        var usuario = usuarioRepository.findByEmailAndAtivoTrue(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(
                        "Usuário não encontrado ou inativo."
                ));

        // 2. Remove tokens anteriores
        tokenRecuperacaoSenhaRepository.deleteAllByUsuarioId(usuario.getId());

        // 3. Gera um token seguro
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        OffsetDateTime agora = OffsetDateTime.now();

        // 4. Cria o token de recuperação
        TokenRecuperacaoSenha tokenRecuperacao = new TokenRecuperacaoSenha();

        tokenRecuperacao.setUsuario(usuario);
        tokenRecuperacao.setTokenHash(gerarHash(token));
        tokenRecuperacao.setCriadoEm(agora);
        tokenRecuperacao.setExpiraEm(
                agora.plusMinutes(expiracaoTokenMinutos)
        );

        tokenRecuperacaoSenhaRepository.save(tokenRecuperacao);

        // 5. Monta o link de redefinição
        String link = frontendUrl + "/redefinir-senha?token=" + token;

        String mensagem = """
            Olá!

            Recebemos uma solicitação para redefinir sua senha.

            Para criar uma nova senha, acesse o link abaixo:

            %s

            Este link expira em %d minutos.

            Se você não solicitou a redefinição, ignore este e-mail.
            """.formatted(link, expiracaoTokenMinutos);

        // 6. Envia o e-mail
        emailService.enviarEmail(
                usuario.getEmail(),
                "Recuperação de senha",
                mensagem
        );

        log.info("E-mail de recuperação enviado com sucesso.");
    }

    @Transactional
    public void redefinirSenha(String token, String novaSenha) {

        String tokenHash = gerarHash(token);

        TokenRecuperacaoSenha tokenRecuperacao  = tokenRecuperacaoSenhaRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new TokenRecuperacaoInvalidoException(
                        "Token de recuperação inválido ou expirado."
                ));

        if (tokenRecuperacao.isUtilizado()
                || !tokenRecuperacao.getExpiraEm().isAfter(OffsetDateTime.now())
                || !tokenRecuperacao.getUsuario().isAtivo()) {

            throw new TokenRecuperacaoInvalidoException(
                    "Token de recuperação inválido ou expirado."
            );
        }

        Usuario usuario = tokenRecuperacao.getUsuario();

        usuario.setSenha(encoder.encode(novaSenha));

        tokenRecuperacao.setUtilizado(true);

        usuarioRepository.save(usuario);
        tokenRecuperacaoSenhaRepository.save(tokenRecuperacao);
    }

    private String gerarHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new TokenRecuperacaoInvalidoException(
                    "Não foi possível gerar o hash do token.",
                    exception);
        }
    }
}
