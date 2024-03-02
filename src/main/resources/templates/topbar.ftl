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
            box-sizing: border-box;
            font-family: "Poppins", sans-serif;
        }

        .topbar {
            top: 0;
            background: white;
            color: #222222;
            box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
            padding: 10px 20px;
            display: flex;
            justify-content: space-between; /* Adjusted to space-between */
            align-items: center;
            height: 75px;
            position: relative; /* Ensure the topbar is positioned */
        }

        /* Add a pseudo-element for spacing */
        .topbar::before {
            content: '';
            display: block;
        }

        .user-profile {
            display: flex;
            align-items: center;
            cursor: pointer;
            margin-right: 10px;
            margin-bottom: 10px;
        }

        h1  {
            flex-grow: 1; /* Allows the title to take up flex space */
            position: absolute;
            left: 30%;
        }
    </style>
</head>
<body>
<div class="topbar">
    <h1>Title</h1>
    <div class="user-profile" onclick="location.href='';">
        <i class="fa-solid fa-user-tie"></i>
    </div>
</div>
</body>
</html>