package com.ttta.screens;

import com.ttta.core.AppContext;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;
import com.ttta.service.AuthService;

/**
 * Handles authentication flow for two players.
 */
public class AuthScreen implements Screen {

    private final AuthService authService = new AuthService();

    @Override
    public RenderLayer show(AppContext ctx) throws Exception {
        ctx.player1 = authService.authOnePlayer(ctx.db, "Authorization [Player 1]", "[Player 1] ");
        while (true) {
            ctx.player2 = authService.authOnePlayer(ctx.db, "Authorization [Player 2]", "[Player 2] ");

            if (ctx.player2.getLogin().equals(ctx.player1.getLogin())) {
                System.out.println("Another player has already logged into this account.");
                Thread.sleep(1500);
                continue;
            }
            break;
        }
        return RenderLayer.Game;
    }
}
