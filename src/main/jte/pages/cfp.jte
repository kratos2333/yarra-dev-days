@import dev.yarradevdays.submission.CfpPage
@import dev.yarradevdays.submission.Level
@import dev.yarradevdays.submission.TalkForm
@import dev.yarradevdays.submission.Track
@param CfpPage page
!{var form = page.form();}
@template.layout.page(title = "Call for papers", active = "cfp", content = @`
<main class="wrap narrow">
    <p class="kicker">${page.badge().text()}</p>
    <h1>Submit a talk</h1>
    <p class="lede">Signed in as ${page.me().name()}. ${page.mySubmissions()} of ${page.maxSubmissions()} submissions used. The desk replies by ${page.replyBy()}.</p>
    @if(!page.problems().isEmpty())
        <div class="alert" role="alert">
            @for(var problem : page.problems())
                <p>${problem.summary()}</p>
            @endfor
        </div>
    @endif
    @if(!page.open())
        <p>The call for papers is not open right now. It closes ${page.closedAt()}.</p>
    @else
        <form class="stack" method="post" action="/cfp">
            @template.tags.csrf()
            <label>Title
                <input name="title" maxlength="${TalkForm.TITLE_MAX}" value="${form.title()}" required>
                <span>${form.titleLength()} / ${TalkForm.TITLE_MAX}</span>
            </label>
            <label>Description
                <textarea name="description" minlength="${TalkForm.DESCRIPTION_MIN}" maxlength="${TalkForm.DESCRIPTION_MAX}" rows="10" required>${form.description()}</textarea>
                <span>${form.descriptionLength()} / ${TalkForm.DESCRIPTION_MAX}. At least ${TalkForm.DESCRIPTION_MIN} characters. A one-line pitch is not enough.</span>
            </label>
            <label>Track
                <select name="track" required>
                    <option value="">Choose a track</option>
                    @for(var track : Track.values())
                        <option value="${track.name()}" selected="${track == form.track()}">${track.label()}</option>
                    @endfor
                </select>
            </label>
            <fieldset>
                <legend>Format</legend>
                @for(var option : page.formats())
                    <label class="choice">
                        <input type="radio" name="format" value="${option.format().name()}" checked="${option.format() == form.format()}">
                        <span><strong>${option.format().label()}</strong> ${option.blurb()}</span>
                    </label>
                @endfor
            </fieldset>
            <label>Level
                <select name="level" required>
                    <option value="">Who is this for?</option>
                    @for(var level : Level.values())
                        <option value="${level.name()}" selected="${level == form.level()}">${level.label()}</option>
                    @endfor
                </select>
            </label>
            <button class="btn" type="submit">Submit</button>
        </form>
    @endif
</main>
`)
