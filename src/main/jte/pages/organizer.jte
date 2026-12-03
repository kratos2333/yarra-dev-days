@import dev.yarradevdays.github.SyncResult
@import dev.yarradevdays.organizer.OrganizerDashboard
@param OrganizerDashboard dashboard
@param SyncResult sync = null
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
    <h2>Refresh speaker profiles</h2>
    <p>The fake GitHub answers slowly and fails every 5th call. One-at-a-time waits on each profile. Virtual threads run up to 10 at once.</p>
    <div class="actions">
        <form method="post" action="/organizer/github/refresh">
            @template.tags.csrf()
            <input type="hidden" name="mode" value="ONE_AT_A_TIME">
            <button class="btn btn-quiet" type="submit">One at a time</button>
        </form>
        <form method="post" action="/organizer/github/refresh">
            @template.tags.csrf()
            <input type="hidden" name="mode" value="VIRTUAL_THREADS">
            <button class="btn" type="submit">Virtual threads</button>
        </form>
    </div>
    @if(sync != null)
        <p class="alert">${sync.mode().label()}: ${sync.speakers()} speakers, ${sync.updated()} updated, ${sync.retried()} retried, ${sync.failed()} failed, peak ${sync.peak()}, ${sync.tookLabel()}.</p>
    @endif
</main>
`)
