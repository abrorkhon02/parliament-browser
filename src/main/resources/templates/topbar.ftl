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
            height: 75px;
            position: relative;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .user-profile {
            display: flex;
            align-items: center;
            cursor: pointer;

        }
        .user-profile a{
            width: auto;
        }

        i{
            height: 50px;
            width: 50px;
        }

        .user-welcome  {
            padding-left: 20.5rem;
        }
    </style>
</head>
<body>
<div class="topbar">
    <div class="user-welcome">
        <h1>
            <#if user??>
                Hi ${user}! 👋
            <#else>
                Welcome!
            </#if>
        </h1>
    </div>
    <div class="user-profile" onclick="location.href='/my-profile';">
        <a href="/my-profile">
            <i class="fa-solid fa-user-tie"></i>
        </a>
    </div>
</div>
</body>
<script>
    /**
     * @author Kai Zhang
     * */
</script>
</html>