package br.com.techlearn.academy;

import android.util.Patterns;

/** Encaminha as regras ao JavaScript e preserva a classificação Unicode do Android. */
public final class Validacao {
    private Validacao() {}

    /** Usa a mensagem informada quando a condição do formulário falha. */
    public static void exigir(boolean condicao, String mensagem) throws Exception {
        MotorJs.validar("validarCondicao", condicao, mensagem);
    }

    /** Aplica ao nome a regra compartilhada entre os formulários. */
    public static void nome(String nome) throws Exception {
        MotorJs.validar("validarNome", nome);
    }

    /** Combina o padrão de e-mail do Android com o limite do JavaScript. */
    public static void email(String email) throws Exception {
        MotorJs.validar("validarEmail", email, Patterns.EMAIL_ADDRESS.matcher(email).matches());
    }

    /** Envia ao validador a categoria Unicode de cada caractere da senha. */
    public static void senha(String senha, String confirmacao) throws Exception {
        // O Android fornece as mesmas categorias Unicode da variante original.
        StringBuilder categorias = new StringBuilder();
        for (int posicao = 0; posicao < senha.length(); ) {
            int caractere = senha.codePointAt(posicao);
            int tipo = Character.getType(caractere);
            boolean numero =
                    Character.isDigit(caractere)
                            || tipo == Character.LETTER_NUMBER
                            || tipo == Character.OTHER_NUMBER;
            int flags = 0;
            if (Character.isWhitespace(caractere) || Character.isSpaceChar(caractere)) flags |= 1;
            if (Character.isUpperCase(caractere)) flags |= 2;
            if (numero) flags |= 4;
            if (Character.isLetterOrDigit(caractere) || numero) flags |= 8;
            categorias.append((char) ('A' + flags));
            posicao += Character.charCount(caractere);
        }
        MotorJs.validar("validarSenha", senha, confirmacao, categorias.toString());
    }
}
