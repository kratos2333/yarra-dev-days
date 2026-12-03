@import dev.yarradevdays.schedule.Talks.TalkDetail
@param TalkDetail talk
!{var submission = talk.submission();}
@template.layout.page(title = submission.title(), content = @`
<main class="wrap narrow">
    <p class="kicker">${submission.track().label()} · ${submission.format().label()} · ${submission.level().label()}</p>
    <h1>${submission.title()}</h1>
    <p class="meta">${talk.day()} · ${talk.time()} · ${talk.room()}${talk.seats() == null ? "" : " · " + talk.seats()}</p>
    <p class="speakers">
        @for(var speaker : talk.speakers())
            <a href="/speakers/${speaker.id()}">${speaker.name()}</a>
        @endfor
    </p>
    <p>${submission.description()}</p>
    @if(!talk.alsoNow().isEmpty())
        <h2>At the same time</h2>
        <ul class="plain">
            @for(var other : talk.alsoNow())
                <li><a href="/talks/${other.id()}">${other.title()}</a> <span>${other.speaker()} · ${other.room()}</span></li>
            @endfor
        </ul>
    @endif
</main>
`)
