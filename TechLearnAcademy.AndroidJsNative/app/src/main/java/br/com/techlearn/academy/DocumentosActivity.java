package br.com.techlearn.academy;

import android.os.Bundle;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

/** Apresenta Termos e Política em texto nativo, disponível antes do cadastro e sem conexão. */
public class DocumentosActivity extends TelaBase {
    /** Permite ler os documentos antes de criar uma conta. */
    @Override
    protected boolean publica() {
        return true;
    }

    /** Exibe as seções do documento selecionado na ordem do arquivo local. */
    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (isFinishing()) return;
        preparar("Documentos institucionais");
        try {
            JSONObject fonte = DocumentosInstitucionais.ler(this);
            String tipo = getIntent().getStringExtra("documento");
            JSONArray documentos = fonte.getJSONArray("documentos");
            for (int indice = 0; indice < documentos.length(); indice++) {
                JSONObject documento = documentos.getJSONObject(indice);
                if (!documento.getString("id").equals(tipo)) continue;
                texto(corpo, documento.getString("titulo"), 25, true);
                texto(
                        corpo,
                        "Última atualização: "
                                + fonte.getString("atualizacao")
                                + " · Versão "
                                + fonte.getString("versao"),
                        15,
                        false);
                texto(corpo, documento.getString("resumo"), 17, false);
                JSONArray secoes = documento.getJSONArray("secoes");
                for (int secaoId = 0; secaoId < secoes.length(); secaoId++) {
                    JSONObject secao = secoes.getJSONObject(secaoId);
                    texto(corpo, secao.getString("titulo"), 20, true);
                    JSONArray paragrafos = secao.getJSONArray("paragrafos");
                    for (int paragrafoId = 0; paragrafoId < paragrafos.length(); paragrafoId++) {
                        texto(corpo, paragrafos.getString(paragrafoId), 16, false)
                                .setTextIsSelectable(true);
                    }
                }
                break;
            }
        } catch (Exception falha) {
            erro(
                    new Exception(
                            "Não foi possível carregar o documento desta versão do aplicativo."));
        }
        botao(corpo, "Voltar", "voltar");
    }

    /** Retorna à tela de origem após a leitura. */
    @Override
    public void onClick(View tela) {
        finish();
    }
}
