package br.com.techlearn.academy;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;

import org.json.JSONObject;

/** Coleta os dados dos materiais e encaminha links ou arquivos PDF. */
public class MaterialActivity extends TelaBase {
    private int materialId, moduloId;
    private boolean arquivoExistente;
    private Uri arquivo;
    private EditText titulo, url;
    private TextView nomeArquivo;
    private Spinner tipo;
    private CheckBox ativo;

    /** Prepara os campos do material e recupera os valores disponíveis para edição. */
    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (isFinishing()) return;
        moduloId = getIntent().getIntExtra("moduloId", 0);
        preparar("Material de estudo");
        titulo = campo(corpo, "Título", InputType.TYPE_CLASS_TEXT);
        tipo = opcoes(corpo, "Tipo", new String[] {"Link", "PDF"});
        url =
                campo(
                        corpo,
                        "Endereço do material (para links e PDFs externos)",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        texto(
                corpo,
                "Para enviar um documento, selecione PDF e escolha um arquivo de até 10 MB.",
                15,
                false);
        nomeArquivo = texto(corpo, "Nenhum arquivo selecionado.", 15, false);
        botao(corpo, "Selecionar PDF", "arquivo");
        ativo = marcar(corpo, "Material ativo", true);
        try {
            String recebido = getIntent().getStringExtra("dados");
            if (recebido != null) {
                JSONObject dados = new JSONObject(recebido);
                materialId = dados.getInt("id");
                titulo.setText(dados.getString("titulo"));
                tipo.setSelection(dados.getString("tipo").equals("PDF") ? 1 : 0);
                url.setText(dados.optString("url"));
                ativo.setChecked(dados.getBoolean("ativo"));
                arquivoExistente = dados.optBoolean("arquivo");
                if (arquivoExistente)
                    nomeArquivo.setText(
                            getString(R.string.pdf_atual, dados.optString("arquivoNome")));
                botao(corpo, "Excluir material", "excluir");
            } else ativo.setVisibility(View.GONE);
        } catch (Exception falha) {
            erro(falha);
        }
        botao(corpo, "Salvar material", "salvar");
        botao(corpo, "Cancelar", "voltar");
    }

    /** Encaminha links e PDFs para suas respectivas formas de envio. */
    @Override
    public void onClick(View tela) {
        if (ocupado) return;
        String acao = acao(tela);
        if (acao.equals("voltar")) {
            finish();
            return;
        }
        if (acao.equals("excluir")) {
            confirmar("Retirar este material das telas?", "excluir");
            return;
        }
        if (acao.equals("arquivo")) {
            Intent pedido = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pedido.addCategory(Intent.CATEGORY_OPENABLE);
            pedido.setType("application/pdf");
            startActivityForResult(pedido, 1);
            return;
        }
        try {
            Validacao.exigir(!valor(titulo).trim().isEmpty(), "Informe o título do material.");
            JSONObject dados = new JSONObject();
            dados.put("moduloId", moduloId);
            dados.put("titulo", valor(titulo).trim());
            dados.put("ativo", ativo.isChecked());
            boolean pdf = tipo.getSelectedItem().toString().equals("PDF");
            if (pdf && arquivo != null) {
                String caminho =
                        materialId == 0
                                ? "api/materiais/pdf"
                                : "api/materiais/" + materialId + "/pdf";
                pedirPdf(materialId == 0 ? "POST" : "PUT", caminho, dados, arquivo, "salvar");
            } else {
                Validacao.exigir(
                        !valor(url).trim().isEmpty() || (pdf && arquivoExistente),
                        "Informe o endereço ou selecione um PDF.");
                dados.put("tipo", pdf ? "PDF" : "Link");
                dados.put("url", valor(url).trim());
                pedir(
                        materialId == 0 ? "POST" : "PUT",
                        "api/materiais" + (materialId == 0 ? "" : "/" + materialId),
                        dados,
                        "salvar");
            }
        } catch (Exception falha) {
            erro(falha);
        }
    }

    /** Guarda a referência ao documento escolhido no seletor do Android. */
    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if (pedido == 1 && resultado == RESULT_OK && dados != null) {
            arquivo = dados.getData();
            tipo.setSelection(1);
            nomeArquivo.setText(R.string.pdf_selecionado);
        }
    }

    /** Solicita a retirada do material após confirmação. */
    @Override
    protected void executarAcao(String acao) {
        pedir("DELETE", "api/materiais/" + materialId, null, "excluir");
    }

    /** Exibe a mensagem da API e retorna ao módulo. */
    @Override
    protected void receber(String operacao, String resposta) throws Exception {
        Toast.makeText(this, new JSONObject(resposta).getString("mensagem"), Toast.LENGTH_LONG)
                .show();
        finish();
    }
}
