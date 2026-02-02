package com.ttta.core;

import java.util.Map;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;

/**
 * Screen loop controller.
 */
public class ScreenManager {
    private final Map<RenderLayer, Screen> screens;

    public ScreenManager(Map<RenderLayer, Screen> screens) {
        this.screens = screens;
    }

    public void run(RenderLayer start, AppContext ctx) throws Exception {
        RenderLayer current = start;
        while (current != RenderLayer.Exit) {
            current = screens.get(current).show(ctx);
        }
    }
}
