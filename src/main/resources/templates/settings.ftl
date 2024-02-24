<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Settings</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
    <style>
        * {
            margin: 0;
            padding: 0;
            outline: none;
            /* border: none; */
            text-decoration: none;
            box-sizing: border-box;
            font-family: "Poppins", sans-serif;
        }

        :root {
            --primary-color: #f5f5f5;
            --secondary-color: #222222;
        }

        body {
            background: var(--primary-color);
            color: var(--secondary-color);
            transition: 0.8s;
            background-image: url("https://upload.wikimedia.org/wikipedia/commons/thumb/8/84/Logo_of_the_Deutscher_Bundestag.svg/1200px-Logo_of_the_Deutscher_Bundestag.svg.png");
            background-repeat: no-repeat;
            background-size: 50vh;
            background-position: center;
            height: 80vh;
        }

        body.dark-mode {
            background: var(--secondary-color);
            color: var(--primary-color);
            transition: 0.8s;
            background-image: url("https://upload.wikimedia.org/wikipedia/commons/thumb/8/84/Logo_of_the_Deutscher_Bundestag.svg/1200px-Logo_of_the_Deutscher_Bundestag.svg.png");
            background-repeat: no-repeat;
            background-size: contain;
            background-size: 50vh;
            background-position: center;
            height: 80vh;
        }

        a {
            text-decoration: none;
            color: #241c15;
        }

        #toggle-dark {
            font-size: 30px;
            cursor: pointer;
            margin-left: 10px;
            margin-bottom: 15px;
        }

        nav {
            z-index: 2;
            position: absolute;
            top: 0;
            bottom: 0;
            height: 100%;
            left: 0;
            background: white;
            width: 90px;
            overflow: hidden;
            transition: width 0.2s linear;
            box-shadow: 0 20px 35px rgb(0, 0, 0, 0.1);
        }

        .logo {
            text-align: center;
            display: flex;
            transition: all 0.5s ease;
            margin: 10px 0 0 10px;
        }

        .logo img {
            width: 45px;
            height: 45px;
            border-radius: 50%;
        }

        .logo span {
            font-weight: bold;
            padding-left: 15px;
            font-size: 18px;
            text-transform: uppercase;
        }

        a {
            position: relative;
            color: #222222;
            font-size: 14px;
            display: table;
            width: 300px;
            padding: 10px;
        }

        i {
            position: relative;
            width: 70px;
            height: 40px;
            top: 14px;
            font-size: 20px;
            text-align: center;
        }

        .nav-item {
            position: relative;
            top: 12px;
            margin-left: 10px;
        }

        a:hover {
            background: var(--primary-color);
        }

        nav:hover {
            width: 280px;
            transition: all 0.5s ease;
        }

        .logout {
            position: absolute;
            bottom: 0;
        }

        .section {
            padding-top: 2.5%;
            padding-left: 20%;
        }

        #toggle-dark {
            font-size: 30px;
            left: 15px;
            cursor: pointer;
            transform: translate(-50%, -50%);
        }

    </style>
</head>

<body id="page-body">
<nav>
    <ul>
        <li>
            <a href="home" class="logo">
                <img src="https://static.thenounproject.com/png/4735208-200.png " alt="nav-bars">
                <span class="nav-item">Menu</span>
            </a>
        </li>
        <li>
            <a href="administration">
                <i class="fa-regular fa-user"></i>
                <span class="nav-item">Administration</span>
            </a>
        </li>
        <li>
            <a href="search-filter">
                <i class="fa-solid fa-magnifying-glass"></i>
                <span class="nav-item">Search (with Filter function)</span>
            </a>
        </li>
        <li>
            <a href="reden">
                <i class="fa-solid fa-book"></i>
                <span class="nav-item">Volltext-Visualisierung Reden</span>
            </a>
        </li>
        <li>
            <a href="diagrams">
                <i class="fa-solid fa-chart-pie"></i>
                <span class="nav-item">d3.js Diagrams (Analytics)</span>
            </a>
        </li>
        <li>
            <a href="edit-export">
                <i class="fa-solid fa-file-pen"></i>
                <span class="nav-item">Export/ Edit</span>
            </a>
        </li>
        <div class="logout">
            <li>
                <a href="settings">
                    <i class="fa-solid fa-gear"></i>
                    <span class="nav-item">Settings</span>
                </a>
            </li>
            <li>
                <a href="">
                    <i class="fa-solid fa-right-from-bracket"></i>
                    <span class="nav-item">Logout</span>
                </a>
            </li>
        </div>
    </ul>
</nav>
<div class="section">
    <h1>Settings</h1>
    <br><br>
    <h3>Toggle Darkmode:</h3>
    <br>
    <i class="fa-regular fa-lightbulb" id="toggle-dark"></i>
</div>

<script>
    const toggle = document.getElementById("toggle-dark");
    const body = document.querySelector("#page-body");

    if (localStorage.getItem("darkMode") === "true") {
        enableDarkMode();
    }

    toggle.addEventListener("click", function() {
        if(body.classList.contains("dark-mode")) {
            disableDarkMode();
        } else {
            enableDarkMode();
        }
    })

    function enableDarkMode() {
        body.classList.add("dark-mode");
        localStorage.setItem("darkMode", "true");
    }

    function disableDarkMode() {
        body.classList.remove("dark-mode");
        localStorage.setItem("darkMode", "false");
    }
</script>
</body>
</html>