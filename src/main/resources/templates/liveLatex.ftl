<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Live LaTeX Editor</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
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
            align-items:flex-start;
            padding: 2rem 1.5rem 2rem 17.5rem;
            gap: 2rem;
        }

        .content-wrapper {
            display: flex;
            justify-content: space-between;
            padding: 20px;
            gap: 20px;
            background: #FFFFFF;
            width: 70vw;
            border-radius: 10px;
            box-shadow: rgba(50, 50, 105, 0.15) 0px 2px 5px 0px, rgba(0, 0, 0, 0.05) 0px 1px 1px 0px;
            margin-left: 4rem;
            overflow: hidden;
        }

        .latex-editor {
            width: 45%;
        }

        .latex-editor textarea {
            height:auto;
            width: 100%;
            border: 1px solid #ccc;
            font-family: monospace;
            padding: 10px;
        }

        .pdf-output {
            width: 50%;
        }

        .pdf-output iframe {
            width: 100%;
            border: none;
        }

        .latex-editor, .pdf-output {
            flex: 1;
            padding: 10px;
        }

        .latex-editor textarea, .pdf-output iframe {
            width: 100%;
            min-height: 70vh;
            border-radius: 5px;
            border: 1px solid #ccc;
        }

        textarea {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
            box-sizing: border-box;
            width: 100%;
            height: 60vh;
            font-family: monospace;
            resize: vertical;
        }

        .icon-container {
            display: none;
            align-items: center;
            justify-content: center;
        }

        .icon-container.loading .fa,
        .icon-container.ready .fa,
        .icon-container.finished .fa,
        .icon-container.error .fa {
            display: block;
        }

        .icon-container .fa {
            font-size: 18px;
            vertical-align: middle;
        }

        .icon-container .fa-spin {
            animation: fa-spin 2s infinite linear;
        }

        .main-content button[type="submit"] {
            margin-top: 1rem;
            padding: 6px 12px;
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

        .main-content button[type="submit"]:hover {
            background-color: #003399;
        }

        .main-content  button[type="submit"] .button-text {
            margin-left: 8px;
        }

        .icon-container {
            display: none;
        }

        button[type="submit"].loading .icon-container.loading,
        button[type="submit"].finished .icon-container.finished,
        button[type="submit"].error .icon-container.error,
        button[type="submit"].ready .icon-container.ready {
            text-align: center;
            display:flex;
            align-items: center;
            justify-content: center;
        }

        .button-text {
            display: inline-block;
            vertical-align: middle;
        }

        #submit-button{
            display: flex;
            flex-direction: row;
            gap: 1rem;
            padding:1.1rem 1.2rem;
        }

        .fa-spinner {
            margin-left: 0.5em;
        }
        #latex-editor-container {
            display: flex;
            position: relative;
        }

        #line-numbers {
            padding: 10px;
            text-align: right;
            user-select: none;
            color: #888;
            line-height: 1.5;
            background-color: #eee;
            border-right: 1px solid #ccc;
        }

        #latex-code {
            flex: 1;
            margin: 0;
            padding: 10px;
            line-height: 1.5;
            font-family: monospace;
            resize: none;
            overflow-y: scroll;
        }

        @keyframes fa-spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="content-wrapper">
        <div class="latex-editor">
            <h2>LaTeX Input</h2>
            <form id="latex-form" action="/compile-latex" method="post" target="pdf-frame">
            <div id="latex-editor-container">
                <div id="line-numbers"></div>
                <textarea name="latexCode" id="latex-code" oninput="updateLineNumbers()"></textarea>
            </div>
                <button type="submit" onclick="compileLaTeX()" id="submit-button">
                    <span class="button-text">Compile LaTeX</span>
                    <span class="icon-container loading"><i class="fa fa-spinner fa-spin"></i></span>
                    <span class="icon-container ready"><i class="fa fa-play" ></i></span>
                    <span class="icon-container finished"><i class="fa fa-check"></i></span>
                    <span class="icon-container error"><i class="fa fa-times"></i></span>
                </button>
            </form>

        </div>

        <div class="pdf-output">
            <h2>PDF Output</h2>
            <iframe id="pdf-frame" name="pdf-frame"></iframe>
        </div>
    </div>
</div>

<script>
    function updateLineNumbers() {
        const codeTextarea = document.getElementById('latex-code');
        const lineNumbers = document.getElementById('line-numbers');
        const lines = codeTextarea.value.split('\n').length;

        lineNumbers.innerHTML = "";
        for (let i = 1; i <= lines; i++) {
            lineNumbers.innerHTML += i + '<br>';
        }
    }

    document.getElementById('latex-code').addEventListener('input', updateLineNumbers);

    function compileLaTeX() {
        setButtonState('loading');
        setTimeout(function() {
            setButtonState('finished');
        }, 1000);
    }

    function setButtonState(state) {
        const button = document.getElementById('submit-button');
        const text = button.querySelector('.button-text');
        const loadingIcon = button.querySelector('.icon-container.loading');
        const readyIcon = button.querySelector('.icon-container.ready');
        const finishedIcon = button.querySelector('.icon-container.finished');
        const errorIcon = button.querySelector('.icon-container.error');

        loadingIcon.style.display = 'none';
        readyIcon.style.display = 'none';
        finishedIcon.style.display = 'none';
        errorIcon.style.display = 'none';

        switch(state) {
            case 'loading':
                text.textContent = 'Compiling...';
                loadingIcon.style.display = 'block';
                break;
            case 'finished':
                text.textContent = 'Compiled!';
                finishedIcon.style.display = 'block';
                break;
            case 'error':
                text.textContent = 'Error!';
                errorIcon.style.display = 'block';
                break;
            case 'ready':
            default:
                text.textContent = 'Compile LaTeX';
                readyIcon.style.display = 'block';
                break;
        }
    }

    document.addEventListener('DOMContentLoaded', function() {
        document.getElementById('latex-code').value = [
            '\\documentclass{article}',
            '',
            '\\title{Sample Document}',
            '\\author{Isaac Asimov}',
            '\\date{\\today}',
            '',
            '\\begin{document}',
            '',
            '\\maketitle',
            '',
            '\\section{Introduction}',
            'This is a simple LaTeX document for testing purposes. Here\'s an itemized list:',
            '\\begin{itemize}',
            '    \\item This is the first item.',
            '    \\item This is the second item.',
            '\\end{itemize}',
            '',
            'Mathematics can easily be included as well. Here is Euler\'s identity:',
            '\\[ e^{i\\pi} + 1 = 0 \\]',
            '',
            '\\end{document}'
        ].join('\n');
        updateLineNumbers();
        setButtonState('ready');
    });
</script>
</body>
</html>
