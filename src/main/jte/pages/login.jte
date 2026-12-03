@param boolean failed = false
@template.layout.page(title = "Log in", active = "login", content = @`
<main class="wrap narrow">
    <h1>Log in</h1>
    <p class="lede">Demo accounts only. Password matches the username.</p>
    @if(failed)
        <p class="alert" role="alert">That username and password did not match.</p>
    @endif
    <form class="stack" method="post" action="/login">
        @template.tags.csrf()
        <label>Username <input name="username" autocomplete="username" required></label>
        <label>Password <input name="password" type="password" autocomplete="current-password" required></label>
        <button class="btn" type="submit">Log in</button>
    </form>
    <ul class="accounts">
        <li><code>nell</code> organizer. Lands on the dashboard. Can also submit talks and open tickets.</li>
        <li><code>harperq</code> speaker. Harper Quinn, linked by GitHub username.</li>
        <li><code>samira</code> attendee. Can open the tickets page. No payment.</li>
    </ul>
</main>
`)
