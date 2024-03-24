<!--
   author: Abrorkhon Azimov
-->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Suchergebnisse</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
    <link rel="icon" type="image/png" href="assets/favicon.png">
    <style>
        .search-results-container {
            padding: 2rem 0 2rem 20rem;
            gap: 2rem;
            display: flex;
            flex-direction: column;
            background: #fff;
        }

        h2 {
            margin-bottom: 1.5rem;
        }

        h3 {
            margin-bottom: 1rem;
        }

        .speech-entry {
            background-color: #f9f9f9;
            padding: 15px;
            margin-bottom: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.05);
        }

        .speaker-entry {
            display: flex;
            align-items: center;
            background-color: #fff;
            border: 1px solid #ddd;
            margin-bottom: 20px;
            padding: 15px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }

        .speaker-image img {
            max-width: 100px;
            height: auto;
            border-radius: 50%;
        }

        .speaker-info {
            margin-left: 20px;
        }

        .highlight {
            background-color: yellow;
            font-weight: bold;
        }

        #load-more-button {
            display: block;
            width: 200px;
            margin: 20px auto;
            padding: 10px;
            background-color: #0044cc;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }

        #load-more-button:hover {
            background-color: #003399;
        }

    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">

<div class="search-results-container" id="search-results-container">
</div>

<script>
    let currentSpeechIndex = 0;
    const speechesPerPage = 10;
    let searchTerm = new URLSearchParams(window.location.search).get('search');
    document.title = searchTerm ? 'Suchergebnisse für: ' + searchTerm : document.title;

    function highlightSearchTerm(text, searchTerm) {
        const regex = new RegExp('(' + searchTerm + ')', 'gi');
        return text.replace(regex, '<span class="highlight">$1</span>');
    }

    function loadSpeakers(data, append=false) {
        let contentHtml = '';
        if (!append) {
            contentHtml += '<div id="speaker-results"><h3>Speakers</h3>';
        }
        data.abgeordnete.forEach(function(speaker) {
            contentHtml += '<div class="speaker-entry">';
            if (speaker.imageUrl) {
                contentHtml += '<div class="speaker-image"><img src="' + speaker.imageUrl + '" alt="Bild von ' + speaker.name + ' ' + speaker.firstName + '"></div>';
            }
            contentHtml += '<div class="speaker-info">';
            contentHtml += '<h4>' + (speaker.title ? speaker.title + ' ' : '') + speaker.name + ' ' + speaker.firstName + '</h4>';
            contentHtml += '<p>Partei: ' + speaker.partei + '</p>';
            contentHtml += '<p>Geburtsdatum: ' + (speaker.geburtsdatum ? new Date(speaker.geburtsdatum).toLocaleDateString() : 'Keine Angabe') + '</p>';
            contentHtml += '<p>Geburtsort: ' + (speaker.geburtsort || 'Keine Angabe') + '</p>';
            contentHtml += '<p>Sterbedatum: ' + (speaker.sterbedatum ? new Date(speaker.sterbedatum).toLocaleDateString() : 'Keine Angabe') + '</p>';
            contentHtml += '<p>Geschlecht: ' + (speaker.geschlecht || 'Keine Angabe') + '</p>';
            contentHtml += '<p>Beruf: ' + (speaker.beruf || 'Keine Angabe') + '</p>';
            contentHtml += '<p>Akademischer Titel: ' + (speaker.akademischertitel || 'Keine Angabe') + '</p>';
            contentHtml += '<p>Religion: ' + (speaker.religion || 'Keine Angabe') + '</p>';
            contentHtml += '<p>Vita: ' + (speaker.vita || 'Keine Angabe') + '</p>';
            if (speaker.fraktionen && speaker.fraktionen.length > 0) {
                contentHtml += '<p>Fraktionen:</p><ul>';
                speaker.fraktionen.forEach(function(fraktion) {
                    contentHtml += '<li>' + fraktion.name + '</li>';
                });
                contentHtml += '</ul>';
            }
            contentHtml += '</div></div>';
        });
        if (!append) {
            contentHtml += '</div>'; // End of speaker-results
        }
        return contentHtml;
    }


    function loadSpeeches(data, append = false) {
        let contentHtml = append ? '' : '<div id="speech-results"><h3>Speeches</h3>';
        const endIndex = Math.min(currentSpeechIndex + speechesPerPage, data.speeches.length);
        for (let i = currentSpeechIndex; i < endIndex; i++) {
            const speech = data.speeches[i];
            const highlightedText = highlightSearchTerm(speech.Text, searchTerm);
            contentHtml += '<div class="speech-entry">';
            contentHtml += '<h4>' + (speech.ID || 'Unbekannte ID') + '</h4>';
            contentHtml += '<p>' + highlightedText + '</p>';
            contentHtml += '</div>';
        }
        currentSpeechIndex += speechesPerPage;

        if (currentSpeechIndex < data.speeches.length && !append) {
            contentHtml += '<button id="load-more-button" onclick="loadMoreSpeeches()">Mehr laden</button>';
        }
        if (!append) {
            contentHtml += '</div>'; // End of speech-results
        }
        return contentHtml;
    }

    function loadMoreSpeeches() {
        fetch('/searchGeneric?search=' + encodeURIComponent(searchTerm) + '&start=' + currentSpeechIndex)
            .then(function(response) { return response.json(); })
            .then(function(data) {
                const loadMoreButton = document.getElementById("load-more-button");
                if (loadMoreButton) {
                    loadMoreButton.remove();
                }

                const speechesContent = loadSpeeches(data, true);
                const speechesContainer = document.getElementById("speech-results");
                speechesContainer.insertAdjacentHTML('beforeend', speechesContent);

                if (currentSpeechIndex < data.speeches.length) {
                    speechesContainer.insertAdjacentHTML('beforeend', '<button id="load-more-button" onclick="loadMoreSpeeches()">Mehr laden</button>');
                }
            })
            .catch(function(error) { console.error('Error:', error); });
    }

    window.onload = function() {
        const urlParams = new URLSearchParams(window.location.search);
        searchTerm = urlParams.get('search');
        if (searchTerm) {
            fetch('/searchGeneric?search=' + encodeURIComponent(searchTerm))
                .then(function(response) { return response.json(); })
                .then(function(data) {
                    const speakersContent = loadSpeakers(data);
                    const speechesContent = loadSpeeches(data);
                    document.getElementById('search-results-container').innerHTML = '<h1>Suchergebnisse für: ' + searchTerm + '</h1>' + speakersContent + speechesContent;
                })
                .catch(function(error) { console.error('Error:', error); });
        }
    };
</script>
</body>
</html>
