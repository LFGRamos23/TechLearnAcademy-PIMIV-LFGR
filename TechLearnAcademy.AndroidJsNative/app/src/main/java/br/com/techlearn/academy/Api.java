package br.com.techlearn.academy;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;

/** Transporta solicitações HTTPS e limita o tamanho das respostas. */
public class Api {

    /** Associa a mensagem ao status HTTP. Falhas locais usam o código zero. */
    public static class Erro extends Exception {
        public final int status;

        /** Preserva o status para que a tela reconheça, por exemplo, uma sessão expirada. */
        public Erro(int status, String mensagem) {
            super(mensagem);
            this.status = status;
        }
    }

    /** Configura o endereço, os prazos e a autorização definidos pelo cliente JavaScript. */
    private static HttpURLConnection abrir(String metodo, String caminho) throws Exception {
        JSONObject pedido = new JSONObject(MotorJs.texto("requisicao", metodo, caminho));
        if (pedido.has("erro")) throw new Erro(0, pedido.getString("erro"));
        HttpURLConnection conexao =
                (HttpURLConnection) new URL(pedido.getString("url")).openConnection();
        conexao.setRequestMethod(pedido.getString("metodo"));
        conexao.setConnectTimeout(pedido.getInt("limiteTempo"));
        conexao.setReadTimeout(pedido.getInt("limiteTempo"));
        conexao.setInstanceFollowRedirects(false);
        conexao.setRequestProperty("Accept", "application/json");
        // O servidor verifica a sessão e as permissões em cada solicitação.
        String autorizacao = pedido.getString("autorizacao");
        if (!autorizacao.isEmpty()) conexao.setRequestProperty("Authorization", autorizacao);
        return conexao;
    }

    /** Envia o corpo JSON quando presente e traduz falhas de conexão para a tela. */
    public static String enviar(String metodo, String caminho, JSONObject dados) throws Exception {
        HttpURLConnection conexao = null;
        try {
            conexao = abrir(metodo, caminho);
            if (dados != null) {
                conexao.setDoOutput(true);
                conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(dados.toString().getBytes("UTF-8"));
                }
            }
            return new String(resposta(conexao), "UTF-8");
        } catch (Erro erro) {
            throw erro;
        } catch (SocketTimeoutException erro) {
            throw new Erro(0, MotorJs.texto("erroConexao", true));
        } catch (java.io.IOException erro) {
            throw new Erro(0, MotorJs.texto("erroConexao", false));
        } finally {
            if (conexao != null) conexao.disconnect();
        }
    }

    /** Baixa os bytes do recurso usando a autorização da sessão atual. */
    public static byte[] baixar(String caminho) throws Exception {
        HttpURLConnection conexao = abrir("GET", caminho);
        try {
            return resposta(conexao);
        } finally {
            conexao.disconnect();
        }
    }

    /** Envia os campos do material e o PDF no mesmo formulário multipart. */
    public static String enviarPdf(String metodo, String caminho, JSONObject dados, byte[] arquivo)
            throws Exception {
        HttpURLConnection conexao = abrir(metodo, caminho);
        String limite = "TechLearn" + java.util.UUID.randomUUID();
        try {
            conexao.setDoOutput(true);
            conexao.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + limite);
            try (OutputStream saida = conexao.getOutputStream()) {
                java.util.Iterator<String> campos = dados.keys();
                while (campos.hasNext()) {
                    String nome = campos.next();
                    String parte =
                            "--"
                                    + limite
                                    + "\r\nContent-Disposition: form-data; name=\""
                                    + nome
                                    + "\"\r\n\r\n"
                                    + dados.get(nome)
                                    + "\r\n";
                    saida.write(parte.getBytes("UTF-8"));
                }
                saida.write(
                        ("--"
                                        + limite
                                        + "\r\n"
                                        + "Content-Disposition: form-data; name=\"arquivo\";"
                                        + " filename=\"material.pdf\"\r\n"
                                        + "Content-Type: application/pdf\r\n\r\n")
                                .getBytes("UTF-8"));
                saida.write(arquivo);
                saida.write(("\r\n--" + limite + "--\r\n").getBytes("UTF-8"));
            }
            return new String(resposta(conexao), "UTF-8");
        } finally {
            conexao.disconnect();
        }
    }

    /** Interrompe a leitura assim que os dados excedem o limite informado. */
    public static byte[] ler(InputStream entrada, int limite) throws Exception {
        try (InputStream fluxo = entrada;
                ByteArrayOutputStream saida = new ByteArrayOutputStream()) {
            byte[] parte = new byte[8192];
            int quantidade;
            while ((quantidade = fluxo.read(parte)) != -1) {
                if (saida.size() + quantidade > limite)
                    throw new Erro(0, "O arquivo ultrapassa o tamanho permitido.");
                saida.write(parte, 0, quantidade);
            }
            return saida.toByteArray();
        }
    }

    /** Lê o corpo adequado ao status HTTP e encaminha a mensagem de erro da API. */
    private static byte[] resposta(HttpURLConnection conexao) throws Exception {
        int status = conexao.getResponseCode();
        InputStream entrada =
                status >= 200 && status < 300 ? conexao.getInputStream() : conexao.getErrorStream();
        byte[] bytes = entrada == null ? new byte[0] : ler(entrada, 12 * 1024 * 1024);
        if (status < 200 || status >= 300) {
            throw new Erro(status, MotorJs.texto("erroHttp", status, new String(bytes, "UTF-8")));
        }
        return bytes;
    }
}
