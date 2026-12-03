@import dev.yarradevdays.schedule.Lineup.SpeakerCard
@param SpeakerCard card
<a class="person" href="/speakers/${card.speaker().id()}">
    @template.tags.avatar(speaker = card.speaker())
    <span class="person-name">${card.speaker().name()}</span>
    <span class="person-role">${card.speaker().headline()}</span>
    <span class="chip chip-${card.track().css()}">${card.track().label()}</span>
</a>
