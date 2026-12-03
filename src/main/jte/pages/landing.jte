@import dev.yarradevdays.home.LandingPage
@param LandingPage page
!{var conference = page.conference();}
@template.layout.page(title = conference.name(), active = "home", content = @`
<main>
    <section class="hero wrap">
        <div>
            <p class="kicker">Melbourne · ${page.dates()}, 2027</p>
            <h1>Yarra Dev Days</h1>
            <p class="lede">Three days on the river for people who build with Spring and Java. Workshops on Tuesday, talks on Wednesday and Thursday, at Flinders Wharf Hall.</p>
            <div class="actions">
                <a class="btn" href="/schedule">See the schedule</a>
                <a class="btn btn-quiet" href="/cfp">Submit a talk</a>
            </div>
            <p class="pill pill-${page.cfp().style()}">${page.cfp().text()}</p>
        </div>
        <river-card class="record-card">
            <pre class="record"><span class="c">// yarradevdays.dev</span>
<span class="k">public record</span> <span class="t">YarraDevDays</span>(
  String city,
  LocalDate from,
  LocalDate to,
  Cfp cfp
) {}

<span class="k">var</span> event = <span class="k">new</span> YarraDevDays(
  <span class="s">"${conference.city()}"</span>,
  <span class="s">${conference.startsOn().toString()}</span>,
  <span class="s">${conference.endsOn().toString()}</span>,
  <span class="ok">Cfp.${page.cfp().cfp().name()}</span>
);</pre>
        </river-card>
    </section>
    <section class="wrap tracks">
        @for(var summary : page.tracks())
            <article>
                <h2>${summary.track().label()}</h2>
                <p>${summary.track().blurb()}</p>
                <p class="meta">${summary.sessions()} sessions</p>
            </article>
        @endfor
    </section>
    <section class="wrap">
        <div class="section-head">
            <h2>Featured speakers</h2>
            <a href="/speakers">All ${page.speakerCount()} speakers</a>
        </div>
        <div class="people">
            @for(var card : page.featured())
                @template.tags.speakerCard(card = card)
            @endfor
        </div>
    </section>
    <section class="wrap sponsors">
        <h2>With support from</h2>
        <div class="sponsor-row">
            <img src="/images/sponsors/paperbark.svg" alt="Paperbark Cloud">
            <img src="/images/sponsors/merri.svg" alt="Merri Systems">
            <img src="/images/sponsors/cobalt-tram.svg" alt="Cobalt Tram">
            <img src="/images/sponsors/nightjar.svg" alt="Nightjar Analytics">
            <img src="/images/sponsors/saltpan.svg" alt="Saltpan Hosting">
            <img src="/images/sponsors/wattleforge.svg" alt="Wattleforge">
        </div>
    </section>
</main>
<script src="/js/river-card.js" defer></script>
`)
