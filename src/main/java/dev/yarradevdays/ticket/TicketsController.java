package dev.yarradevdays.ticket;

import dev.yarradevdays.security.CurrentRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** The conference is fictional, so this page does not take payment. */
@Controller
class TicketsController {

	@GetMapping("/tickets")
	String tickets(Model model) {
		model.addAttribute("username", CurrentRequest.username());
		return "pages/tickets";
	}

}
