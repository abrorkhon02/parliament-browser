<!--
   author: Abrorkhon Azimov
-->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Create User</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
            background-color: #F1F4F8;
        }
        .register-container {
            text-align: center;
            padding: 9rem 15rem;
            max-width: 20rem;
            background-color: #fff;
            border-radius: 5px;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
        }
        .register-container h1 {
            margin-bottom: 20px;
        }
        form {
            display: flex;
            flex-direction: column;
        }
        input[type="text"],
        input[type="password"], select {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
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
        a {
            color: #0044cc;
            text-decoration: none;
        }
        a:hover {
            text-decoration: underline;
        }
        .error-message {
            color: red;
            margin-top: 10px;
        }
    </style>
</head>
<body>
<div class="register-container">
    <h1>Create a new User</h1>
    <form action="/user-add" method="post">
        <input type="text" id="login" name="login" placeholder="Username" required>
        <input type="password" id="password" name="password" placeholder="Password" required>
        <select name="role" required>
            <option value="user">User</option>
            <option value="editor">Manager (Editor)</option>
            <option value="admin">Admin</option>
        </select>
        <input type="submit" value="Create User">
    </form>
    <#if error??>
        <p class="error-message">${error}</p>
    </#if>
    <p>Already have an account? <a href="/login">Login here</a>.</p>
</div>

</body>
</html>
