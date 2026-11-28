package br.com.techlearn.academy;

import android.text.InputType;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import org.json.JSONObject;

/** Reúne os campos pessoais usados nos dois tipos de cadastro. */
final class CamposCadastro {
    private final EditText telefone;
    private final Spinner genero;
    private final EditText outro;
    private final TextView rotuloOutro;

    /** Cria os campos opcionais e vincula a descrição à opção Outro. */
    CamposCadastro(TelaBase tela) {
        telefone =
                tela.campo(tela.corpo, "Telefone com DDD (opcional)", InputType.TYPE_CLASS_PHONE);
        genero =
                tela.opcoes(
                        tela.corpo,
                        "Gênero (opcional)",
                        new String[] {"Não informar", "Masculino", "Feminino", "Outro"});
        rotuloOutro = tela.texto(tela.corpo, "Descrição de Outro (opcional)", 15, true);
        outro = new EditText(tela);
        outro.setId(View.generateViewId());
        outro.setInputType(InputType.TYPE_CLASS_TEXT);
        outro.setMinHeight(tela.dp(48));
        outro.setSaveEnabled(false);
        rotuloOutro.setLabelFor(outro.getId());
        tela.corpo.addView(outro);
        genero.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> pai, View item, int posicao, long id) {
                        mostrarOutro(posicao == 3);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> pai) {
                        mostrarOutro(false);
                    }
                });
        mostrarOutro(false);
    }

    /** Controla juntos a visibilidade do rótulo e a do campo de descrição. */
    private void mostrarOutro(boolean visivel) {
        rotuloOutro.setVisibility(visivel ? View.VISIBLE : View.GONE);
        outro.setVisibility(visivel ? View.VISIBLE : View.GONE);
    }

    /** Normaliza o telefone e inclui os valores opcionais no pedido à API. */
    void preencher(JSONObject dados) throws Exception {
        String numero = telefone.getText().toString().replaceAll("[\\s()\\-]", "");
        String escolha =
                genero.getSelectedItemPosition() == 0 ? "" : genero.getSelectedItem().toString();
        String descricao = outro.getText().toString().trim();
        // As regras são compartilhadas pelo JavaScript; a tela apenas coleta os valores.
        MotorJs.validar("validarTelefone", numero);
        MotorJs.validar("validarGenero", escolha, descricao);
        dados.put("telefone", numero);
        dados.put("sexo", escolha);
        dados.put("sexoOutro", escolha.equals("Outro") ? descricao : "");
    }

    /** Converte valores nulos do perfil em campos vazios na tela. */
    void carregar(JSONObject dados) {
        telefone.setText(dados.isNull("telefone") ? "" : dados.optString("telefone"));
        String escolha = dados.optString("sexo");
        int posicao =
                escolha.equals("Masculino")
                        ? 1
                        : escolha.equals("Feminino") ? 2 : escolha.equals("Outro") ? 3 : 0;
        genero.setSelection(posicao);
        outro.setText(dados.isNull("sexoOutro") ? "" : dados.optString("sexoOutro"));
        mostrarOutro(posicao == 3);
    }

    /** Redefine os campos opcionais após concluir um cadastro. */
    void limpar() {
        telefone.setText("");
        genero.setSelection(0);
        outro.setText("");
    }
}
