@import dev.yarradevdays.schedule.ScheduleView
@import dev.yarradevdays.schedule.ScheduleView.Pause
@import dev.yarradevdays.schedule.ScheduleView.Plenary
@import dev.yarradevdays.schedule.ScheduleView.Slot
@param ScheduleView schedule
@template.layout.page(title = "Schedule", active = "schedule", content = @`
<main class="wrap">
    <p class="kicker">${schedule.zoneName()}</p>
    <h1>Schedule</h1>
    <div class="day-tabs">
        @for(var day : schedule.days())
            <a class="${day.date().equals(schedule.day()) ? "on" : ""}" href="${schedule.link(day.date(), schedule.track(), schedule.format())}">
                <strong>${day.shortLabel()}</strong>
                <span>${day.caption()}</span>
            </a>
        @endfor
    </div>
    <div class="filters">
        <a class="${schedule.track() == null ? "on" : ""}" href="${schedule.link(schedule.day(), null, schedule.format())}">All tracks</a>
        @for(var track : dev.yarradevdays.submission.Track.values())
            <a class="${track == schedule.track() ? "on" : ""}" href="${schedule.link(schedule.day(), track, schedule.format())}">${track.label()}</a>
        @endfor
        @for(var format : schedule.formats())
            <a class="${format == schedule.format() ? "on" : ""}" href="${schedule.link(schedule.day(), schedule.track(), format)}">${format.label()}</a>
        @endfor
    </div>
    <div class="grid" style="--rooms: ${schedule.rooms().size()}">
        <div class="grid-head"></div>
        @for(var room : schedule.rooms())
            <div class="grid-head">${room.name()}<span>${room.seats() == 0 ? "" : room.seatsLabel()}</span></div>
        @endfor
        @for(var row : schedule.rows())
            @if(row instanceof Pause)
                !{var pause = (Pause) row;}
                <div class="when">${pause.startsAt()}</div>
                <div class="pause" style="grid-column: span ${schedule.rooms().size()}">${pause.label()}</div>
            @elseif(row instanceof Plenary)
                !{var plenary = (Plenary) row;}
                <div class="when">${plenary.startsAt()}<span>${plenary.endsAt()}</span></div>
                <div class="plenary" style="grid-column: span ${schedule.rooms().size()}">
                    @template.tags.sessionCell(card = plenary.card())
                </div>
            @else
                !{var slot = (Slot) row;}
                <div class="when">${slot.startsAt()}<span>${slot.endsAt()}</span></div>
                @for(var cell : slot.cells())
                    <div>
                        @if(cell != null)
                            @template.tags.sessionCell(card = cell)
                        @endif
                    </div>
                @endfor
            @endif
        @endfor
    </div>
    @if(!schedule.hasSessions())
        <p>Nothing matches those filters.</p>
    @endif
</main>
`)
