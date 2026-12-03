@import dev.yarradevdays.schedule.ScheduleView.Card
@param Card card
<a class="session chip-${card.track().css()}" href="/talks/${card.talkId()}">
    <span class="session-meta">${card.track().label()} · ${card.format().label()}</span>
    <strong>${card.title()}</strong>
    <span class="session-foot">${card.speaker()} · ${card.level().label()}</span>
</a>
