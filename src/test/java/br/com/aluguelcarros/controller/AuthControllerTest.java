package br.com.aluguelcarros.controller;

import br.com.aluguelcarros.dto.CadastroClienteRequest;
import br.com.aluguelcarros.dto.LoginRequest;
import br.com.aluguelcarros.dto.LoginResponse;
import br.com.aluguelcarros.service.AuthService;
import br.com.aluguelcarros.service.RecuperacaoSenhaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private RecuperacaoSenhaService recuperacaoSenhaService;

    @Test
    void deveRealizarLoginComSucesso() throws Exception {

        LoginResponse response = new LoginResponse(
                "token-jwt-teste",
                "Bearer",
                3600000L
        );

        when(authService.login(any(LoginRequest.class)))
            .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "cliente@email.com",
                            "senha": "12345678"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-jwt-teste"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600000L));

        verify(authService).login(any(LoginRequest.class));
    }

    @Test
    void deveRetornarBadRequestQuandoEmailEstiverAusente() throws Exception {

        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "senha": "12345678"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailForInvalido() throws Exception {

        mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                        {
                            "email": "email-invalido",
                            "senha": "12345678"
                        }
                      """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);

    }

    @Test
    void deveRetornarBadRequestQuandoSenhaEstiverAusente() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "email": "cliente@email.com"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailESenhaEstiveremAusentes() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {}
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveCadastrarClienteComSucesso() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
            .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "nome": "João da Silva",
                            "cpf": "12345678901",
                            "email": "joao@email.com",
                            "senha": "12345678",
                            "telefone": "83999999999",
                            "dataNascimento": "1995-05-10"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(authService).cadastrarCliente(any(CadastroClienteRequest.class));
    }

    @Test
    void deveRetornarBadRequestQuandoNomeEstiverAusenteNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
            .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "cpf": "12345678901",
                            "email": "joao@email.com",
                            "senha": "12345678",
                            "telefone": "83999999999",
                            "dataNascimento": "1995-05-10"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoCpfEstiverAusenteNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoCpfTiverTamanhoInvalidoNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "123456789",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailEstiverAusenteNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailForInvalidoNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "email-invalido",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoSenhaEstiverAusenteNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoSenhaTiverMenosDeOitoCaracteresNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "senha": "1234567",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoDataNascimentoForFuturaNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "2095-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoTelefoneUltrapassarVinteCaracteresNoCadastro() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "telefone": "123456789012345678901",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveCadastrarClienteSemTelefone() throws Exception {

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "dataNascimento": "1995-05-10"
                            }
                            """))
                .andExpect(status().isCreated());

        verify(authService).cadastrarCliente(any(CadastroClienteRequest.class));
    }

    @Test
    void deveRetornarBadRequestQuandoNomeUltrapassarCentoECinquentaCaracteresNoCadastro() throws Exception {

        String nome = "A".repeat(151);

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "%s",
                                "cpf": "12345678901",
                                "email": "joao@email.com",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """.formatted(nome)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailUltrapassarCentoECinquentaCaracteresNoCadastro() throws Exception {

        String email = "a".repeat(140) + "@email.com";

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "nome": "João da Silva",
                                "cpf": "12345678901",
                                "email": "%s",
                                "senha": "12345678",
                                "telefone": "83999999999",
                                "dataNascimento": "1995-05-10"
                            }
                            """.formatted(email)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void deveSolicitarRecuperacaoDeSenhaComSucesso() throws Exception {

        mockMvc.perform(post("/api/auth/recuperar-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "email": "cliente@email.com"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Se o e-mail estiver cadastrado, você receberá as instruções para recuperar a senha."));
        verify(recuperacaoSenhaService).solicitarRecuperacao("cliente@email.com");

    }

    @Test
    void deveRetornarBadRequestQuandoEmailEstiverAusenteNaRecuperacao() throws Exception {

        mockMvc.perform(post("/api/auth/recuperar-senha")
            .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {}
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmailForInvalidoNaRecuperacao() throws Exception {

        mockMvc.perform(post("/api/auth/recuperar-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "email-invalido"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }

    @Test
    void deveRedefinirSenhaComSucesso() throws Exception {

        mockMvc.perform(post("/api/auth/redefinir-senha")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "token": "token-teste",
                            "novaSenha": "novaSenha123"
                        }
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Senha redefinida com sucesso"));

        verify(recuperacaoSenhaService)
                .redefinirSenha("token-teste", "novaSenha123");
    }

    @Test
    void deveRetornarBadRequestQuandoTokenEstiverAusenteNaRedefinicao() throws Exception {

        mockMvc.perform(post("/api/auth/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "novaSenha": "novaSenha123"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }

    @Test
    void deveRetornarBadRequestQuandoNovaSenhaEstiverAusenteNaRedefinicao() throws Exception {

        mockMvc.perform(post("/api/auth/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "token": "token-teste"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }

    @Test
    void deveRetornarBadRequestQuandoNovaSenhaTiverMenosDeSeisCaracteresNaRedefinicao() throws Exception {

        mockMvc.perform(post("/api/auth/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "token": "token-teste",
                            "novaSenha": "12345"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }

    @Test
    void deveRetornarBadRequestQuandoNovaSenhaUltrapassarCemCaracteresNaRedefinicao() throws Exception {

        String senha = "A".repeat(101);

        mockMvc.perform(post("/api/auth/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "token": "token-teste",
                            "novaSenha": "%s"
                        }
                        """.formatted(senha)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(recuperacaoSenhaService);
    }
}
