@import dev.yarradevdays.schedule.Lineup.SpeakerProfile
@param SpeakerProfile profile
!{var speaker = profile.speaker();}
@template.layout.page(title = speaker.name(), active = "speakers", content = @`
<main class="wrap narrow">
    <p class="kicker">${profile.conferenceName()}</p>
    <div class="profile-head">
        @template.tags.avatar(speaker = speaker)
        <div>
            <h1>${speaker.name()}</h1>
            <p>${speaker.headline()}</p>
        </div>
    </div>
    @if(speaker.bio() != null)
        <p class="lede">${speaker.bio()}</p>
    @endif
    <h2>On the schedule</h2>
    <ul class="plain">
        @for(var talk : profile.talks())
            <li>
                <a href="/talks/${talk.submission().id()}">${talk.submission().title()}</a>
                <span>${talk.day()} · ${talk.time()} · ${talk.room()}</span>
            </li>
        @endfor
    </ul>
</main>
`)
