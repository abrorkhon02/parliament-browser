<#include "navbar.ftl">
<#include "topbar.ftl">

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <title>Reden</title>
    <style>
        .main-container {
            padding: 2rem 0 0 20rem;
        }

        .rede-container {
            padding: 10px;
            margin-bottom: 10px;
        }

        .kommentar-container {
            padding: 10px;
            margin-bottom: 10px;
        }

        .abgeordneter-container {
            padding: 10px;
            margin-bottom: 20px;
            border: 1px solid #ccc;
        }

        .comment {
            color: #444;
            font-style: italic;
        }

        #sitzungenDropdown, #redenDropdown {
            width: 30%;
            padding: 10px;
            margin-bottom: 20px;
        }

        #abgeordneterContainer {
            width: 30%;
        }

        #redeText {
            margin-top: 20px;
            padding: 20px;
            border: 1px solid #ccc;
            min-height: 150px;
        }

        .latex-download{
            margin-top: 1rem;
            padding: 10px;
            border: none;
            border-radius: 5px;
            background-color: #0044cc;
            color: white;
            font-size: 16px;
            cursor: pointer;
        }

        .tooltip {
            position: relative;
            display: inline-block;
        }

        .tooltip .tooltiptext {
            visibility: hidden;
            width: 120px;
            background-color: black;
            color: #fff;
            text-align: center;
            border-radius: 6px;
            padding: 5px 0;
            position: absolute;
            z-index: 1;
            bottom: 100%;
            left: 50%;
            margin-left: -60px;
            opacity: 0;
            transition: opacity 1s;
        }

        .tooltip:hover .tooltiptext {
            visibility: visible;
            opacity: 1;
        }

        .info-icon {
            border: none;
            background-color: transparent;
            cursor: pointer;
            display: inline-block;
            vertical-align: middle;
            margin-left: 5px;
        }

        .info-icon::before {
            content: "ℹ️";
            font-style: normal;
        }

    </style>
</head>

<body>
<div class="main-container">
    <h2>Reden</h2>
    <select id="sitzungenDropdown" onchange="loadRedenDropdown()">
        <option value="">Wähle eine Sitzung</option>
    </select>

    <button class="latex-download" onclick="exportLatex()">Export LaTeX</button>


    <select id="redenDropdown" style="display: none;" onchange="displayRede()">
        <option value="">Wähle eine Rede</option>
    </select>

    <div id="abgeordneterContainer"></div>

    <div id="redeText">
    </div>
</div>


<#noparse>
    <script>

        document.addEventListener('DOMContentLoaded', function () {
            loadSitzungenDropdown();
        });

        function exportLatex() {
        const wahlperiode = 19; // to be changed later as soon as Noah finishes Wahlperiode Selection
        const sitzungsnummer = document.getElementById('sitzungenDropdown').value;
        if (!sitzungsnummer) {
            alert('Bitte wählen Sie eine Sitzungsnummer aus dem Dropdown.');
            return;
        }
        window.location.href = `/live-latex?wahlperiode=${wahlperiode}&sitzungsnummer=${sitzungsnummer}`;
        }

        //Funktion für das Sitzungsdropdown
        function loadSitzungenDropdown() {
            fetch('/sitzungen-dropdown')
                .then(response => response.json())
                .then(sitzungen => {
                    console.log(sitzungen);
                    const sitzungenDropdown = document.getElementById('sitzungenDropdown');
                    console.log(sitzungenDropdown);
                    sitzungen.forEach(sitzung => {
                        const option = document.createElement('option');
                         option.value = sitzung.iSitzungsnummer;
                        option.textContent = `Sitzung ${sitzung.iSitzungsnummer}`;
                        sitzungenDropdown.appendChild(option);
                    });
                })
                .catch(error => {
                    console.error('Fehler beim Laden der Sitzungen:', error);
                });
        }

        //Funktion für das Rededropdown
        function loadRedenDropdown() {
            const sitzungsnummer = document.getElementById('sitzungenDropdown').value;
            console.log(sitzungsnummer);
            if (!sitzungsnummer || sitzungsnummer === "undefined" ) {
                console.error("Sitzungsnummer ist nicht definiert im script")
                return;
            }
            fetch(`/reden/${sitzungsnummer}`)
                .then(response => response.json())
                .then(reden => {
                    console.log("scheisse" + reden)
                    const redenDropdown = document.getElementById('redenDropdown');
                    console.log(redenDropdown)
                    redenDropdown.innerHTML = '';
                    reden.forEach(rede => {
                        const option = document.createElement('option');
                        option.value = rede.id;
                        option.text = rede.id;
                        redenDropdown.appendChild(option);
                        console.log(redenDropdown);
                    });
                    redenDropdown.style.display = 'block';
                })
                .catch(error => {
                    console.error('Fehler beim Laden der Reden:', error);
                });
        }

        //Funktion zum Anzeigen der Rede
        function displayRede() {
            const redeId = document.getElementById('redenDropdown').value;
            if (!redeId) {
                return;
            }
            fetch(`/rede/${redeId}`)
                .then(response => response.json())
                .then(data => {
                    const redeTextContainer = document.getElementById('redeText');
                    redeTextContainer.innerHTML = '';
                    data.parsedRedeWithSentiments.forEach(item => {
                        if (item.Kommentar) {
                            redeTextContainer.innerHTML += `<div class="kommentar-container">${item.Kommentar}</div>`;
                        } else {
                            const sentiment = item.Sentiment ? `<div class="sentiment">Sentiment: ${item.Sentiment}</div>`:'';
                            redeTextContainer.innerHTML += `<div class="rede-container">
                                                              ${item.Sentence}
                                                              <span class="tooltip">
                                                                <button class="info-icon"></button>
                                                                <span class="tooltiptext">Sentiment: ${item.Sentiment}</span>
                                                              </span>
                                                            </div>
                                                            `;
                        }
                    })
                    const abgeordnetenContainer = document.getElementById('abgeordneterContainer');
                    console.log(abgeordnetenContainer)
                    abgeordnetenContainer.innerHTML =
                        `<div class="abgeordneter-container">
                            <p>${data.abgeordneter.anrede ? data.abgeordneter.anrede: ''}
                               ${data.abgeordneter.akadTitel ? data.abgeordneter.akadTitel: ''}
                               ${data.abgeordneter.vorname} ${data.abgeordneter.name}</p>
                            <p>Partei: ${data.abgeordneter.partei}</p>
                        </div>`;
                    if (data.abgeordneter.bilder.length > 0) {
                        const bildUrl = data.abgeordneter.bilder[0].url;
                        abgeordnetenContainer.innerHTML += `<img src="${bildUrl}" alt="Bild des Abgeordneten">`
                    }
                })
                .catch(error => {
                    console.error('Fehler beim Ladender Rede:', error);
                });
        }

    </script>
</#noparse>
</body>
</html>