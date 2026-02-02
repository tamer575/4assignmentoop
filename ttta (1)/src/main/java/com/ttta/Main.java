package com.ttta;

import com.ttta.core.*;
import com.ttta.enums.RenderLayer;

/**
 * Application entry point. Wires the database, context, and screen flow.
 */
public class Main {
    public static void main(String[] args) throws Exception {
        DataBase db = new DataBase();
        AppContext ctx = new AppContext(db);
        ctx.setCategory(db.getDefaultCategory());

        ScreenFactory factory = new ScreenFactory();
        ScreenManager manager = new ScreenManager(factory.createScreens());

        manager.run(RenderLayer.Menu, ctx);

        db.close();
        Console.closeScanners();
    }
}
