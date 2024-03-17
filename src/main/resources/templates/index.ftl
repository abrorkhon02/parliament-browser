<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <style>

        h1{
            text-align: center;
        }

        .main-content{
            display: flex;
            justify-content: center;
            align-items: center;
            text-align: center;
            margin-top: 5rem;
        }

        .background-pic {
            width: 30rem;
            height: 30rem;
            background-image: url("https://upload.wikimedia.org/wikipedia/commons/thumb/8/84/Logo_of_the_Deutscher_Bundestag.svg/1200px-Logo_of_the_Deutscher_Bundestag.svg.png");
            background-repeat: no-repeat;
            background-position: center;
            background-size: contain;

        }

    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="background-pic">
        <h1 class="title">Developed by </h1>

    </div>
</div>
</body>
</html>
