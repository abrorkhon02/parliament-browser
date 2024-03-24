<!--
   author: Abrorkhon Azimov
-->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Log in to your Account</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }
        .wrapper{
            display: flex;
            flex-direction: row;
            gap: 0;
            width: 100%;
            height: 100%;
            box-sizing: border-box;
        }
        .img-container{
            flex: 1.5;
            background-image: url("https://www.bundestag.de/resource/image/218604/16x9/2340/1318/f895cef3f3880e08aca60d5274a3b8ec/AD19F2121E579DA67B3ACD1726F0A747/abend.jpg");
            background-size: cover;
            background-position: center;
        }
        .login-container {
            flex: 1.2;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            text-align: center;
            padding: 10rem;
            box-sizing: border-box;
        }
        .login-container h1 {
            margin-bottom: 0.6rem;
        }
        form{
            display: flex;
            flex-direction: column;
            width: 30rem;
            box-sizing: border-box;
        }
        input[type="login"],
        input[type="password"] {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
            box-sizing: border-box;
        }
        input[type="submit"] {
            margin-top: 1rem;
            padding: 10px;
            border: none;
            border-radius: 5px;
            background-color: #0044cc;
            color: white;
            font-size: 16px;
            cursor: pointer;
        }
        input[type="submit"]:hover {
            background-color: #003399;
        }
        .error-message {
            color: red;
        }
    </style>
</head>
<body>
<div class="wrapper">
    <div class="login-container">
        <h1>Log in to your Account</h1>
        <p>Welcome back! Use your credentials to log in:</p>
        <form action="/login" method="post">
            <input type="login" id="login" name="login" placeholder="Login" required>
            <input type="password" id="password" name="password" placeholder="Password" required>
            <input type="submit" value="Log in">
            <#if error??>
                <p class="error-message">${error}</p>
            </#if>
        </form>
        <p>Don't have an account? <a href="/create-user">Create one</a></p>
        <p>Or continue as a <a href="/guest-login">Guest</a></p>
    </div>
    <div class="img-container"></div>
</div>
</body>
</html>
