package br.com.aluguelcarros.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(mailSender);
    }

    @Test
    void deveEnviarEmailComSucesso() {

        String destinatario = "joao@email.com";
        String assunto = "Recuperação de senha";
        String mensagem = "Clique no link para redefinir sua senha.";

        emailService.enviarEmail(destinatario, assunto, mensagem);

        ArgumentCaptor<SimpleMailMessage> emailCaptor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender, times(1)).send(emailCaptor.capture());

        SimpleMailMessage emailEnviado = emailCaptor.getValue();

        assertEquals(destinatario, emailEnviado.getTo()[0]);
        assertEquals(assunto, emailEnviado.getSubject());
        assertEquals(mensagem, emailEnviado.getText());
    }
}