package br.com.techlearn.academy;

import android.app.Application;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Inicializa o motor JavaScript antes de abrir as telas. */
public final class Aplicacao extends Application {
    /** Carrega o JavaScript do APK antes de iniciar a primeira tela. */
    @Override
    public void onCreate() {
        super.onCreate();
        try (InputStreamReader fonte =
                new InputStreamReader(getAssets().open("techlearn.js"), StandardCharsets.UTF_8)) {
            MotorJs.iniciar(fonte);
        } catch (Exception erro) {
            throw new IllegalStateException(
                    "Falha ao iniciar a lógica local da TechLearn Academy.", erro);
        }
    }
}
