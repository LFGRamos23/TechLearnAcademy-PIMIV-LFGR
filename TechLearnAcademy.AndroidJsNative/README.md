# TechLearn Academy para Android

Esta pasta contém o APK 1.2, identificado no projeto Gradle como `1.2-privacidade`, e o projeto Android Studio com os fontes comentados. As telas são feitas em Java nativo. Parte da lógica é escrita em JavaScript e executada dentro do aplicativo pelo motor Rhino. O aplicativo envia requisições à API REST em C#, que consulta a base Azure SQL.

- [Baixar o APK 1.2](TechLearnAcademy-Android-JavaScript-Nativo-1.2.apk?raw=true)
- [Abrir todos os arquivos Java](app/src/main/java/br/com/techlearn/academy/)
- [Abrir o JavaScript do aplicativo](app/src/main/javascript/techlearn.js)
- [Abrir as instruções do Android Studio, compilação e testes](LEIA-ME.md)

## Por onde começar a ler

| Parte | Arquivo | O que procurar |
| --- | --- | --- |
| Login | [LoginActivity.java](app/src/main/java/br/com/techlearn/academy/LoginActivity.java) | `onCreate` monta a tela. `onClick` envia o login. `receber` inicia a sessão, consulta o perfil e encaminha para o painel. |
| Cadastro | [CadastroActivity.java](app/src/main/java/br/com/techlearn/academy/CadastroActivity.java) | `onClick` valida a confirmação dos termos e envia os dados para `api/usuarios/cadastro`. |
| Painéis por perfil | [PainelActivity.java](app/src/main/java/br/com/techlearn/academy/PainelActivity.java) | `receber` lê o perfil da resposta e monta os atalhos de Aluno, Mentor, Gestor ou Administrador. |
| Avaliações | [AvaliacaoActivity.java](app/src/main/java/br/com/techlearn/academy/AvaliacaoActivity.java) | Abre a avaliação, apresenta as questões e envia as respostas. |
| Chamados | [ChamadosActivity.java](app/src/main/java/br/com/techlearn/academy/ChamadosActivity.java) e [ConversaActivity.java](app/src/main/java/br/com/techlearn/academy/ConversaActivity.java) | Mostram a lista de chamados e o histórico de mensagens. |
| Chamadas à API | [TelaBase.java](app/src/main/java/br/com/techlearn/academy/TelaBase.java) e [Api.java](app/src/main/java/br/com/techlearn/academy/Api.java) | A tela chama `pedir`. A classe `Api` faz a comunicação HTTP e encaminha a resposta. |
| Sessão, validação e XP | [techlearn.js](app/src/main/javascript/techlearn.js) | As classes `Sessao`, `Validacao`, `ClienteApi` e `ProgressoXp` concentram essas regras no cliente. |
| Ligação entre Java e JavaScript | [MotorJs.java](app/src/main/java/br/com/techlearn/academy/MotorJs.java) | Carrega o JavaScript pelo Rhino e chama suas funções a partir do Java. |
| Testes do JavaScript | [TesteMotorJs.java](testes/TesteMotorJs.java) | Executa a lógica no Rhino e confere sessão, validação e preparação das requisições. |

## Exemplo de fluxo

1. O aluno toca em **Entrar**. `LoginActivity` lê os campos e solicita `POST api/usuarios/login`.
2. `TelaBase` e `Api` encaminham a requisição. Na resposta de sucesso, `LoginActivity` inicia a sessão e consulta `GET api/usuarios/perfil`.
3. `PainelActivity` mostra os atalhos definidos para o perfil retornado. As rotas protegidas também passam pela autorização na API.

O arquivo JavaScript editável é `app/src/main/javascript/techlearn.js`. O Gradle gera automaticamente a versão compatível com Rhino durante a compilação. `dependencias/` reúne as bibliotecas de terceiros usadas nesse processo.

O APK 1.2 está disponível nesta pasta para a entrega acadêmica. A publicação da versão 1.2 no site depende da API e da migração de privacidade correspondentes, conforme as [instruções do pacote](LEIA-ME.md).
