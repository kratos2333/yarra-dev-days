@import dev.yarradevdays.schedule.Lineup.SpeakerCard
@param java.util.List<SpeakerCard> speakers
@template.layout.page(title = "Speakers", active = "speakers", content = @`
<main class="wrap">
    <h1>Speakers</h1>
    <p class="lede">Everyone on the public schedule. Talks still in review stay private.</p>
    <div class="people">
        @for(var card : speakers)
            @template.tags.speakerCard(card = card)
        @endfor
    </div>
</main>
`)
