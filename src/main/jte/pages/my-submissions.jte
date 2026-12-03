@import dev.yarradevdays.conference.Conference
@import dev.yarradevdays.speaker.Speaker
@import dev.yarradevdays.submission.Submission
@param Conference conference
@param Speaker me
@param java.util.List<Submission> submissions
@param String submitted = ""
@template.layout.page(title = "My submissions", active = "mine", content = @`
<main class="wrap narrow">
    <h1>My submissions</h1>
    <p class="lede">${me.name()} · ${conference.name()}</p>
    @if(submitted != null && !submitted.isBlank())
        <p class="alert">Submitted: ${submitted}</p>
    @endif
    @if(submissions.isEmpty())
        <p>No talks yet. <a href="/cfp">Submit one</a>.</p>
    @else
        <ul class="plain">
            @for(var talk : submissions)
                <li>
                    <strong>${talk.title()}</strong>
                    <span class="chip">${talk.status().label()}</span>
                    <span>${talk.format().label()} · ${talk.track().label()} · ${talk.level().label()}</span>
                </li>
            @endfor
        </ul>
    @endif
</main>
`)
