<!--
   author: Abrorkhon Azimov / Kai Zhang
-->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <style>
        h1 {
            text-align: center;
        }
        .main-content {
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
        .cookie-banner {
            position: fixed;
            bottom: 0;
            left: 0;
            width: 100%;
            background: #ffffff;
            padding: 1rem;
            text-align: center;
            box-shadow: 0 -2px 5px rgba(0,0,0,0.2);
            display: none; /* Hidden by default */
            z-index: 1000;
        }
        .cookie-banner button {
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

        .cookie-banner button:hover {
            background-color: #003399;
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

<!-- Cookie Banner -->
<div id="cookie-banner" class="cookie-banner">
    <p>We use cookies to improve your experience on our site. <i class="fa-solid fa-cookie-bite"></i></p>
    <button onclick="acceptCookies()">ACCEPT</button>
</div>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        const banner = document.getElementById('cookie-banner');
        console.log('Banner element:', banner);

        if (!document.cookie.split(';').some((item) => item.trim().startsWith('cookiesAccepted='))) {
            console.log('Cookie not found, displaying banner.');
            banner.style.display = 'block';
        } else {
            console.log('Cookie found, hiding banner.');
        }
    });

    function acceptCookies() {
        const expires = new Date(Date.now() + 31536000000).toUTCString();
        document.cookie = 'cookiesAccepted=true; expires=' + expires + '; path=/';
        console.log('Cookie set, hiding banner.');
        document.getElementById('cookie-banner').style.display = 'none';
    }
</script>
</body>
</html>
