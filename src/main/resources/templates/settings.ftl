<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${title}</title>
    <style>
        body {
            background-image: url("https://upload.wikimedia.org/wikipedia/commons/thumb/8/84/Logo_of_the_Deutscher_Bundestag.svg/1200px-Logo_of_the_Deutscher_Bundestag.svg.png") !important;
        }
    </style>
</head>
<body>
<div class="section">
    <h1>${title}</h1>
    <br><br>
    <h3>Toggle Darkmode:</h3>
    <br>
    <i class="fa-regular fa-lightbulb" id="toggle-dark"></i>
</div>
<#include "navbar.ftl">
</body>
</html>