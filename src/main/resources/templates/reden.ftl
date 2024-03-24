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
            padding: 1.5rem;
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            background-color: #fff;
            border-radius: 10px;
            box-shadow: rgba(0, 0, 0, 0.09) 0px 3px 12px;
        }

        .kommentar-container {
            padding: 1.5rem;
            margin-bottom: 10px;
            font-style: italic;
            display: flex;
            align-items: center;
            justify-content: space-between;
            background-color: #fff;
            border-radius: 10px;
            box-shadow: rgba(0, 0, 0, 0.09) 0px 3px 12px;
        }

        .abgeordneter-container {
            padding: 10px;
            margin-bottom: 20px;
            border: 1px solid #ccc;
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
            min-height: 150px;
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

        form input[type="text"], form input[type="password"], form select {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        textarea {
            padding: 10px;
            margin: 10px 0;
            height: 20rem;
            border: 1px solid #ccc;
            border-radius: 5px;
            box-sizing: border-box;
            font-family: monospace;
            resize: vertical;
        }

        button[type="submit"] {
            margin-top: 1rem;
            padding: 10px   ;
            border: none;
            border-radius: 5px;
            background-color: #0044cc;
            color: white;
            font-size: 16px;
            cursor: pointer;
            display: inline-flex;
            align-items: center;
            justify-content: center;
        }

        #editorArea button{
            width: 100%;
        }

        button[type="submit"]:hover {
            background-color: #003399;
        }

        #newSpeechContainer{
            display: flex;
            flex-direction: column;
            max-width: 50vw;
            gap: 0.5rem;
        }

        input[type="text"], #speechDate, #sitzungsnummer, #wahlperiode {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        input[type="text"],
        input[type="submit"] {
            margin: 0;
            font-size: 0.9em;
        }

        select {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        .content-wrapper{
            background: #fff;
            border-radius: 10px;
            padding: 2rem;
        }

    </style>
</head>

<body>
<div class="main-container">
    <div class="content-wrapper">
    <h2>Reden</h2>
    <select id="sitzungenDropdown" onchange="loadRedenDropdown()">
        <option value="">Wähle eine Sitzung</option>
    </select>

    <button type="submit" class="latex-download" onclick="exportLatex()">Export LaTeX</button>

    <select id="redenDropdown" style="display: none;" onchange="displayRede()">
        <option value="">Wähle eine Rede</option>
    </select>

    <div id="abgeordneterContainer"></div>

    <div id="redeText">
    </div>

    <div id="newSpeechContainer" class="new-speech-container">
        <h2 style="margin-bottom: 10px">Create New Speech</h2>

        <label for="speechId">Speech's ID:</label>
        <input type="text" id="speechId" placeholder="Speech ID" />

        <label for="speakerId">Speaker's ID:</label>
        <input type="text" id="speakerId" placeholder="Speaker's Name" />

        <label for="speechDate">Date:</label>
        <input type="date" id="speechDate" placeholder="Date" />

        <label for="sitzungsnummer">Session Number:</label>
        <input type="number" id="sitzungsnummer" placeholder="Session Number" />

        <label for="wahlperiode">Electoral Term:</label>
        <input type="number" id="wahlperiode" placeholder="Electoral Term" />

        <label for="tagesordnungspunkt">Agenda Item:</label>
        <input type="text" id="tagesordnungspunkt" placeholder="Agenda Item" />

        <label for="newSpeechText">Speech Text with Comments:</label>
        <textarea id="newSpeechText" placeholder="Type the speech text with comments here..."></textarea>

        <button type="submit" onclick="saveNewSpeech()">Save New Speech</button>


        <div id="editorArea" style="display: none; margin-top: 20px;">
            <textarea id="speechEditor" style="width: 100%; height: 200px;"></textarea>
            <button type="submit" onclick="saveEditedSpeech()" style="margin-top: 10px;">Save Changes</button>
        </div>

        <div id="feedbackMessage" style="margin-top: 20px;"></div>
        </div>
    </div>
</div>


<#noparse>
    <script>

        document.addEventListener('DOMContentLoaded', function () {
            loadSitzungenDropdown();
        });

        function exportLatex() {
        alert("Sie werden nun weitergeleitet... Die Bilder der Debatten werden nicht mitgedownloaded, weil es zu viele von denen gibt. \n\nDie sind aber im templates/output zu finden. " +
            "\n\nExport von allen Protokollen ist auch ausgeschaltet, weil es eine immense Belastung auslöst.")
        const wahlperiode = 19;
        const sitzungsnummer = document.getElementById('sitzungenDropdown').value;
        if (!sitzungsnummer) {
            alert('Bitte wählen Sie eine Sitzungsnummer aus dem Dropdown.');
            return;
        }
        window.location.href = `/live-latex?wahlperiode=${wahlperiode}&sitzungsnummer=${sitzungsnummer}`;
        }

        function saveNewSpeech() {
            const speechId = document.getElementById('speechId').value;
            const speakerId = document.getElementById('speakerId').value;
            const speechDate = new Date(document.getElementById('speechDate').value).toISOString();
            const sitzungsnummer = parseInt(document.getElementById('sitzungsnummer').value, 10);
            const wahlperiode = parseInt(document.getElementById('wahlperiode').value, 10);
            const tagesordnungspunkt = document.getElementById('tagesordnungspunkt').value;
            const speechContent = document.getElementById('newSpeechText').value;

            const newSpeechData = {
                ID: speechId,
                RednerID: speakerId,
                Datum: speechDate,
                Text: '',
                TextWithComments: speechContent,
                sitzungsnummer: sitzungsnummer,
                wahlperiode: wahlperiode,
                tagesordnungspunkt: tagesordnungspunkt,
                kommentare: []
            };

            fetch('/create-speech', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(newSpeechData)
            })
                .then(response => {
                    if (!response.ok) throw new Error('Failed to create new speech.');
                    return response.json();
                })
                .then(data => {
                    alert("New speech saved successfully.");
                    document.getElementById('speakerId').value = '';
                    document.getElementById('speechDate').value = '';
                    document.getElementById('sitzungsnummer').value = '';
                    document.getElementById('wahlperiode').value = '';
                    document.getElementById('tagesordnungspunkt').value = '';
                    document.getElementById('newSpeechText').value = '';
                })
                .catch(error => alert('You do not have enough rights for this action', error));
        }

        function saveEditedSpeech() {
            const speechId = document.getElementById('redenDropdown').value;
            const updatedText = document.getElementById('speechEditor').value;

            fetch(`/update-speech/${speechId}`, {
                method: 'PUT',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({updatedText: updatedText})
            })
                .then(response => {
                    if (!response.ok) throw new Error("Failed to create new speech.");
                    return response.json();
                })
                .then(data => alert("Speech updated successfully."))
                .catch(error => alert('You do not have enough rights for this action', error));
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
                console.error("No speech selected.");
                return;
            }
            fetch(`/rede/${redeId}`)
                .then(response => response.json())
                .then(data => {
                    const editorArea = document.getElementById('editorArea');
                    const speechEditor = document.getElementById('speechEditor');
                    speechEditor.value = data.rede.textWithComments;
                    editorArea.style.display = 'block';
                    editorArea.setAttribute('data-current-speech', redeId);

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