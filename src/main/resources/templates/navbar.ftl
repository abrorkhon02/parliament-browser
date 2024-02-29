<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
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
            --primary-color: #F1F4F8;
            --secondary-color: #222222;
        }

        body {
            background: var(--primary-color);
            color: var(--secondary-color);
            transition: 0.8s;
            background-repeat: no-repeat;
            background-size: contain;
            background-size: 50vh;
            background-position: center;
            height: 80vh;
        }

        body.dark-mode {
            background: var(--secondary-color);
            color: var(--primary-color);
            transition: 0.8s;
            background-repeat: no-repeat;
            background-size: contain;
            background-size: 50vh;
            background-position: center;
            height: 80vh;
        }

        #toggle-dark {
            font-size: 30px;
            cursor: pointer;
            margin-left: 15px;
            margin-bottom: 15px;
            transform: translate(-50%, -50%);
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

    </style>
</head>

<body id="page-body">
<br>
<nav>
    <ul>
        <li>
            <a href="home" class="logo">
                <img src="data:image/png;base64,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" alt="nav-bars">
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