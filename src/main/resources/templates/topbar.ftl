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

        .search-bar {
            position: relative;
            background-color: #f9f9f9;
            padding: 0 10px;
            border-radius: 20px;
            width: 15rem;
        }

        #searchForm{
            display: flex;
            align-items: center;
            flex-direction: row;
            padding: 0;
            border:none;
        }

        #searchInput {
            border: none;
            background-color: transparent;
            padding: 8px 10px;
            width: 100%;
            margin:0;
        }

        .search-bar button{
            margin: 0 !important;}


        .search-bar i {
            color: #aaa;
            cursor: pointer;
            transition: all ease-in-out 0.3s;
        }

        .search-bar i:hover{
            color: #313131;

        }

        .search-bar input:focus {
            outline: none;
        }

        .user-profile {
            display: flex;
            align-items: center;
            cursor: pointer;
        }

        .user-profile a {
            width: auto;
        }

        .user-profile i {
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
    <div class="search-bar">
        <form id="searchForm">
            <input type="text" id="searchInput" placeholder="Search..." name="search">
            <button type="submit" style="border: none; background: transparent;">
                <i class="fa-solid fa-magnifying-glass search"></i>
            </button>
        </form>
    </div>
    <div class="user-profile" onclick="location.href='/my-profile';">
        <a href="/my-profile">
            <i class="fa-solid fa-user-tie"></i>
        </a>
    </div>
</div>
<script>
    document.getElementById('searchForm').addEventListener('submit', function(e) {
        e.preventDefault();
        const searchTerm = document.getElementById('searchInput').value;
        window.location.href = '/searchResults?search=' + encodeURIComponent(searchTerm);
    });

    document.addEventListener('keypress', function(event) {
        const searchInput = document.getElementById('searchInput');
        if (['INPUT', 'TEXTAREA', 'SELECT'].includes(document.activeElement.tagName)) {
            return;
        }
        searchInput.focus();
        searchInput.value += event.key;
    });
</script>
</body>
<script>
    /**
     * @author Kai Zhang
     * */
</script>
</html>
