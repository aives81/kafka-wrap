package com.okara.kafkaui.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirige les routes Angular (SPA) vers index.html afin de supporter le rafraîchissement navigateur
 * tout en laissant passer /api/** et les fichiers statiques (.js, .css, .ico, etc.).
 */
@Controller
public class SpaForwardController {

    @GetMapping(value = {
            "/{path:^(?!api$)[^\\.]*}",
            "/{path:^(?!api$)[^\\.]*}/{subpath:[^\\.]*}"
    })
    public String forwardToAngular() {
        return "forward:/index.html";
    }
}
