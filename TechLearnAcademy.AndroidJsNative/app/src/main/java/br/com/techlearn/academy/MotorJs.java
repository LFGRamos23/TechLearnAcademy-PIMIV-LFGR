package br.com.techlearn.academy;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Function;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.io.Reader;

/** Executa a lógica JavaScript local e serializa o acesso ao estado compartilhado. */
final class MotorJs {
    private static Scriptable escopo;
    private static Scriptable aplicacao;

    private MotorJs() {}

    /** Abre um contexto Rhino no modo interpretado compatível com Android. */
    private static Context contexto() {
        Context contexto = Context.enter();
        // O interpretador evita geração de bytecode JVM incompatível com o Android.
        contexto.setOptimizationLevel(-1);
        contexto.setLanguageVersion(Context.VERSION_ES6);
        return contexto;
    }

    /** Publica a ponte compartilhada somente após carregar o script com sucesso. */
    static synchronized void iniciar(Reader fonte) throws Exception {
        if (aplicacao != null) return;
        Context contexto = contexto();
        try {
            contexto.setClassShutter(nome -> false);
            // A lógica local não recebe acesso às classes Java nem à plataforma.
            Scriptable novoEscopo = contexto.initSafeStandardObjects();
            contexto.evaluateReader(novoEscopo, fonte, "techlearn.js", 1, null);
            Object objeto = ScriptableObject.getProperty(novoEscopo, "techLearn");
            if (!(objeto instanceof Scriptable))
                throw new IllegalStateException("Lógica JavaScript indisponível.");
            escopo = novoEscopo;
            aplicacao = (Scriptable) objeto;
        } finally {
            Context.exit();
        }
    }

    /** Serializa as chamadas para que as telas compartilhem a mesma sessão JavaScript. */
    private static synchronized Object chamar(String nome, Object... argumentos) {
        if (aplicacao == null)
            throw new IllegalStateException("Motor JavaScript ainda não inicializado.");
        Context contexto = contexto();
        try {
            contexto.setClassShutter(classe -> false);
            Object membro = ScriptableObject.getProperty(aplicacao, nome);
            if (!(membro instanceof Function))
                throw new IllegalArgumentException("Operação JavaScript desconhecida.");
            return ((Function) membro).call(contexto, escopo, aplicacao, argumentos);
        } finally {
            Context.exit();
        }
    }

    /** Converte o retorno JavaScript em texto para a camada Android. */
    static String texto(String nome, Object... argumentos) {
        return Context.toString(chamar(nome, argumentos));
    }

    /** Converte o retorno JavaScript em uma condição usada pelas telas. */
    static boolean booleano(String nome, Object... argumentos) {
        return Context.toBoolean(chamar(nome, argumentos));
    }

    /** Transforma a mensagem devolvida pelo validador em uma exceção para o formulário. */
    static void validar(String nome, Object... argumentos) throws Exception {
        String erro = texto(nome, argumentos);
        if (!erro.isEmpty()) throw new Exception(erro);
    }
}
