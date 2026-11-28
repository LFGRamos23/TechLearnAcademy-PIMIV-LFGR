package br.com.techlearn.academy;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/** Exibe e exporta PDFs nativos sem renderizar ou copiar arquivos na thread da tela. */
public class PdfActivity extends TelaBase {
    // Documento e descritor são acessados exclusivamente pelo executor sequencial.
    private PdfRenderer documento;
    private ParcelFileDescriptor descritor;
    private File arquivo;
    private volatile boolean encerrada;
    private ImageView imagem;
    private TextView paginaTexto;
    private Button anterior, proxima;
    private Bitmap paginaImagem;
    private int pagina;
    private int totalPaginas;

    /** Baixa o material do módulo e prepara o leitor nativo de PDF. */
    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (isFinishing()) return;
        preparar("Leitor de PDF");
        paginaTexto = texto(corpo, "Abrindo documento...", 18, true);
        anterior = botao(corpo, "Página anterior", "anterior");
        proxima = botao(corpo, "Próxima página", "proxima");
        anterior.setEnabled(false);
        proxima.setEnabled(false);
        botao(corpo, "Salvar PDF", "salvar");
        botao(corpo, "Voltar", "voltar");
        imagem = new ImageView(this);
        imagem.setAdjustViewBounds(true);
        imagem.setContentDescription("Página do documento PDF");
        corpo.addView(imagem, new LinearLayout.LayoutParams(-1, -2));
        final int materialId = getIntent().getIntExtra("id", 0);
        arquivo =
                new File(
                        getCacheDir(), "material-" + materialId + "-" + System.nanoTime() + ".pdf");
        final int largura = larguraDaPagina();
        bloquear(true);
        tarefas.execute(
                () -> {
                    try {
                        byte[] bytes = Api.baixar("api/materiais/" + materialId + "/arquivo");
                        if (encerrada) return;
                        try (FileOutputStream saida = new FileOutputStream(arquivo)) {
                            saida.write(bytes);
                        }
                        descritor =
                                ParcelFileDescriptor.open(
                                        arquivo, ParcelFileDescriptor.MODE_READ_ONLY);
                        documento = new PdfRenderer(descritor);
                        if (documento.getPageCount() == 0)
                            throw new IOException("O PDF não possui páginas.");
                        renderizarPagina(0, largura);
                    } catch (Exception falha) {
                        informarFalha(falha);
                    }
                });
    }

    /** Limita a largura da imagem para controlar o uso de memória. */
    private int larguraDaPagina() {
        return Math.max(1, Math.min(getResources().getDisplayMetrics().widthPixels - dp(40), 1400));
    }

    /** Agenda a renderização da página fora da interface. */
    private void mostrarPagina(int indice) {
        final int largura = larguraDaPagina();
        bloquear(true);
        tarefas.execute(
                () -> {
                    try {
                        renderizarPagina(indice, largura);
                    } catch (Exception falha) {
                        informarFalha(falha);
                    }
                });
    }

    /** Mantém a proporção da página e libera a imagem substituída. */
    private void renderizarPagina(int indice, int larguraDisponivel) throws Exception {
        if (encerrada) return;
        Bitmap novaImagem = null;
        try (PdfRenderer.Page atual = documento.openPage(indice)) {
            int largura = larguraDisponivel;
            int altura =
                    Math.max(1, Math.round((float) largura * atual.getHeight() / atual.getWidth()));
            // Limita a altura de páginas longas antes de reservar memória para a imagem.
            if (altura > 3000) {
                largura = Math.max(1, Math.round((float) largura * 3000 / altura));
                altura = 3000;
            }
            novaImagem = Bitmap.createBitmap(largura, altura, Bitmap.Config.ARGB_8888);
            novaImagem.eraseColor(Color.WHITE);
            atual.render(novaImagem, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        } catch (Exception falha) {
            if (novaImagem != null) novaImagem.recycle();
            throw falha;
        }
        final Bitmap pronta = novaImagem;
        final int quantidade = documento.getPageCount();
        runOnUiThread(
                () -> {
                    if (encerrada || isFinishing() || isDestroyed()) {
                        pronta.recycle();
                        return;
                    }
                    imagem.setImageBitmap(null);
                    if (paginaImagem != null) paginaImagem.recycle();
                    paginaImagem = pronta;
                    pagina = indice;
                    totalPaginas = quantidade;
                    imagem.setImageBitmap(pronta);
                    paginaTexto.setText(getString(R.string.pagina_pdf, pagina + 1, totalPaginas));
                    bloquear(false);
                    anterior.setEnabled(pagina > 0);
                    proxima.setEnabled(pagina + 1 < totalPaginas);
                    aviso("Use Próxima página ou salve o documento para abrir no seu leitor.");
                });
    }

    /** Devolve o erro à tela e direciona sessões expiradas ao login. */
    private void informarFalha(Exception falha) {
        runOnUiThread(
                () -> {
                    if (encerrada || isFinishing() || isDestroyed()) return;
                    bloquear(false);
                    if (falha instanceof Api.Erro && ((Api.Erro) falha).status == 401)
                        voltarAoLogin();
                    else erro(falha);
                });
    }

    /** Navega pelas páginas ou abre o seletor de destino para salvar o PDF. */
    @Override
    public void onClick(View tela) {
        if (ocupado) return;
        String acao = acao(tela);
        if (acao.equals("voltar")) {
            finish();
            return;
        }
        if (totalPaginas == 0) {
            aviso("Aguarde o carregamento do PDF.");
            return;
        }
        if (acao.equals("anterior") && pagina > 0) mostrarPagina(pagina - 1);
        if (acao.equals("proxima") && pagina + 1 < totalPaginas) mostrarPagina(pagina + 1);
        if (acao.equals("salvar")) {
            try {
                Intent pedido = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                pedido.addCategory(Intent.CATEGORY_OPENABLE);
                pedido.setType("application/pdf");
                pedido.putExtra(Intent.EXTRA_TITLE, "Material-TechLearn.pdf");
                startActivityForResult(pedido, 1);
            } catch (android.content.ActivityNotFoundException falha) {
                erro(new Exception("Não há seletor de arquivos disponível neste aparelho."));
            }
        }
    }

    /** Copia o PDF para o destino escolhido pelo usuário. */
    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if (pedido != 1 || resultado != RESULT_OK || dados == null || dados.getData() == null)
            return;
        final Uri destino = dados.getData();
        bloquear(true);
        tarefas.execute(
                () -> {
                    try (InputStream entrada = new FileInputStream(arquivo);
                            OutputStream saida = getContentResolver().openOutputStream(destino)) {
                        if (saida == null)
                            throw new IOException("O destino do PDF não está disponível.");
                        byte[] parte = new byte[8192];
                        int quantidade;
                        while ((quantidade = entrada.read(parte)) != -1)
                            saida.write(parte, 0, quantidade);
                    } catch (Exception falha) {
                        informarFalha(falha);
                        return;
                    }
                    runOnUiThread(
                            () -> {
                                if (encerrada || isFinishing() || isDestroyed()) return;
                                bloquear(false);
                                aviso("PDF salvo no local escolhido.");
                            });
                });
    }

    /** Enfileira o fechamento do leitor após as tarefas de leitura ou cópia. */
    @Override
    public void onDestroy() {
        encerrada = true;
        if (imagem != null) imagem.setImageBitmap(null);
        if (paginaImagem != null) paginaImagem.recycle();
        // A limpeza entra depois da renderização/cópia, evitando fechar um PDF ainda em uso.
        tarefas.execute(
                () -> {
                    if (documento != null) documento.close();
                    try {
                        if (descritor != null) descritor.close();
                    } catch (IOException ignorado) {
                    }
                    if (arquivo != null) arquivo.delete();
                });
        super.onDestroy();
    }
}
