@import dev.yarradevdays.speaker.Speaker
@param Speaker speaker
<span class="avatar" aria-hidden="true">
    @if(speaker.avatarUrl() != null)<img src="${speaker.avatarUrl()}" alt="">@else${speaker.initials()}@endif
</span>
