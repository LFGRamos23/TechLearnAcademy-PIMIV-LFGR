package br.com.techlearn.academy;

import org.json.JSONObject;

/** Adapta as telas Java à sessão mantida pelas classes JavaScript. */
public final class Sessao {
    private Sessao() {}

    /** Entrega a resposta do login ao objeto JavaScript que guarda a sessão. */
    public static void iniciar(String resposta) throws Exception {
        MotorJs.validar("iniciarSessao", resposta);
    }

    /** Substitui o perfil em memória pelos dados recebidos da API. */
    public static void atualizar(JSONObject usuario) {
        String erro = MotorJs.texto("atualizarUsuario", usuario.toString());
        if (!erro.isEmpty()) throw new IllegalStateException(erro);
    }

    /** Obtém uma cópia do perfil em JSON para uso na tela. */
    public static JSONObject usuario() {
        try {
            return new JSONObject(MotorJs.texto("dadosUsuario"));
        } catch (org.json.JSONException erro) {
            throw new IllegalStateException("Dados de sessão inválidos.", erro);
        }
    }

    /** Consulta a presença do token mantido em memória. */
    public static boolean ativa() {
        return MotorJs.booleano("sessaoAtiva");
    }

    /** Compara o perfil da sessão com o perfil exigido pela tela. */
    public static boolean perfil(String nome) {
        return MotorJs.booleano("perfil", nome);
    }

    /** Descarta os dados da conta e o token ao sair. */
    public static void limpar() {
        MotorJs.texto("limparSessao");
    }
}
