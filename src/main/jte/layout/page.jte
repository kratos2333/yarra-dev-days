@import gg.jte.Content
@param String title
@param String active = ""
@param Content content
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
    <link rel="icon" type="image/svg+xml" href="/favicon.svg">
    <link rel="stylesheet" href="/css/yarra.css">
</head>
<body>
<header class="site-header">
    <div class="wrap header-row">
        <a class="brand" href="/">Yarra Dev Days</a>
        <nav class="nav">
            <a href="/schedule">Schedule</a>
            <a href="/speakers">Speakers</a>
        </nav>
    </div>
</header>
${content}
<footer class="site-footer"><div class="wrap">Yarra Dev Days 2027 · Flinders Wharf Hall, Melbourne</div></footer>
</body>
</html>
