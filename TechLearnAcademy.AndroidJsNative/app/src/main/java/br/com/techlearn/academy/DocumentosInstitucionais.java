package br.com.techlearn.academy;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

/** Compartilha a versão e a navegação dos documentos institucionais do aplicativo. */
final class DocumentosInstitucionais {
    private DocumentosInstitucionais() {}

    /** Lê o texto institucional incluído no APK, com limite de 256 KiB. */
    static JSONObject ler(Context contexto) throws Exception {
        byte[] bytes =
                Api.ler(contexto.getAssets().open("documentos-institucionais.json"), 256 * 1024);
        return new JSONObject(new String(bytes, StandardCharsets.UTF_8));
    }

    /** Obtém do próprio documento a versão enviada com o aceite. */
    static String versao(Context contexto) throws Exception {
        return ler(contexto).getString("versao");
    }

    /** Abre o leitor local para as ações de termos e privacidade. */
    static boolean abrir(Activity tela, String acao) {
        if (!acao.equals("termos") && !acao.equals("privacidade")) return false;
        Intent pedido = new Intent(tela, DocumentosActivity.class);
        pedido.putExtra("documento", acao);
        tela.startActivity(pedido);
        return true;
    }
}
