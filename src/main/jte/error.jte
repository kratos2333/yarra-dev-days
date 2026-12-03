@param Integer status = 500
@param String error = "Something went wrong"
!{var title = switch (status) {
    case 400 -> "That request didn't look right";
    case 403 -> "You don't have access to this page";
    case 404 -> "We can't find that page";
    default -> error;
};}
@template.layout.page(title = title, content = @`
<main class="wrap narrow">
    <p class="kicker">${status}</p>
    <h1>${title}</h1>
    <p><a href="/">Back to the conference</a></p>
</main>
`)
