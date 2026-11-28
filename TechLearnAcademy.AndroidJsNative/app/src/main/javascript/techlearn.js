"use strict";

// Mantém a sessão apenas na memória; a API continua responsável pelas permissões.
class Sessao {
    // Inicia a sessão com os dados de usuário e o token vazios.
    constructor() { this.limpar(); }

    // Descarta a sessão anterior antes de validar a resposta do novo login.
    iniciar(resposta) {
        this.limpar();
        let usuario;
        try { usuario = JSON.parse(resposta); }
        catch (erro) { return "A API não devolveu uma sessão válida."; }
        if (!usuario || typeof usuario !== "object" || Array.isArray(usuario)) {
            return "A API não devolveu uma sessão válida.";
        }
        if (!this._perfilValido(usuario.perfil)) return "Perfil de usuário não reconhecido.";
        if (typeof usuario.token !== "string" || !usuario.token.trim()) {
            return "A API não devolveu uma sessão válida.";
        }
        this._token = usuario.token;
        this._usuario = { perfil: usuario.perfil };
        return "";
    }

    // Atualiza os dados do perfil depois de verificar o formato recebido.
    atualizar(dados) {
        let usuario;
        try { usuario = JSON.parse(dados); }
        catch (erro) { return "Dados de usuário inválidos."; }
        if (!usuario || typeof usuario !== "object" || Array.isArray(usuario) || !this._perfilValido(usuario.perfil)) {
            return "Dados de usuário inválidos.";
        }
        this._usuario = usuario;
        return "";
    }

    // Reconhece os quatro perfis aceitos pelo aplicativo.
    _perfilValido(perfil) {
        return ["Aluno", "Mentor", "Gestor", "Administrador"].indexOf(perfil) !== -1;
    }

    // Serializa o perfil para leitura pela camada Android.
    dados() { return JSON.stringify(this._usuario); }
    // Confere se a sessão pertence ao perfil solicitado.
    perfil(nome) { return this._usuario.perfil === nome; }
    // Indica se existe um token local para acompanhar os pedidos.
    ativa() { return this._token !== ""; }
    // Monta o cabeçalho Bearer quando a sessão possui um token.
    autorizacao() { return this.ativa() ? "Bearer " + this._token : ""; }

    // Remove da memória o token e o perfil da conta.
    limpar() {
        this._token = "";
        this._usuario = {};
        return "";
    }
}

// Retorna mensagens objetivas; uma string vazia indica que o dado foi aceito.
class Validacao {
    // Devolve a mensagem do formulário quando a condição falha.
    exigir(condicao, mensagem) { return condicao ? "" : mensagem; }

    // Aplica os limites de comprimento do nome.
    nome(nome) {
        return this.exigir(nome.length >= 2 && nome.length <= 100,
            "O nome deve ter de 2 a 100 caracteres.");
    }

    // Combina a verificação do endereço feita pelo Android com o limite de tamanho.
    email(email, enderecoValido) {
        return this.exigir(email.length <= 254 && enderecoValido,
            "Informe um e-mail válido de até 254 caracteres.");
    }

    // Aceita o campo vazio ou um telefone com DDD e dez ou onze dígitos.
    telefone(telefone) {
        return this.exigir(telefone === "" || /^[0-9]{10,11}$/.test(telefone),
            "Informe um telefone com DDD e 10 ou 11 números.");
    }

    // Valida a opção de gênero e a descrição de Outro quando informada.
    genero(genero, outro) {
        if (genero === "") return "";
        if (["Masculino", "Feminino", "Outro"].indexOf(genero) === -1) return "Selecione o gênero.";
        return this.exigir(genero !== "Outro" || outro === "" || (outro.length >= 2 && outro.length <= 60),
            "Informe a descrição de Outro com 2 a 60 caracteres.");
    }

    // Verifica a composição da senha por ponto Unicode e compara a confirmação.
    senha(senha, confirmacao, categorias) {
        // O Android classifica cada ponto Unicode: 1=espaço, 2=maiúscula, 4=número, 8=letra ou número.
        const ESPACO = 1;
        const MAIUSCULA = 2;
        const NUMERO = 4;
        const LETRA_OU_NUMERO = 8;
        if (categorias.length < 8) return "A senha deve ter pelo menos 8 caracteres.";
        let maiuscula = false;
        let numero = false;
        let especial = false;
        for (let i = 0; i < categorias.length; i++) {
            const flags = categorias.charCodeAt(i) - 65;
            if (flags & ESPACO) return "A senha não pode conter espaços.";
            maiuscula = maiuscula || Boolean(flags & MAIUSCULA);
            numero = numero || Boolean(flags & NUMERO);
            especial = especial || !(flags & LETRA_OU_NUMERO);
        }
        if (!maiuscula) return "Inclua uma letra maiúscula.";
        if (!numero) return "Inclua um número.";
        if (!especial) return "Inclua um caractere especial.";
        return this.exigir(senha === confirmacao, "As senhas devem ser exatamente iguais.");
    }

    // Aceita apenas o valor booleano verdadeiro para registrar a concordância.
    aceite(aceitou) {
        return this.exigir(aceitou === true,
            "Leia e confirme a concordância com os Termos de Uso e a Política de Privacidade.");
    }
}

// Descreve a requisição; o transporte HTTPS pertence à camada Android.
class ClienteApi {
    // Vincula o endereço da API à sessão usada nas requisições.
    constructor(sessao) {
        this._sessao = sessao;
        this._origem = "https://techlearn-proj-pim-hyayf7cehyd3edfq.westus3-01.azurewebsites.net/";
    }

    // Valida método e caminho antes de montar os parâmetros da conexão.
    requisicao(metodo, caminho) {
        if (["GET", "POST", "PUT", "DELETE"].indexOf(metodo) === -1 ||
                caminho.indexOf("api/") !== 0 || /[\\\r\n#]/.test(caminho) || caminho.indexOf("..") !== -1) {
            return JSON.stringify({ erro: "Caminho ou método de solicitação inválido." });
        }
        return JSON.stringify({
            url: this._origem + caminho,
            metodo: metodo,
            autorizacao: this._sessao.autorizacao(),
            limiteTempo: 90000
        });
    }

    // Usa a mensagem devolvida pela API ou apresenta o status HTTP como referência.
    erroHttp(status, corpo) {
        const padrao = "Não foi possível concluir a operação (HTTP " + status + ").";
        try {
            const resposta = JSON.parse(corpo);
            return resposta && resposta.mensagem != null ? String(resposta.mensagem) : padrao;
        } catch (erro) { return padrao; }
    }

    // Distingue o tempo de espera esgotado das demais falhas de conexão.
    erroConexao(tempoEsgotado) {
        return tempoEsgotado
            ? "O servidor demorou para responder. Tente novamente."
            : "Não foi possível conectar ao servidor. Confira sua internet e a disponibilidade da API.";
    }
}

// Apresenta o XP confirmado pela API; não concede pontos nem replica a regra de premiação.
class ProgressoXp {
    // Guarda os valores de progresso recebidos para montar o resumo do aluno.
    constructor(painel) { this._painel = painel; }

    // Exige os indicadores do painel e ajusta o percentual à escala de exibição.
    resumo() {
        const painel = this._painel;
        if (!painel || typeof painel !== "object" || Array.isArray(painel)) {
            return JSON.stringify({ disponivel: false });
        }
        const obrigatorios = ["xpTotal", "nivel", "xpProximoNivel", "xpParaProximoNivel", "progressoXp", "cursosConcluidos"];
        const disponivel = obrigatorios.every(function (campo) {
            return typeof painel[campo] === "number" && isFinite(painel[campo]) && painel[campo] >= 0;
        }) && painel.nivel >= 1 && painel.xpProximoNivel > painel.xpTotal;
        if (!disponivel) return JSON.stringify({ disponivel: false });
        return JSON.stringify({
            disponivel: true,
            nivel: Math.floor(painel.nivel),
            xpTotal: Math.floor(painel.xpTotal),
            xpProximoNivel: Math.floor(painel.xpProximoNivel),
            xpParaProximoNivel: Math.floor(painel.xpParaProximoNivel),
            progresso: Math.max(0, Math.min(100, painel.progressoXp)),
            cursosConcluidos: Math.floor(painel.cursosConcluidos)
        });
    }
}

// Compartilha a sessão entre a ponte nativa e o cliente da API.
const sessao = new Sessao();
const validacao = new Validacao();
const cliente = new ClienteApi(sessao);

// A ponte expõe operações nomeadas e recebe apenas valores primitivos do Android.
const techLearn = {
    iniciarSessao: sessao.iniciar.bind(sessao),
    atualizarUsuario: sessao.atualizar.bind(sessao),
    dadosUsuario: sessao.dados.bind(sessao),
    perfil: sessao.perfil.bind(sessao),
    sessaoAtiva: sessao.ativa.bind(sessao),
    limparSessao: sessao.limpar.bind(sessao),
    validarCondicao: validacao.exigir.bind(validacao),
    validarNome: validacao.nome.bind(validacao),
    validarEmail: validacao.email.bind(validacao),
    validarSenha: validacao.senha.bind(validacao),
    validarTelefone: validacao.telefone.bind(validacao),
    validarGenero: validacao.genero.bind(validacao),
    validarAceite: validacao.aceite.bind(validacao),
    requisicao: cliente.requisicao.bind(cliente),
    erroHttp: cliente.erroHttp.bind(cliente),
    erroConexao: cliente.erroConexao.bind(cliente),
    resumirXp: function (dados) { return new ProgressoXp(JSON.parse(dados)).resumo(); }
};
