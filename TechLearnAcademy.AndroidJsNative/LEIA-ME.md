# TechLearn Academy JS Nativo — versão 1.2

Projeto Android Gradle com interface Java nativa e classes JavaScript executadas no Rhino. Não utiliza WebView. Abra esta pasta (que contém settings.gradle) no Android Studio.

## Requisitos

JDK 21, Android SDK Platform 36 e Build-Tools 36.0.0, Node.js acessível no PATH. O Gradle Wrapper e as dependências locais Rhino/TypeScript estão incluídos. O Android Studio cria local.properties para sua máquina. O aplicativo suporta Android 8/API 26 ou posterior, com alvo API 35.

## Compilação

Execute .\gradlew.bat :app:assembleDebug :app:testarMotorJs :app:lintDebug. Se Node não estiver no PATH, passe -PnodeExecutable=C:/caminho/node.exe. A variante debug usa identificador terminado em .revisao para desenvolvimento.

O release é versão 1.2-privacidade, código 3, identificador br.com.techlearn.academy.javascript.nativo. Para assinar no terminal, informe TECHLEARN_KEYSTORE, TECHLEARN_KEYSTORE_PASSWORD e TECHLEARN_KEY_ALIAS e execute :app:assembleRelease; ou use Generate Signed App Bundle / APK no Android Studio. Nenhuma chave privada acompanha os fontes. A entrega usa a mesma assinatura da versão JavaScript anterior.

## Documentos e cadastro

Termos e Política podem ser lidos no login, no cadastro e em Meu perfil. DocumentosActivity utiliza TextViews e rolagem nativos; o conteúdo está no asset documentos-institucionais.json e pode ser lido sem conexão.

A fonte única dos textos fica em ../TechLearnAcademy.Web/wwwroot/dados/documentos-institucionais.json. Na raiz do projeto completo, execute node scripts/gerar-documentos.cjs para gerar as duas páginas e o asset Android. A versão deve coincidir com DocumentosInstitucionais.Versao na API. Os testes de contrato verificam essa correspondência.

O cadastro pessoal só é enviado com a confirmação marcada. A versão dos documentos acompanha o pedido e a API repete a validação. Na criação de conta institucional, a concordância registrada pertence à pessoa que opera o cadastro, sem presumir aceite de quem recebe a conta.

Telefone, gênero e descrição de Outro são opcionais. Valores preenchidos continuam validados. Em Meu perfil, limpar um campo permite solicitar sua remoção; a API preserva campos que clientes antigos omitirem no pedido.

As classes JavaScript Sessao, Validacao, ClienteApi e ProgressoXp mantêm a lógica compartilhada. As telas, documentos, rede e exportação de PDFs usam a camada Android nativa. O XP continua vindo exclusivamente da API.

## Validação

Foram mantidos testes do motor Rhino e análise Android Lint. Não houve teste em aparelho físico, conforme a preferência do usuário. A publicação desta versão deve acompanhar a API atualizada e a migração Banco/10-privacidade-termos-e-dados-opcionais.sql.

Os marcadores institucionais dos documentos devem ser preenchidos pelos responsáveis. O conteúdo é uma adequação básica acadêmica, não consultoria jurídica definitiva.
