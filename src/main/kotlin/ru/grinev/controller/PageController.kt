package ru.grinev.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class PageController {

    @GetMapping("/")
    fun index(): String = "redirect:/chat"

    @GetMapping("/chat")
    fun chat(): String = "chat"
}
