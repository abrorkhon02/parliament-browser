<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Speakers</title>
    <style>
        body, html {
            height: 100%;
            margin: 0;
            font-family: "Poppins", sans-serif;
            background: #EBEEF2;
        }
        .main-content {
            padding: 2rem 2rem 0 20rem;
        }
        .content-wrapper {
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 2rem;

            background: #fff;
            padding: 2rem;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        .speaker-add{
            display: flex;
            flex-direction: row;
            gap:5rem;
        }
        .speaker-add div{
            display: flex;
            flex-direction: column;
            gap:1.2rem;
        }
        form {
            display: flex;
            flex-direction: column;
            gap: 1rem;
        }
        form input[type="text"], form input[type="button"], input[type="text"], input[type="date"], form input[type="submit"], select {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }
        form input[type="button"], form input[type="submit"]{
            background-color: #0044cc;
            color: white;
            cursor: pointer;
        }
        form input[type="button"]:hover, form input[type="submit"]:hover {
            background-color: #003399;
        }

        form input[type="date"]{
            padding: 8px;
            border: 1px solid #ccc;
            border-radius: 5px;
            font-size: 14px;
        }
        .save-btn{
            color: #fff;
            background-color: #0044cc;
            border: none;
            padding: 10px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 0.8em;
        }
        .save-btn:hover{
            background-color: #2a61d0;
        }

        .delete-btn{
            margin-top:0.5rem;
            background-color: #aa0303;
            color: #fff;
            border: none;
            padding: 10px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 0.8em;
        }

        .delete-btn:hover{
            background-color: #ce0000;
        }

        table {
            border-collapse: collapse;
            margin: 25px 0;
            font-size: 0.9em;
            border-radius: 5px 5px 0 0;
            overflow: hidden;
            padding:1rem;
            box-shadow: 0 0 20px rgba(0,0,0,0.15);
        }

        table thead tr {
            background-color: #999da1;
            color: #ffffff;
            text-align: left;
        }

        table th, table td {
            padding: 12px 15px;
        }

        table tbody tr {
            border-bottom: 1px solid #dddddd;
        }

        table tbody tr:nth-of-type(even) {
            background-color: #f3f3f3;
        }

        table tbody tr:last-of-type {
            border-bottom: 2px solid #999da1;
        }
        .table-responsive {
            width: 100%;
            max-height: 50rem;
            overflow-y: auto;
            overflow-x: auto;
        }
        .speakers-table {
            width: 100%;
            min-width: 1500px;
        }
        .speakers-table th, .speakers-table td {
            text-align: left;
            padding: 0.5rem;
            border-bottom: 1px solid #ccc;
        }
        .wahlperioden{
            display: flex;
            flex-direction: column;
        }
        
        .wahlperioden div{
            display: flex;
            flex-direction: row;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="content-wrapper">
        <h2>New Speaker</h2>
        <form id="add-speaker-form" class="speaker-add">
            <div>
                <input type="text" name="ID" placeholder="ID" required>
                <input type="text" name="name" placeholder="Name" required>
                <input type="text" name="firstName" placeholder="Vorname" required>
                <input type="text" name="title" placeholder="Anrede" required>
                <input type="date" name="geburtsdatum" placeholder="Geburtsdatum" required>
                <input type="text" name="geburtsort" placeholder="Geburtsort" required>
                <input type="date" name="sterbedatum" placeholder="Sterbedatum">
                <input type="submit" value="Add Speaker" onclick="addSpeaker()">
            </div>
            <div>
                <select name="geschlecht" required>
                    <option value="WEIBLICH">Weiblich</option>
                    <option value="MAENNLICH">Männlich</option>
                    <option value="Walmart Bag">Walmart Bag</option>
                    <option value="Attack Helicopter">Attack Helicopter</option>
                </select>
                <input type="text" name="beruf" placeholder="Beruf" required>
                <input type="text" name="akademischertitel" placeholder="Akademischer Titel">
                <input type="text" name="religion" placeholder="Religion">
                <input type="text" name="vita" placeholder="Vita">
                <select name="partei" required>
                    <option value="CDU">CDU</option>
                    <option value="BÜNDNIS 90/DIE GRÜNEN">BÜNDNIS 90/DIE GRÜNEN</option>
                    <option value="AfD">AfD</option>
                    <option value="SPD">SPD</option>
                    <option value="FDP">FDP</option>
                    <option value="BSW">BSW</option>
                    <option value="CSU">CSU</option>
                    <option value="Die Linke">Die Linke</option>
                    <option value="SSW">SSW</option>
                </select>
                <div class="wahlperioden">
                Wahlperioden:
                    <div>
                <label><input type="checkbox" name="wahlperioden" value="19"> 19</label>
                <label><input type="checkbox" name="wahlperioden" value="20"> 20</label>
                    </div>
                </div>
            </div>
        </form>
        <h2>Existing Speakers</h2>
        <div>
            <label for="displayLimit">Anzahl der Einträge:</label>
            <select id="limitSelect" onchange="fetchSpeakers(this.value)">
                <option value="10">10</option>
                <option value="20">20</option>
                <option value="50">50</option>
                <option value="100">100</option>
                <option value="600">Alle</option>


            </select>
        </div>
        <div class="table-responsive">
                <table class="speakers-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Vorname</th>
                        <th>Anrede</th>
                        <th>Geburtsdatum</th>
                        <th>Geburtsort</th>
                        <th>Sterbedatum</th>
                        <th>Geschlecht</th>
                        <th>Beruf</th>
                        <th>Akademischer Titel</th>
                        <th>Religion</th>
                        <th>Vita</th>
                        <th>Partei</th>
                        <th>Fraktionen</th>
                        <th>Wahlperioden</th>
                        <th>Aktionen</th>
                    </tr>
                    </thead>

                    <tbody id="speakers-list">
                    <tr>
                        <td>
                            <input type="text" name="ID" placeholder="ID" value="SpeakerID" readonly>
                        </td>
                        <td>
                            <input type="text" name="name" placeholder="Name" value="SpeakerName">
                        </td>
                        <td>
                            <input type="text" name="firstName" placeholder="Vorname" value="SpeakerFirstName">
                        </td>
                        <td>
                            <input type="text" name="title" placeholder="Anrede" value="SpeakerTitle">
                        </td>
                        <td>
                            <input type="date" name="geburtsdatum" value="SpeakerBirthDate">
                        </td>
                        <td>
                            <input type="text" name="geburtsort" placeholder="Geburtsort" value="SpeakerBirthPlace">
                        </td>
                        <td>
                            <input type="date" name="sterbedatum" value="SpeakerDeathDate">
                        </td>
                        <td>
                            <input type="text" name="geschlecht" placeholder="Geschlecht" value="SpeakerGender">
                        </td>
                        <td>
                            <input type="text" name="beruf" placeholder="Beruf" value="SpeakerProfession">
                        </td>
                        <td>
                            <input type="text" name="akademischertitel" placeholder="Akademischer Titel" value="SpeakerAcademicTitle">
                        </td>
                        <td>
                            <input type="text" name="religion" placeholder="Religion" value="SpeakerReligion">
                        </td>
                        <td class="vita-cell">
                            <input type="text" name="vita" placeholder="Vita" value="SpeakerVita">
                        </td>
                        <td>
                            <input type="text" name="partei" placeholder="Partei" value="SpeakerParty">
                        </td>
                        <td>
                            <input type="text" name="fraktionen" placeholder="Fraktionen" value="SpeakerFactions">
                        </td>
                        <td>
                            <input type="text" name="wahlperioden" placeholder="Wahlperioden" value="SpeakerElectionPeriods">
                        </td>
                        <td>
                                <button class="save-btn" onclick="saveSpeaker('SpeakerID')">Save</button>
                                <button class="delete-btn" onclick="deleteSpeaker('SpeakerID')">Delete</button>
                        </td>
                    </tr>
                    </tbody>
                </table>
        </div>
    </div>
</div>
<#noparse>
    <script>
        document.addEventListener('DOMContentLoaded', () => {
            const limit = 10;
            fetchSpeakers(limit);
            document.getElementById('add-speaker-form').addEventListener('submit', addSpeaker);
        });


        function fetchSpeakers(value) {
            fetch(`/get-speakers?limit=${value}`)
                .then(response => response.json())
                .then(speakers => {
                    const speakersList = document.getElementById('speakers-list');
                    speakersList.innerHTML = ''; // Clear current list

                    speakers.forEach(speaker => {
                        const row = document.createElement('tr');
                        row.id = `speaker-${speaker.id}`;

                        // Helper function to create a cell with text content
                        const createTextCell = (text) => {
                            const cell = document.createElement('td');
                            cell.textContent = text || '—';
                            return cell;
                        };

                        // Helper function to create a cell with an input
                        function createInputCell(name, value, type = 'text') {
                            const cell = document.createElement('td');
                            if (name === 'geschlecht' || name === 'partei') {
                                const select = document.createElement('select');
                                select.name = name;
                                select.dataset.speakerId = speaker.id;
                                select.onchange = () => enableSave(speaker.id);

                                // Populate select options based on the field
                                let options = [];
                                if (name === 'geschlecht') {
                                    options = [
                                        {"value": "WEIBLICH", "text": "Weiblich"},
                                        {"value": "MAENNLICH", "text": "Männlich"},
                                        {"value": "Walmart Bag", "text": "Walmart Bag"},
                                        {"value": "Attack Helicopter", "text": "Attack Helicopter"}
                                    ];
                                } else if (name === 'partei') {
                                    options = [
                                        {"value": "CDU", "text": "CDU"},
                                        {"value": "BÜNDNIS 90/DIE GRÜNEN", "text": "BÜNDNIS 90/DIE GRÜNEN"},
                                        {"value": "AfD", "text": "AfD"},
                                        {"value": "SPD", "text": "SPD"},
                                        {"value": "FDP", "text": "FDP"},
                                        {"value": "BSW", "text": "BSW"},
                                        {"value": "CSU", "text": "CSU"},
                                        {"value": "Die Linke", "text": "Die Linke"},
                                        {"value": "SSW", "text": "SSW"}
                                    ];
                                }
                                // Create option elements
                                options.forEach(option => {
                                    const optionElement = document.createElement('option');
                                    optionElement.value = option.value;
                                    optionElement.textContent = option.text;
                                    if (option.value === value) {
                                        optionElement.selected = true;
                                    }
                                    select.appendChild(optionElement);
                                });

                                cell.appendChild(select);
                            } else {
                                const input = document.createElement('input');
                                input.type = type;
                                input.name = name;
                                input.value = value || '';
                                input.dataset.speakerId = speaker.id;
                                input.onchange = () => enableSave(speaker.id);
                                cell.appendChild(input);
                            }
                            return cell;
                        }

                        // Add cells to the row
                        row.appendChild(createTextCell(speaker.ID)); // ID column
                        row.appendChild(createInputCell('name', speaker.name)); // Name column
                        row.appendChild(createInputCell('firstName', speaker.firstName)); // First Name column
                        row.appendChild(createInputCell('title', speaker.title)); // Title column
                        row.appendChild(createInputCell('geburtsdatum', speaker.geburtsdatum ? formatDate(speaker.geburtsdatum) : '', 'date')); // Birthdate column
                        row.appendChild(createInputCell('geburtsort', speaker.geburtsort)); // Birthplace column
                        row.appendChild(createInputCell('sterbedatum', speaker.sterbedatum ? formatDate(speaker.sterbedatum) : '', 'date')); // Death date column
                        row.appendChild(createInputCell('geschlecht', speaker.geschlecht)); // Gender column
                        row.appendChild(createInputCell('beruf', speaker.beruf)); // Profession column
                        row.appendChild(createInputCell('akademischertitel', speaker.akademischertitel)); // Academic title column
                        row.appendChild(createInputCell('religion', speaker.religion)); // Religion column
                        row.appendChild(createInputCell('vita', speaker.vita)); // Vita column
                        row.appendChild(createInputCell('partei', speaker.partei)); // Partei column
                        row.appendChild(createTextCell(speaker.fraktionen.join(', '))); // Fraktion column
                        row.appendChild(createTextCell(formatElectionPeriods(speaker.wahlperioden))); // WP Periods column
                        row.appendChild(createActionsCell(speaker.id)); // Actions column

                        speakersList.appendChild(row);
                    });
                })
                .catch(error => console.error('Error fetching speakers:', error));
        }

        function createActionsCell(speakerId) {
            const actionsCell = document.createElement('td');
            const saveButton = document.createElement('button');
            saveButton.className = 'save-btn';
            saveButton.textContent = 'Save';
            saveButton.dataset.speakerId = speakerId;
            saveButton.disabled = true; // Initially disabled
            saveButton.onclick = () => saveSpeaker(speakerId);
            actionsCell.appendChild(saveButton);

            const deleteButton = document.createElement('button');
            deleteButton.textContent = 'Delete';
            deleteButton.className = 'delete-btn';
            deleteButton.dataset.speakerId = speakerId;
            deleteButton.onclick = () => deleteSpeaker(speakerId);
            actionsCell.appendChild(deleteButton);

            return actionsCell;
        }

        function createWahlperiodenCheckboxes(selectedPeriods = []) {
            const container = document.createElement('div');
            [19, 20].forEach(period => {
                const label = document.createElement('label');
                const checkbox = document.createElement('input');
                checkbox.type = 'checkbox';
                checkbox.name = 'wahlperioden';
                checkbox.value = period;
                if (selectedPeriods.includes(String(period))) {
                    checkbox.checked = true;
                }
                label.appendChild(checkbox);
                label.append(' WP ' + period);
                container.appendChild(label);
            });
            return container;
        }


        function enableSave(speakerId) {
            document.querySelector(`button[data-speaker-id='${speakerId}']`).disabled = false;
        }

        function saveSpeaker(speakerId) {
            const speakerData = {};
            const formElements = document.querySelectorAll(`tr#speaker-${speakerId} input, tr#speaker-${speakerId} select`);
            formElements.forEach(input => {
                if (input.name === 'wahlperioden' && input.checked) {
                    if (!speakerData[input.name]) {
                        speakerData[input.name] = [];
                    }
                    speakerData[input.name].push(input.value);
                } else if (input.type !== 'checkbox') {
                    speakerData[convertToBsonFieldName(input.name)] = input.value;
                }
            });

            fetch(`/speakers-update/${speakerId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(speakerData),
            })
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Network response was not ok.');
                    }
                    return response.json();
                })
                .then(data => {
                    if (data.success) {
                        alert('Speaker updated successfully!');
                        fetchSpeakers(); // Refresh the speakers list
                    } else {
                        throw new Error('Update failed.');
                    }
                })
                .catch(error => {
                    console.error('Error updating speaker:', error);
                });
        }


        function convertToBsonFieldName(inputFieldName) {
            const mapping = {
                'firstName': 'Vorname',
                'name': 'Name',
                'title': 'Anrede',
                'geburtsdatum': 'Geburtsdatum',
                'geburtsort': 'Geburtsort',
                'sterbedatum': 'Sterbedatum',
                'geschlecht': 'Geschlecht',
                'beruf': 'Beruf',
                'akademischertitel': 'AkadTitel',
                'religion': 'Religion',
                'vita': 'Vita',
                'partei': 'Partei',
                'fraktionen': 'Fraktionen',
                'wahlperioden': 'Wahlperioden',
            };
            return mapping[inputFieldName] || inputFieldName;
        }

        function formatDate(dateString) {
            if (!dateString) return '';
            const parts = dateString.split(' ');
            const months = {
                'Jan': 0, 'Feb': 1, 'Mar': 2, 'Apr': 3, 'May': 4, 'Jun': 5,
                'Jul': 6, 'Aug': 7, 'Sep': 8, 'Oct': 9, 'Nov': 10, 'Dec': 11
            };
            const date = new Date(parts[5], months[parts[1]], parts[2]);

            if (!isNaN(date)) {
                // Return the date in YYYY-MM-DD format
                return date.toISOString().split('T')[0];
            } else {
                console.error('Invalid date string:', dateString);
                return '';
            }
        }


        function addSpeaker(event) {
            event.preventDefault(); // Prevent the form from submitting via the default HTTP POST
            const formData = new FormData(event.target);
            const newSpeakerData = {};
            for (const [key, value] of formData.entries()) {
                if (key === 'wahlperioden') {
                    if (!newSpeakerData[key]) {
                        newSpeakerData[key] = [];
                    }
                    newSpeakerData[key].push(value);
                } else {
                    newSpeakerData[key] = value;
                }
            }
            // Send a POST request with the new speaker data
            fetch('/speakers-add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(newSpeakerData),
            })
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Network response was not ok.');
                    }
                    return response.json();
                })
                .then(data => {
                    if (data.success) {
                        alert('New speaker added successfully!');
                        fetchSpeakers(); // Refresh the speakers list
                    } else {
                        throw new Error('Failed to add new speaker.');
                    }
                })
                .catch(error => {
                    console.error('Error adding new speaker:', error);
                });
        }

        function deleteSpeaker(speakerId) {
            console.log(speakerId);
            fetch(`/speakers-delete/${speakerId}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
            })
                .then(response => response.json())
                .then(data => {
                    console.log('Speaker deleted:', data);
                    fetchSpeakers(); // Refresh the speakers list
                })
                .catch(error => console.error('Error deleting speaker:', error));
        }

        function formatElectionPeriods(periods) {
            return periods.map(period => `WP ${period}`).join(', ');
        }

        function editSpeaker(speakerId) {
            // Logic to enable editing for the speaker
            const row = document.getElementById('speaker-' + speakerId);
            row.querySelectorAll('input').forEach(input => {
                input.removeAttribute('readonly'); // Make inputs editable
            });
            const saveButton = row.querySelector(`button[data-action='save']`);
            if (saveButton) {
                saveButton.disabled = false; // Enable the save button
            }
        }

        fetchSpeakers();
    </script>
</#noparse>
</body>
</html>
