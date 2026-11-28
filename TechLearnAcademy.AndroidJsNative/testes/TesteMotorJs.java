package br.com.techlearn.academy;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJSON;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** Verifica os contratos locais pelo mesmo motor Rhino usado no Android. */
public final class TesteMotorJs {
    private static int verificacoes;

    /** Conta a verificação e identifica o cenário quando ela falha. */
    private static void exigir(boolean condicao, String cenario) {
        verificacoes++;
        if (!condicao) throw new AssertionError(cenario);
    }

    /** Interpreta o JSON no Rhino para inspecionar valores com os tipos da aplicação. */
    private static Scriptable objeto(String json) {
        Context contexto = Context.enter();
        try {
            Scriptable escopo = contexto.initSafeStandardObjects();
            return (Scriptable)
                    NativeJSON.parse(
                            contexto,
                            escopo,
                            json,
                            (motor, origem, receptor, argumentos) -> argumentos[1]);
        } finally {
            Context.exit();
        }
    }

    /** Lê uma propriedade do objeto devolvido pelo motor. */
    private static Object campo(Scriptable objeto, String nome) {
        return ScriptableObject.getProperty(objeto, nome);
    }

    /** Consulta a propriedade como texto nas comparações do teste. */
    private static String texto(Scriptable objeto, String nome) {
        return Context.toString(campo(objeto, nome));
    }

    /** Consulta a propriedade como número nos cenários de progresso. */
    private static double numero(Scriptable objeto, String nome) {
        return Context.toNumber(campo(objeto, nome));
    }

    /** Consulta a propriedade como condição booleana. */
    private static boolean booleano(Scriptable objeto, String nome) {
        return Context.toBoolean(campo(objeto, nome));
    }

    /** Confere que a validação aceita os argumentos do cenário. */
    private static void aceita(String operacao, Object... argumentos) throws Exception {
        MotorJs.validar(operacao, argumentos);
        verificacoes++;
    }

    /** Confere que a entrada recusada produz uma mensagem de validação. */
    private static void rejeita(String cenario, String operacao, Object... argumentos) {
        exigir(!MotorJs.texto(operacao, argumentos).isEmpty(), cenario);
    }

    /** Gera textos com comprimento exato para testar os limites dos campos. */
    private static String repetir(char letra, int tamanho) {
        StringBuilder texto = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) texto.append(letra);
        return texto.toString();
    }

    /** Verifica a abertura e a limpeza da sessão para os perfis reconhecidos. */
    private static void conferirSessoes() throws Exception {
        exigir(!MotorJs.booleano("sessaoAtiva"), "Inicialização sem credenciais");
        for (String perfil : new String[] {"Aluno", "Mentor", "Gestor", "Administrador"}) {
            aceita(
                    "iniciarSessao",
                    "{\"perfil\":\"" + perfil + "\",\"token\":\"token-" + perfil + "\"}");
            exigir(
                    MotorJs.booleano("perfil", perfil),
                    "Perfil disponível imediatamente após login: " + perfil);
            exigir(MotorJs.booleano("sessaoAtiva"), "Sessão ativa: " + perfil);
            aceita(
                    "atualizarUsuario",
                    "{\"perfil\":\"" + perfil + "\",\"nome\":\"Pessoa de Teste\",\"id\":7}");
            exigir(
                    texto(objeto(MotorJs.texto("dadosUsuario")), "nome").equals("Pessoa de Teste"),
                    "Perfil carregado: " + perfil);
            Scriptable pedido = objeto(MotorJs.texto("requisicao", "GET", "api/usuarios/perfil"));
            exigir(
                    texto(pedido, "autorizacao").equals("Bearer token-" + perfil),
                    "Token correto por perfil: " + perfil);
            MotorJs.texto("limparSessao");
            exigir(!MotorJs.booleano("sessaoAtiva"), "Logout: " + perfil);
            exigir(
                    MotorJs.texto("dadosUsuario").equals("{}"),
                    "Logout elimina dados pessoais: " + perfil);
        }

        String[] invalidos = {
            "{",
            "null",
            "[]",
            "42",
            "{}",
            "{\"perfil\":\"Outro\",\"token\":\"credencial\"}",
            "{\"perfil\":\"Aluno\",\"token\":\"\"}",
            "{\"perfil\":\"Aluno\",\"token\":\"   \"}",
            "{\"perfil\":\"Aluno\",\"token\":123}"
        };
        for (String invalido : invalidos) {
            aceita("iniciarSessao", "{\"perfil\":\"Aluno\",\"token\":\"token-anterior\"}");
            rejeita("Login inválido devolve mensagem: " + invalido, "iniciarSessao", invalido);
            exigir(
                    !MotorJs.booleano("sessaoAtiva"),
                    "Login inválido elimina token anterior: " + invalido);
            exigir(
                    MotorJs.texto("dadosUsuario").equals("{}"),
                    "Login inválido elimina perfil anterior: " + invalido);
            exigir(
                    texto(
                                    objeto(MotorJs.texto("requisicao", "GET", "api/aluno/painel")),
                                    "autorizacao")
                            .isEmpty(),
                    "Nenhuma credencial residual após falha");
        }
        conferirAtualizacaoUsuario();
        System.out.println(
                "Sessões: quatro perfis, logout e rejeição de respostas inválidas conferidos.");
    }

    /** Confere as atualizações do perfil e a preservação da autorização. */
    private static void conferirAtualizacaoUsuario() throws Exception {
        aceita("iniciarSessao", "{\"perfil\":\"Aluno\",\"token\":\"token-preservado\"}");
        aceita(
                "atualizarUsuario",
                "{\"perfil\":\"Aluno\",\"nome\":\"Pessoa Confirmada\",\"id\":9}");
        String usuarioAnterior = MotorJs.texto("dadosUsuario");
        String[] atualizacoesInvalidas = {
            "null",
            "[]",
            "{",
            "42",
            "\"texto\"",
            "true",
            "{}",
            "{\"perfil\":\"Outro\",\"nome\":\"Invalido\"}"
        };
        for (String atualizacao : atualizacoesInvalidas) {
            rejeita(
                    "Atualização inválida devolve mensagem: " + atualizacao,
                    "atualizarUsuario",
                    atualizacao);
            exigir(
                    MotorJs.texto("dadosUsuario").equals(usuarioAnterior),
                    "Atualização recusada preserva todos os dados anteriores: " + atualizacao);
            exigir(
                    MotorJs.booleano("sessaoAtiva"),
                    "Atualização recusada preserva a sessão: " + atualizacao);
            exigir(
                    texto(
                                    objeto(
                                            MotorJs.texto(
                                                    "requisicao", "GET", "api/usuarios/perfil")),
                                    "autorizacao")
                            .equals("Bearer token-preservado"),
                    "Atualização recusada preserva o token: " + atualizacao);
        }
        MotorJs.texto("limparSessao");
    }

    /** Exercita entradas válidas e inválidas nos campos do cadastro. */
    private static void conferirValidacoes() throws Exception {
        aceita("validarNome", "Li");
        aceita("validarNome", repetir('a', 100));
        rejeita("Nome curto", "validarNome", "A");
        rejeita("Nome longo", "validarNome", repetir('a', 101));
        aceita("validarEmail", "pessoa@example.com", true);
        rejeita("E-mail recusado pelo Android", "validarEmail", "endereco-invalido", false);
        rejeita("E-mail longo", "validarEmail", repetir('a', 255), true);
        aceita("validarTelefone", "");
        aceita("validarTelefone", "1234567890");
        aceita("validarTelefone", "12987654321");
        for (String telefone :
                new String[] {"123456789", "123456789012", "1298765432a", "+5512987654321"}) {
            rejeita("Telefone inválido: " + telefone, "validarTelefone", telefone);
        }
        aceita("validarGenero", "", "");
        aceita("validarGenero", "Masculino", "");
        aceita("validarGenero", "Feminino", "");
        aceita("validarGenero", "Outro", "Não binário");
        aceita("validarGenero", "Outro", repetir('a', 60));
        rejeita("Gênero não selecionado", "validarGenero", "Selecione", "");
        aceita("validarGenero", "Outro", "");
        rejeita("Descrição curta", "validarGenero", "Outro", "A");
        rejeita("Descrição longa", "validarGenero", "Outro", repetir('a', 61));

        aceita("validarSenha", "Senha01!", "Senha01!", "KIIIIMMA");
        aceita("validarSenha", "Árvore²!", "Árvore²!", "KIIIIIMA");
        // A letra deseret ocupa dois chars UTF-16, mas conta como um ponto Unicode.
        aceita("validarSenha", "\uD801\uDC00rvore1!", "\uD801\uDC00rvore1!", "KIIIIIMA");
        rejeita(
                "Sete pontos Unicode",
                "validarSenha",
                "\uD801\uDC00rvor1!",
                "\uD801\uDC00rvor1!",
                "KIIIIMA");
        rejeita("Senhas diferentes", "validarSenha", "Senha01!", "Senha02!", "KIIIIMMA");
        rejeita("Senha sem maiúscula", "validarSenha", "senha01!", "senha01!", "IIIIIMMA");
        rejeita("Senha sem número", "validarSenha", "Senhaaa!", "Senhaaa!", "KIIIIIIA");
        rejeita("Senha sem especial", "validarSenha", "Senha012", "Senha012", "KIIIIMMM");
        rejeita("Senha com espaço", "validarSenha", "Senha01! ", "Senha01! ", "KIIIIMMAB");
        rejeita(
                "Senha com espaço Unicode",
                "validarSenha",
                "Senha01!\u00A0",
                "Senha01!\u00A0",
                "KIIIIMMAB");
        aceita("validarAceite", true);
        rejeita("Sem concordância", "validarAceite", false);
        rejeita("Concordância não pode ser texto", "validarAceite", "true");
        rejeita("Concordância omitida", "validarAceite");
        System.out.println(
                "Validações: dados opcionais, concordância obrigatória e senhas Unicode"
                    + " conferidos.");
    }

    /** Confere os endereços, os métodos e as mensagens sem acessar o servidor. */
    private static void conferirApi() throws Exception {
        MotorJs.texto("limparSessao");
        for (String metodo : new String[] {"GET", "POST", "PUT", "DELETE"}) {
            Scriptable pedido =
                    objeto(MotorJs.texto("requisicao", metodo, "api/cursos?busca=Java%20Script"));
            exigir(texto(pedido, "metodo").equals(metodo), "Método HTTP mantido: " + metodo);
            exigir(texto(pedido, "url").startsWith("https://"), "Transporte HTTPS");
            exigir(
                    texto(pedido, "url").endsWith("api/cursos?busca=Java%20Script"),
                    "Consulta codificada preservada");
            exigir(texto(pedido, "autorizacao").isEmpty(), "Requisição pública sem token");
            exigir(numero(pedido, "limiteTempo") > 0, "Timeout definido");
        }
        for (String rota :
                new String[] {
                    "fora",
                    "https://example.com/api/usuarios",
                    "api/../administracao",
                    "api/cursos#fragmento",
                    "api/cursos\n",
                    "api/\\usuarios"
                }) {
            exigir(
                    texto(objeto(MotorJs.texto("requisicao", "GET", rota)), "erro")
                            .contains("inválido"),
                    "Rota recusada: " + rota);
        }
        exigir(
                texto(objeto(MotorJs.texto("requisicao", "TRACE", "api/cursos")), "erro")
                        .contains("inválido"),
                "Método não suportado recusado");
        exigir(MotorJs.texto("erroHttp", 401, "").contains("401"), "Erro HTTP sem corpo");
        exigir(
                MotorJs.texto("erroHttp", 503, "<html>indisponível</html>").contains("503"),
                "Erro HTTP com corpo HTML");
        exigir(
                MotorJs.texto("erroHttp", 400, "{\"mensagem\":\"Dados incorretos\"}")
                        .equals("Dados incorretos"),
                "Mensagem funcional preservada");
        exigir(
                MotorJs.texto("erroConexao", true).contains("demorou"),
                "Timeout tem mensagem própria");
        exigir(
                MotorJs.texto("erroConexao", false).contains("internet"),
                "Conexão tem mensagem própria");
        System.out.println(
                "API: autorização, rotas, métodos e mensagens conferidos sem acessar o servidor.");
    }

    /** Monta um painel de exemplo com os valores de XP do cenário. */
    private static String painel(
            int total, int nivel, int proximo, int falta, double progresso, int cursos) {
        return "{\"xpTotal\":"
                + total
                + ",\"nivel\":"
                + nivel
                + ",\"xpProximoNivel\":"
                + proximo
                + ",\"xpParaProximoNivel\":"
                + falta
                + ",\"progressoXp\":"
                + progresso
                + ",\"cursosConcluidos\":"
                + cursos
                + "}";
    }

    /** Lê o resumo de XP produzido pelo código do aplicativo. */
    private static Scriptable xp(String painel) {
        return objeto(MotorJs.texto("resumirXp", painel));
    }

    /** Verifica os limites de nível e o tratamento de painéis incompletos. */
    private static void conferirXp() {
        Scriptable inicio = xp(painel(0, 1, 300, 300, 0, 0));
        exigir(booleano(inicio, "disponivel"), "Aluno sem XP continua com painel disponível");
        exigir(
                numero(inicio, "nivel") == 1 && numero(inicio, "xpTotal") == 0,
                "Primeiro nível sem pontos inventados");
        exigir(
                numero(inicio, "progresso") == 0 && numero(inicio, "cursosConcluidos") == 0,
                "Progresso inicial vazio");

        Scriptable limiar = xp(painel(300, 2, 750, 450, 0, 3));
        exigir(
                numero(limiar, "nivel") == 2 && numero(limiar, "xpTotal") == 300,
                "XP do limiar pertence ao novo nível");
        exigir(
                numero(limiar, "xpParaProximoNivel") == 450 && numero(limiar, "progresso") == 0,
                "Barra reinicia no novo nível");

        Scriptable avancado = xp(painel(8400, 10, 9750, 1350, 18.2, 42));
        exigir(
                numero(avancado, "nivel") == 10 && numero(avancado, "xpParaProximoNivel") == 1350,
                "Nível avançado preservado");
        exigir(
                numero(avancado, "progresso") == 18.2 && numero(avancado, "cursosConcluidos") == 42,
                "Progresso decimal e cursos preservados");

        // A apresentação respeita a API mesmo se o servidor mudar as faixas de nível.
        Scriptable regraServidor = xp(painel(120, 4, 500, 380, 24, 2));
        exigir(
                numero(regraServidor, "nivel") == 4,
                "Aplicativo não recalcula o nível nem concede pontos localmente");
        exigir(
                numero(xp(painel(100, 1, 300, 200, 150, 1)), "progresso") == 100,
                "Barra limitada ao máximo");

        for (String invalido :
                new String[] {
                    "{}",
                    "null",
                    "[]",
                    "{\"xpTotal\":0}",
                    painel(-1, 1, 300, 301, 0, 0),
                    painel(0, 0, 300, 300, 0, 0),
                    painel(300, 1, 300, 0, 100, 1),
                    painel(100, 1, 300, -1, 0, 1),
                    painel(100, 1, 300, 200, -10, 1),
                    painel(100, 1, 300, 200, 30, -1),
                    "{\"xpTotal\":\"0\",\"nivel\":1,\"xpProximoNivel\":300,\"xpParaProximoNivel\":300,\"progressoXp\":0,\"cursosConcluidos\":0}"
                }) {
            exigir(
                    !booleano(xp(invalido), "disponivel"),
                    "XP ausente ou inválido não vira pontuação fictícia: " + invalido);
        }
        System.out.println(
                "XP: zero, mudança de nível, nível avançado, contrato ausente e dados inválidos"
                        + " conferidos.");
    }

    /** Executa os cenários no motor Rhino e exibe o total de verificações. */
    public static void main(String[] argumentos) throws Exception {
        try (Reader fonte =
                Files.newBufferedReader(Paths.get(argumentos[0]), StandardCharsets.UTF_8)) {
            MotorJs.iniciar(fonte);
        }
        conferirSessoes();
        conferirValidacoes();
        conferirApi();
        conferirXp();
        System.out.println(
                "APROVADO: " + verificacoes + " verificações locais no motor Rhino 1.7.15.1.");
        System.out.println(
                "Escopo: contratos JavaScript e ponte Java. Não substitui testes em aparelho ou API"
                        + " autenticada.");
    }
}
