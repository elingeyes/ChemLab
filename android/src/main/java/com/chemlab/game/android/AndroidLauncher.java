package com.chemlab.game.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.chemlab.game.ChemLabGame;

/** Launches the Android application. */
public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();
        configuration.useImmersiveMode = true; // Recommended, but not required.
        // Sensores: solo se usa el acelerómetro (agitar e inclinar). Se apagan los demás para ahorrar batería.
        configuration.useAccelerometer = true;
        configuration.useGyroscope = false;
        configuration.useCompass = false;
        // El reconocedor de escritura a mano (ML Kit) solo existe en Android.
        initialize(new ChemLabGame(new ReconocedorTinta()), configuration);
    }
}