package com.Kelompok4.wni.teavm;

import com.Kelompok4.wni.WNISimulatorGame;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplication;
import com.github.xpenatan.gdx.teavm.backends.web.WebApplicationConfiguration;

/**
 * Entry point untuk versi Web/HTML (TeaVM) WNI Simulator.
 */
public class TeaVMLauncher {

    public static void main(String[] args) {
        WebApplicationConfiguration config = new WebApplicationConfiguration("canvas");
        config.width = 0;
        config.height = 0;
        config.padHorizontal = 0;
        config.padVertical = 0;
        new WebApplication(new WNISimulatorGame(), config);
    }
}
