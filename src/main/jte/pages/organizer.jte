@import dev.yarradevdays.organizer.OrganizerDashboard
@param OrganizerDashboard dashboard
@param String decided = ""
@template.layout.page(title = "Organizer", active = "organizer", content = @`
<main class="wrap">
    <p class="kicker">${dashboard.cfp().text()}</p>
    <h1>${dashboard.conference().name()}</h1>
    @if(decided != null && !decided.isBlank())
        <p class="alert">${decided}</p>
    @endif
    <div class="counts">
        @for(var count : dashboard.counts())
            <article><strong>${count.count()}</strong><span>${count.label()}</span></article>
        @endfor
    </div>
    <h2>Needs a decision</h2>
    @if(dashboard.toDecide().isEmpty())
        <p>Nothing is waiting.</p>
    @else
        @for(var item : dashboard.toDecide())
            <article class="decision">
                <div>
                    <h3>${item.submission().title()}</h3>
                    <p>${item.speaker().name()} · ${item.submittedOn()} · ${item.submission().track().label()} · ${item.submission().format().label()}</p>
                    <p>${item.submission().description()}</p>
                </div>
                <form method="post" action="/organizer/submissions/${item.submission().id()}/accept">
                    @template.tags.csrf()
                    <button class="btn" type="submit">Accept</button>
                </form>
                <form method="post" action="/organizer/submissions/${item.submission().id()}/reject">
                    @template.tags.csrf()
                    <button class="btn btn-quiet" type="submit">Reject</button>
                </form>
            </article>
        @endfor
    @endif
</main>
`)
