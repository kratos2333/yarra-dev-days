@import dev.yarradevdays.security.CurrentRequest
@import gg.jte.Content
@param String title
@param String active = ""
@param Content content
!{var user = CurrentRequest.user();}
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
    <link rel="icon" type="image/svg+xml" href="/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Fraunces:opsz,wght@9..144,560;9..144,680&family=Figtree:wght@400;560;700&display=swap">
    <link rel="stylesheet" href="/css/yarra.css">
    !{var csrf = CurrentRequest.csrf();}
    @if(csrf != null)
        <meta name="_csrf" content="${csrf.getToken()}">
        <meta name="_csrf_header" content="${csrf.getHeaderName()}">
    @endif
</head>
<body>
<header class="site-header">
    <div class="wrap header-row">
        <a class="brand" href="/" aria-label="Yarra Dev Days home">
            <img src="/images/brand/mark.svg" width="36" height="36" alt="">
            <span>Yarra Dev Days</span>
        </a>
        <nav class="nav" aria-label="Main">
            <a href="/schedule" aria-current="${active.equals("schedule") ? "page" : null}">Schedule</a>
            <a href="/speakers" aria-current="${active.equals("speakers") ? "page" : null}">Speakers</a>
            <a href="/cfp" aria-current="${active.equals("cfp") ? "page" : null}">Call for papers</a>
            @if(CurrentRequest.hasRole("ORGANIZER"))
                <a href="/organizer" aria-current="${active.equals("organizer") ? "page" : null}">Dashboard</a>
            @endif
            @if(user != null && user.speaker())
                <a href="/my/submissions" aria-current="${active.equals("mine") ? "page" : null}">My talks</a>
            @endif
            @if(user == null)
                <a href="/login">Log in</a>
                <a class="btn btn-small" href="/tickets">Tickets</a>
            @else
                <span class="who">
                    <span class="avatar" aria-hidden="true">@if(user.avatarUrl() != null)<img src="${user.avatarUrl()}" alt="">@else${user.initials()}@endif</span>
                    ${user.name()}
                </span>
                <form method="post" action="/logout">
                    @template.tags.csrf()
                    <button class="btn btn-small btn-quiet" type="submit">Log out</button>
                </form>
            @endif
        </nav>
    </div>
</header>
${content}
<footer class="site-footer">
    <div class="wrap footer-row">
        <span>Yarra Dev Days 2027 · Flinders Wharf Hall, Melbourne</span>
        <span>
            <a href="/code-of-conduct">Code of conduct</a>
            <a href="/sponsorship">Sponsors</a>
            <a href="/contact">Contact</a>
            <a href="/features">How this app is built</a>
        </span>
    </div>
</footer>
@template.tags.ask()
</body>
</html>
