<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Load New Speeches</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
    <style>

        body, html {
            height: 100%;
            margin: 0;
            font-family: "Poppins", sans-serif;
            background: var(--primary-color);
        }

        .main-content {
            display: flex;
            flex-direction: column;
            height: calc(100vh - 75px);
            background: #EBEEF2;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            border-radius: 8px;
            padding-left:17.5rem;
        }

        .speech-container {
            width: 100%;
            max-width: 800px;
            margin:2rem 4rem;
            padding: 3rem;
            background: #fff;
            border-radius: 10px;
            display: flex;
            flex-direction: column;
            gap: 1rem;
            box-shadow: rgba(50, 50, 105, 0.15) 0px 2px 5px 0px, rgba(0, 0, 0, 0.05) 0px 1px 1px 0px;
        }

        h2 {
            text-align: left;
            color: #333;
        }

        #progressBarContainer {
            background: #fff;
            padding: 10px;
            border-radius: 5px;
            margin-top: 1rem;
            box-shadow: 0 0 20px rgba(0,0,0,0.15);
        }

        #progressBar {
            background: #008000;
            height: 20px;
            color: white;
            text-align: right;
            padding:0 5px;
            border-radius: 5px;
        }

        #loadSpeechesBtn {
            padding: 10px 15px;
            background-color: #0044cc;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 1rem;
            transition: background-color 0.3s;
        }

        #stopLoadingBtn{
            padding: 10px 15px;
            background-color: #b61414;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            font-size: 1rem;
            transition: background-color 0.3s;
        }

        #stopLoadingBtn:hover {
            background-color: #981414;
        }

        #loadSpeechesBtn:hover {
            background-color: #003399;
        }

        #success-message, #error-message {
            display: none;
            margin-top: 1rem;
            text-align: center;
            font-size: 1rem;
            font-weight: bold;
        }

        #success-message.visible, #error-message.visible {
            display: block;
        }


        #error-message {
            color: red;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="speech-container">
        <h2>Protokolle Nachladen</h2>
        <div id="protocolInfo">
            <p id="existingCount">Existing protocols: <span>0</span></p>
            <p id="newCount">New protocols available: <span>0</span></p>
            <p id="loadableCount">New protocols loadable: <span>0</span></p>
        </div>
        <div id="progressBarContainer">
            <div id="progressBar"></div>
        </div>
        <button id="loadSpeechesBtn">Load New Speeches</button>
        <button id="stopLoadingBtn">Stop Loading</button>
        <div id="progressStatus">Waiting to start...</div>
        <div id="success-message"></div>
        <div id="error-message"></div>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        fetch('/protocol-counts').then(response => response.json()).then(data => {
            document.getElementById('existingCount').querySelector('span').textContent = data.existing;
            document.getElementById('newCount').querySelector('span').textContent = data.new;
            document.getElementById('loadableCount').querySelector('span').textContent = data.loadable;
            updateProgressBar();

        }).catch(error => {
            console.error('Error fetching protocol counts:', error);
        });
    });

    document.addEventListener('DOMContentLoaded', function() {
        fetch('/protocol-counts').then(response => response.json()).then(data => {
            document.getElementById('existingCount').querySelector('span').textContent = data.existing;
            document.getElementById('newCount').querySelector('span').textContent = data.new;
            document.getElementById('loadableCount').querySelector('span').textContent = data.loadable;

            // Check if there are new protocols available
            if (data.new === 0) {
                showErrorMessage('There are no new protocols to load.');
                document.getElementById('loadSpeechesBtn').disabled = true;
                document.getElementById('stopLoadingBtn').disabled = true;
            } else {
                document.getElementById('loadSpeechesBtn').disabled = false;
                document.getElementById('stopLoadingBtn').disabled = false;

            }
            // Initialize progress bar
            updateProgressBar(0);
        }).catch(error => {
            console.error('Error fetching protocol counts:', error);
            document.getElementById('error-message').textContent = 'Error fetching protocol counts.';
        });
    });

    document.getElementById('loadSpeechesBtn').addEventListener('click', function(e) {
        fetch('/check-and-load-new-protocols')
            .then(response => response.text())
            .then(data => {
                document.getElementById('progressStatus').innerText = 'Parsing new data and loading it into the database...';
                updateProgressBar(0);
                fetchProgressUpdates();
            }).catch(error => {
            console.error('Error loading new speeches:', error);
            document.getElementById('error-message').innerText = 'Error loading new speeches. Please try again.';
        });
    });

    document.getElementById('stopLoadingBtn').addEventListener('click', function(e) {
        fetch('/stop-loading', { method: 'POST' })
            .then(response => response.text())
            .then(data => {
                document.getElementById('progressStatus').innerText = 'Loading process has been stopped.';
            }).catch(error => {
            console.error('Error stopping the loading process:', error);
        });
    });



    function fetchProgressUpdates() {
        fetch('/progress-updates').then(res => res.json()).then(data => {
            if(data && 'progress' in data) {
                updateProgressBar(data.progress);
                if (data.progress < 100) {
                    setTimeout(fetchProgressUpdates, 2000);
                } else {
                    showSuccessMessage('Loading complete! Update the page to see actual data.');
                    document.getElementById('loadSpeechesBtn').disabled = true;
                    document.getElementById('stopLoadingBtn').disabled = true;

                }
            }
        }).catch(error => {
            console.error('Error fetching progress:', error);
        });
    }

    function updateProgressBar(progress) {
        const progressBar = document.getElementById('progressBar');
        progressBar.style.width = progress + '%';
        progressBar.innerText = progress.toFixed(2) + '%';
    }

    function showSuccessMessage(message) {
        var successMessageDiv = document.getElementById('success-message');
        successMessageDiv.textContent = message;
        successMessageDiv.classList.add('visible');
    }

    function showErrorMessage(message) {
        var errorMessageDiv = document.getElementById('error-message');
        errorMessageDiv.textContent = message;
        errorMessageDiv.classList.add('visible');
    }

    function hideMessages() {
        var successMessageDiv = document.getElementById('success-message');
        var errorMessageDiv = document.getElementById('error-message');
        successMessageDiv.textContent = '';
        errorMessageDiv.textContent = '';
        successMessageDiv.classList.remove('visible');
        errorMessageDiv.classList.remove('visible');
    }
</script>
</body>
</html>
