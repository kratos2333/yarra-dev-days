@param String username = ""
@template.layout.page(title = "Tickets", content = @`
<main class="wrap narrow">
    <h1>Tickets</h1>
    <p class="lede">Hello${username == null || username.isBlank() ? "" : " " + username}. Yarra Dev Days is a teaching conference. There is no venue charge and no checkout.</p>
    <p>If this were a real event at Flinders Wharf Hall, a ticket would get you the workshops, both talk days, and lunch on the river terrace. It does not. Use the schedule, the call for papers, and the dashboard to see Spring Boot 4 instead.</p>
    <p><a href="/features">See which Boot 4 features this page is sitting on</a></p>
</main>
`)
