package com.ttta.screens.Base;

import com.ttta.core.AppContext;
import com.ttta.enums.RenderLayer;


/**
 * Contract for UI screens.
 */
public interface Screen {
    RenderLayer show(AppContext ctx) throws Exception;
}
