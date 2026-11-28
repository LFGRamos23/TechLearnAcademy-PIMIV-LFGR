const fs = require("node:fs");
// Recebe do Gradle os caminhos do compilador, do fonte e do arquivo gerado.
const [compiler, source, output] = process.argv.slice(2);
const ts = require(compiler);
// Converte as classes modernas em JavaScript ES5 para o motor Rhino.
const result = ts.transpileModule(fs.readFileSync(source, "utf8"), {
    fileName: source,
    compilerOptions: { allowJs: true, module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES5 },
    reportDiagnostics: true
});
// Interrompe a compilação antes de gravar a saída se houver erro no JavaScript.
const errors = result.diagnostics.filter(diagnostic => diagnostic.category === ts.DiagnosticCategory.Error);
if (errors.length) throw new Error(errors.map(error => ts.flattenDiagnosticMessageText(error.messageText, "\n")).join("\n"));
fs.writeFileSync(output, result.outputText, "utf8");
