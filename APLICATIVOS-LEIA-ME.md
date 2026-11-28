# Aplicativos da TechLearn Academy

Os aplicativos instalados usam a API publicada no Azure. Eles enviam pedidos por HTTPS e recebem JSON. A API confere o usuário e acessa o Azure SQL; os aplicativos não se conectam diretamente ao banco.

## Desktop do Administrador

- **Distribuição:** [página de aplicativos](https://techlearn-proj-pim-hyayf7cehyd3edfq.westus3-01.azurewebsites.net/aplicativos.html), versão 1.0.2 para Windows de 64 bits.
- **Tecnologia:** C# e Windows Forms, com telas nativas.
- **Funções:** entrar como Administrador, consultar e editar usuários, cadastrar Mentor ou Gestor, atender chamados e consultar o painel.
- **Código disponível:** `TechLearnAcademy.Desktop.Recuperado/`. Foi reconstruído do executável entregue e compilou com zero erros e avisos. Leia o `LEIA-ME.md` da pasta antes de estudar o código.
- **Configuração:** `servidor.txt` contém a raiz HTTPS da API. Internet e API disponíveis são necessários.

O ZIP publicado no Azure contém o executável, `servidor.txt` e um manual, mas não contém os arquivos-fonte originais. O protótipo antigo com WebView2 foi retirado da árvore atual do Git para deixar apenas o código desktop nativo em destaque; ele continua no PC e no histórico do repositório.

## Aplicativo Android

- **APK da entrega:** [TechLearn Academy Android 1.2](TechLearnAcademy.AndroidJsNative/TechLearnAcademy-Android-JavaScript-Nativo-1.2.apk?raw=true).
- **Código comentado:** [guia e projeto Android Studio](TechLearnAcademy.AndroidJsNative/).
- **Tecnologia:** telas nativas em Java e lógica em JavaScript executada pelo Rhino. Os dados são consultados pela API REST.
- **Ambiente:** Android 8 (API 26) ou superior. Para recompilar, siga as [instruções do pacote](TechLearnAcademy.AndroidJsNative/LEIA-ME.md).

A pasta `TechLearnAcademy.Mobile/` guarda o protótipo em .NET MAUI. O código usado para estudar a variante JS Nativo está em `TechLearnAcademy.AndroidJsNative/`.

## Explicação curta para a banca

“O site, o desktop e o Android usam a mesma API no Azure. A API valida o login e as permissões e grava no Azure SQL. O desktop é feito com Windows Forms e permite ao Administrador gerenciar usuários e chamados. O protótipo desktop com WebView permanece apenas no histórico do Git e está fora da solução principal.”
