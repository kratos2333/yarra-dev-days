<aside class="desk" data-desk>
    <button class="desk-toggle" type="button" data-desk-open>Ask the Desk</button>
    <form class="desk-panel" data-desk-panel hidden>
        <header>
            <strong>Ask the Desk</strong>
            <button type="button" data-desk-close aria-label="Close">Close</button>
        </header>
        <p class="desk-note">Questions about the schedule, speakers, and the call for papers. Five an hour.</p>
        <div class="desk-log" data-desk-log></div>
        <label class="sr" for="desk-q">Your question</label>
        <textarea id="desk-q" name="question" maxlength="500" required placeholder="When is the opening keynote?"></textarea>
        <div class="desk-actions">
            <button class="btn" type="submit">Ask</button>
            <button class="btn btn-quiet" type="button" data-desk-reset>New chat</button>
        </div>
    </form>
</aside>
<script src="/js/desk.js" defer></script>
