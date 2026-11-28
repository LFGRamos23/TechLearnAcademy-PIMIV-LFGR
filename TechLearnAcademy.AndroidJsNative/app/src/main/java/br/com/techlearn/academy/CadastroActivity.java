package br.com.techlearn.academy;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;

import org.json.JSONObject;

/** Coleta o cadastro de aluno e aplica as regras compartilhadas. */
public class CadastroActivity extends TelaBase {
    private EditText nome, email, senha, confirmacao;
    private CamposCadastro camposCadastro;
    private android.widget.CheckBox aceite;
    private android.widget.Button criarConta;

    /** Permite criar uma conta antes da autenticação. */
    @Override
    protected boolean publica() {
        return true;
    }

    /** Monta o formulário e habilita o cadastro quando o aluno marca o aceite. */
    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (isFinishing()) return;
        preparar("Criar conta de aluno");
        nome =
                campo(
                        corpo,
                        "Nome completo",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        email =
                campo(
                        corpo,
                        "E-mail",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        camposCadastro = new CamposCadastro(this);
        senha =
                campo(
                        corpo,
                        "Senha",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        confirmacao =
                campo(
                        corpo,
                        "Confirmar senha",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        texto(
                corpo,
                "Mínimo de 8 caracteres, uma letra maiúscula, um número e um caractere especial."
                        + " Sem espaços.",
                15,
                false);
        botao(corpo, "Ler Termos de Uso", "termos");
        botao(corpo, "Ler Política de Privacidade", "privacidade");
        aceite =
                marcar(
                        corpo,
                        "Li e concordo com os Termos de Uso e com a Política de Privacidade.",
                        false);
        criarConta = botao(corpo, "Criar conta", "salvar");
        criarConta.setEnabled(false);
        aceite.setOnCheckedChangeListener(
                (campo, marcado) -> criarConta.setEnabled(marcado && !ocupado));
        botao(corpo, "Voltar para o login", "voltar");
    }

    /** Valida os campos e envia a versão dos documentos que o aluno leu. */
    @Override
    public void onClick(View tela) {
        if (ocupado) return;
        if (DocumentosInstitucionais.abrir(this, acao(tela))) return;
        if (acao(tela).equals("voltar")) {
            finish();
            return;
        }
        try {
            MotorJs.validar("validarAceite", aceite.isChecked());
            Validacao.nome(valor(nome).trim());
            Validacao.email(valor(email).trim());
            Validacao.senha(valor(senha), valor(confirmacao));
            JSONObject dados = new JSONObject();
            dados.put("nome", valor(nome).trim());
            dados.put("email", valor(email).trim());
            dados.put("senha", valor(senha));
            dados.put("confirmarSenha", valor(confirmacao));
            camposCadastro.preencher(dados);
            dados.put("aceitouDocumentos", aceite.isChecked());
            dados.put("versaoDocumentos", DocumentosInstitucionais.versao(this));
            pedir("POST", "api/usuarios/cadastro", dados, "cadastro");
        } catch (Exception falha) {
            erro(falha);
        }
    }

    /** Limpa os dados e desmarca o aceite após a confirmação do cadastro. */
    @Override
    protected void receber(String operacao, String resposta) throws Exception {
        aviso(new JSONObject(resposta).getString("mensagem"));
        nome.setText("");
        email.setText("");
        senha.setText("");
        confirmacao.setText("");
        camposCadastro.limpar();
        aceite.setChecked(false);
    }

    /** Ao liberar o formulário, reavalia o aceite antes de habilitar o envio. */
    @Override
    protected void bloquear(boolean bloquear) {
        super.bloquear(bloquear);
        if (criarConta != null) criarConta.setEnabled(!bloquear && aceite.isChecked());
    }
}
