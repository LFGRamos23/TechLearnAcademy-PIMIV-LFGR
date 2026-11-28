package br.com.techlearn.academy;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

import org.json.JSONObject;

/** Autentica a conta e carrega o perfil antes de abrir o painel. */
public class LoginActivity extends TelaBase {
    private EditText email, senha;
    private Button entrar;

    /** Permite abrir o login com a sessão vazia. */
    @Override
    protected boolean publica() {
        return true;
    }

    /** Apresenta os campos de acesso e os atalhos para cadastro e recuperação. */
    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (isFinishing()) return;
        preparar("Acesso à plataforma");
        texto(corpo, "Plataforma de cursos", 19, true);
        texto(corpo, "Entre com a mesma conta utilizada no site.", 16, false);
        email =
                campo(
                        corpo,
                        "E-mail",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        senha =
                campo(
                        corpo,
                        "Senha",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        entrar = botao(corpo, "Entrar", "entrar");
        botao(corpo, "Criar conta de aluno", "cadastro");
        botao(corpo, "Esqueci minha senha", "recuperar");
        botao(corpo, "Termos de Uso", "termos");
        botao(corpo, "Política de Privacidade", "privacidade");
    }

    /** Abre o atalho escolhido ou envia as credenciais para autenticação. */
    @Override
    public void onClick(View tela) {
        if (ocupado) return;
        if (DocumentosInstitucionais.abrir(this, acao(tela))) return;
        try {
            String acao = acao(tela);
            if (acao.equals("cadastro")) {
                abrir(CadastroActivity.class);
                return;
            }
            if (acao.equals("recuperar")) {
                abrir(RecuperarActivity.class);
                return;
            }
            Validacao.email(valor(email).trim());
            Validacao.exigir(!valor(senha).isEmpty(), "Informe a senha.");
            JSONObject dados = new JSONObject();
            dados.put("email", valor(email).trim());
            dados.put("senha", valor(senha));
            pedir("POST", "api/usuarios/login", dados, "login");
            entrar.setText(R.string.entrando);
            aviso("Entrando...");
        } catch (Exception falha) {
            erro(falha);
        }
    }

    /** Abre o painel após obter o perfil com a sessão recém-iniciada. */
    @Override
    protected void receber(String operacao, String resposta) throws Exception {
        if (operacao.equals("login")) {
            senha.setText("");
            Sessao.iniciar(resposta);
            // Confere os dados da conta na rota protegida.
            pedir("GET", "api/usuarios/perfil", null, "perfil");
        } else {
            Sessao.atualizar(new JSONObject(resposta));
            aviso("Login realizado com sucesso.");
            abrir(PainelActivity.class);
            finish();
        }
    }

    /** Descarta a senha e limpa a sessão se o acesso falhar. */
    @Override
    protected void falhou(Exception falha) {
        senha.setText("");
        entrar.setText(R.string.entrar);
        Sessao.limpar();
        super.falhou(falha);
    }
}
