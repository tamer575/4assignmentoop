package com.ttta.core;

import java.util.Map;

import com.ttta.enums.RenderLayer;
import com.ttta.screens.AuthScreen;
import com.ttta.screens.GameScreen;
import com.ttta.screens.LeaderboardScreen;
import com.ttta.screens.ManagementScreen;
import com.ttta.screens.MenuScreen;
import com.ttta.screens.Base.Screen;

/**
 * Factory for screen instances.
 */
public class ScreenFactory {
    public Map<RenderLayer, Screen> createScreens() {
        return Map.of(
            RenderLayer.Menu, new MenuScreen(),
            RenderLayer.AuthMenu, new AuthScreen(),
            RenderLayer.Game, new GameScreen(),
            RenderLayer.Leaderboard, new LeaderboardScreen(),
            RenderLayer.Management, new ManagementScreen()
        );
    }
}
