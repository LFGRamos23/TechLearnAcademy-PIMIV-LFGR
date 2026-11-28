# TechLearn Academy — PIM IV

**Documentação vigente (inspeção de 08/11/2026):** [Estado atual e rastreabilidade](Documentacao/estado-atual-20261108.md). O [roteiro de apresentação](Documentacao/roteiro-banca.md) e o PIM em Word devem ser conferidos com essa fotografia do código. Guias de outubro identificados como históricos não descrevem os aplicativos entregues.

Plataforma acadêmica de cursos com quatro perfis: Aluno, Mentor, Gestor e Administrador. O site e a API estão hospedados no Azure; a API grava os dados no Azure SQL Database.

**Site:** https://techlearn-proj-pim-hyayf7cehyd3edfq.westus3-01.azurewebsites.net/

## Como as partes se conectam

```text
Navegador, Android ou desktop
        ↓ HTTPS / JSON
API em C# (.NET 10) no Azure App Service
        ↓ SQL
Azure SQL Database
```

O site usa HTML, CSS e JavaScript sem framework. O desktop do Administrador usa Windows Forms e chama a mesma API. Uma alteração feita no desktop aparece no site porque ambos usam o mesmo banco por meio da API.

## Onde está cada parte

| Pasta | Conteúdo |
| --- | --- |
| `TechLearnAcademy.Api/` | Controladores, regras, modelos e acesso ao SQL. É o projeto publicado no Azure. |
| `TechLearnAcademy.Web/wwwroot/` | Páginas HTML, CSS e JavaScript do site. A API inclui esses arquivos ao publicar. |
| `Banco/` | Scripts SQL para criar ou atualizar a estrutura. |
| `Conteudos/` | Catálogo e manifesto dos materiais dos cursos. |
| `output/pdf/cursos/` | PDFs organizados por curso, usados como materiais. |
| [`TechLearnAcademy.AndroidJsNative/`](TechLearnAcademy.AndroidJsNative/) | APK 1.2, projeto Android Studio, fontes comentados em Java e JavaScript e guia de leitura. |
| `TechLearnAcademy.Desktop.Recuperado/` | Código C# reconstruído do executável desktop nativo entregue. |
| `TechLearnAcademy.UnitTests/`, `TechLearnAcademy.Tests/` e `Testes/` | Teste unitário xUnit e verificações do projeto. |
| `Diagramas/` e `Documentacao/` | Diagramas UML, relatório e guias. |

Para consultar no GitHub: [código da API](TechLearnAcademy.Api/), [páginas do site](TechLearnAcademy.Web/wwwroot/), [código do desktop](TechLearnAcademy.Desktop.Recuperado/), [código e APK Android](TechLearnAcademy.AndroidJsNative/), [scripts do banco](Banco/), [diagramas editáveis no Astah](Diagramas/TechLearnAcademy-Diagramas-simples.asta), [imagens dos diagramas](Diagramas/Imagens/) e [PDFs dos cursos](output/pdf/cursos/). Esses arquivos estão versionados no ramo `main`.

O protótipo antigo `TechLearnAcademy.Desktop/` foi retirado da árvore atual do Git; seus arquivos permanecem no PC e no histórico. `TechLearnAcademy.Mobile/` também é um protótipo antigo com WebView e não corresponde ao aplicativo Android nativo distribuído. O projeto Android nativo e o APK 1.2 estão na [pasta do aplicativo Android](TechLearnAcademy.AndroidJsNative/). O código do desktop recuperado compila, mas não preserva os comentários nem a formatação originais.

## Diagramas UML

Abra [Diagramas/TechLearnAcademy-Diagramas-simples.asta](Diagramas/TechLearnAcademy-Diagramas-simples.asta) no Astah para editar ou apresentar os diagramas de casos de uso, classes, sequência e atividade. Para visualizar sem Astah, veja as [imagens exportadas](Diagramas/Imagens/) e o [guia dos diagramas](Diagramas/LEIA-ME-diagramas-simples.md). A modelagem do banco está em [Diagramas/BancoDados/](Diagramas/BancoDados/), com MER conceitual, modelo lógico, modelo físico, arquivo Draw.io e exportações SVG. As versões anteriores continuam no histórico do Git e no PC.

## Executar localmente

1. Instale o SDK .NET 10, Visual Studio com ASP.NET e desenvolvimento para desktop com .NET, e SQL Server LocalDB ou SQL Server.
2. No SSMS, conectado a uma instância **sem** o banco `TechLearnAcademy_PIMIV`, execute `Banco/Instalar-banco-do-site.sql` uma vez. Para atualizar um banco existente, leia antes `Documentacao/banco.md`.
3. Copie `TechLearnAcademy.Api/appsettings.Development.example.json` para `TechLearnAcademy.Api/appsettings.Development.json` e ajuste somente a conexão local. Esse arquivo pessoal é ignorado pelo Git.
4. Abra `TechLearnAcademy.slnx` no Visual Studio e execute `TechLearnAcademy.Api`. O perfil local usa `https://localhost:7291/`.
5. Para abrir o desktop nativo, execute o projeto `TechLearnAcademy.Desktop.Recuperado`. Ele já aponta para a API publicada no Azure por `servidor.txt`.

Nesta cópia do PC, a API local já está configurada para usar a base importada do Azure em 07/11/2026. Não é preciso executar novamente o instalador SQL para usar essa cópia. Veja [o estado da sincronização](Documentacao/sincronizacao-azure-20261107.md).

O banco do Azure e as credenciais de e-mail ficam nas configurações do serviço, **fora do Git**. Um clone do repositório não copia as contas e registros reais; os scripts criam a estrutura do banco.

Os arquivos publicados do site e a DLL da API foram conferidos com a cópia do Azure em 07/11/2026. A DLL publicada corresponde ao commit `e5b69e0`; o código local tem apenas uma correção posterior de texto no comando de criar administrador. Os detalhes estão no [registro da sincronização](Documentacao/sincronizacao-azure-20261107.md).

## Para apresentar ao professor

- **Git:** guarda versões do código. Cada commit registra uma parte coerente: estrutura, API, site, banco, aplicativos ou documentação.
- **GitHub:** hospeda este repositório privado para revisão e colaboração.
- **Azure:** executa o site e a API; o Azure SQL guarda os dados. Enviar um commit ao GitHub **não publica automaticamente** uma nova versão no Azure neste projeto.
- **Fluxo de cadastro:** a tela envia dados à API, a API valida e grava no SQL, e depois responde à tela.

Veja também [arquitetura e POO](Documentacao/orientacao-a-objetos.md), [banco](Documentacao/banco.md), [API atual](TechLearnAcademy.Api/API-LEIA-ME.md), [site atual](TechLearnAcademy.Web/README-Web.md), [requisitos históricos](Documentacao/requisitos.md) e [aplicativos](APLICATIVOS-LEIA-ME.md).

O PDF em `Documentacao/TechLearnAcademy-PIMIV.pdf` foi atualizado em 08/11/2026 com o teste unitário e a modelagem completa do banco. Para a entrega, mantenha o Word principal e o PDF sincronizados e confira todas as páginas da exportação final. O [APK 1.2 da entrega acadêmica](TechLearnAcademy.AndroidJsNative/TechLearnAcademy-Android-JavaScript-Nativo-1.2.apk?raw=true) está versionado junto aos fontes Android.

Para explicar os commits e o fluxo de trabalho, leia [Git e GitHub para a banca](Documentacao/git-e-github-para-banca.md).
