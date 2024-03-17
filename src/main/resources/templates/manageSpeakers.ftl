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
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            padding: 2rem;
            gap: 2rem;
        }
        .content-wrapper {
            background: #fff;
            padding: 2rem;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }
        form {
            display: flex;
            flex-direction: column;
            gap: 1rem;
        }
        form input[type="text"], form input[type="button"] {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
        }
        form input[type="button"] {
            background-color: #0044cc;
            color: white;
            cursor: pointer;
        }
        form input[type="button"]:hover {
            background-color: #003399;
        }
        .speakers-list {
            margin-top: 2rem;
        }
        .speaker-entry {
            background-color: #f3f3f3;
            padding: 10px;
            border-radius: 5px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }
        .speaker-actions {
            display: flex;
            gap: 10px;
        }
    </style>
</head>
<body>
<div class="main-content">
    <div class="content-wrapper">
        <h1>Manage Speakers</h1>
        <form class="speaker-add" action="/speakers-add" method="post">
            <input type="text" name="ID" placeholder="ID" required>
            <input type="text" name="name" placeholder="Name" required>
            <input type="text" name="firstName" placeholder="Vorname" required>
            <input type="text" name="title" placeholder="Anrede" required>
            <input type="text" name="geburtsdatum" placeholder="Geburtsdatum" onfocus="(this.type='date')" required>
            <input type="text" name="geburtsort" placeholder="Geburtsort" required>
            <input type="text" name="sterbedatum" placeholder="Sterbedatum" onfocus="(this.type='date')">
            <input type="text" name="geschlecht" placeholder="Geschlecht" required>
            <input type="text" name="beruf" placeholder="Beruf" required>
            <input type="text" name="akademischertitel" placeholder="Akademischer Titel">
            <input type="text" name="religion" placeholder="Religion">
            <input type="text" name="vita" placeholder="Vita">
            <input type="text" name="partei" placeholder="Partei" required>
            <input type="button" value="Save Speaker" onclick="saveSpeaker()">
        </form>

    </div>
    <section class="speakers-table">
        <h2>Existing Speakers</h2>
        <table>
            <thead>
            <tr>
                <th>Name</th>
                <th>Last Name</th>
                <th>Party</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody id="speakers-list">
            </tbody>
        </table>
    </section>

</div>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        fetchSpeakers();
    });

    function fetchSpeakers() {
        fetch('/get-speakers')
            .then(response => response.json())
            .then(speakers => {
                const speakersList = document.getElementById('speakers-list');
                speakersList.innerHTML = '<table><tr><th>Name</th><th>Last Name</th><th>Party</th><th>Actions</th></tr>';

                speakers.forEach(speaker => {
                    var row = document.createElement('tr');

                    var nameCell = document.createElement('td');
                    nameCell.textContent = speaker.firstName;
                    row.appendChild(nameCell);

                    var lastNameCell = document.createElement('td');
                    lastNameCell.textContent = speaker.lastName;
                    row.appendChild(lastNameCell);

                    var partyCell = document.createElement('td');
                    partyCell.textContent = speaker.party;
                    row.appendChild(partyCell);

                    var actionsCell = document.createElement('td');
                    var editButton = document.createElement('button');
                    editButton.textContent = 'Edit';
                    editButton.onclick = function() { editSpeaker(speaker.id); };
                    actionsCell.appendChild(editButton);

                    var deleteButton = document.createElement('button');
                    deleteButton.textContent = 'Delete';
                    deleteButton.onclick = function() { deleteSpeaker(speaker.id); };
                    actionsCell.appendChild(deleteButton);

                    row.appendChild(actionsCell);

                    speakersList.appendChild(row);
                });
            })
            .catch(error => console.error('Error fetching speakers:', error));
    }



    document.addEventListener('DOMContentLoaded', fetchSpeakers);

    function saveSpeaker() {
        const form = document.getElementById('speaker-form');
        const formData = new FormData(form);
        const speakerData = {};
        formData.forEach((value, key) => { speakerData[key] = value; });

        const method = speakerData.id ? "POST" : "POST";
        const url = speakerData.id ? '/speakers-update/' + speakerData.id : "/speakers-add";

        fetch(url, {
            method: method,
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(speakerData),
        })
            .then(response => response.json())
            .then(data => {
                console.log(data);
                fetchSpeakers();
            })
            .catch((error) => {
                console.error('Error:', error);
            });
    }

    function addSpeaker() {
        const form = document.getElementById('add-speaker-form');
        const formData = new FormData(form);
        const speakerData = {};
        formData.forEach((value, key) => { speakerData[key] = value; });

        fetch('/speakers-add', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(speakerData),
        })
            .then(response => response.json())
            .then(data => {
                console.log('Speaker added:', data);
                fetchSpeakers(); // Refresh the speakers list
                form.reset(); // Reset the form for new input
            })
            .catch(error => console.error('Error adding speaker:', error));
    }

    function editSpeaker(id) {
    }

    function deleteSpeaker(id) {
        fetch('/speakers-delete/'+id, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            }
        })
            .then(response => response.json())
            .then(data => {
                console.log('Speaker deleted:', data);
                fetchSpeakers(); // Refresh the speakers list
            })
            .catch(error => console.error('Error deleting speaker:', error));
    }
    fetchSpeakers();
</script>
</body>
</html>
