<!--
   author: Abrorkhon Azimov
-->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
    <style>
        body, html {
            height: 100%;
            margin: 0;
            font-family: "Poppins", sans-serif;
            background: var(--primary-color);
        }

        .main-content {
            display: flex;
            flex-direction: column;
            height: calc(100vh - 75px);
            background: #EBEEF2;
            box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            border-radius: 8px;
            padding: 2rem 2rem 0 20rem;
        }

        .profile-container {
            width: 100%;
            max-width: 800px;
            padding: 2rem;
            background: #fff;
            border-radius: 10px;
            display: flex;
            flex-direction: column;
            box-shadow: rgba(50, 50, 105, 0.15) 0px 2px 5px 0px, rgba(0, 0, 0, 0.05) 0px 1px 1px 0px;
            gap: 1rem;
        }

        form {
            display: flex;
            flex-direction: column;
            gap: 15px;
        }

        input[type="password"], input[type="submit"] {
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
            width: 100%;
        }

        input[type="submit"] {
            border: none;
            background-color: #0044cc;
            color: white;
            cursor: pointer;
            transition: background-color 0.3s;
        }

        input[type="submit"]:hover {
            background-color: #003399;
        }

        .error-message {
            color: red;
            font-size: 0.9rem;
            margin-top: 1rem;
        }

        .success-message{
            color:green;
            font-size: 0.9rem;
            margin-top: 1rem;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="profile-container">
        <h2>Profile Information</h2>
        <p>Login: <strong>${user!""}</strong></p>
        <p>Role: <strong>${role!"Guest"}</strong></p>
        <form action="/change-password" method="post">
            <input type="password" id="currentPassword" name="currentPassword" placeholder="Current Password" required>
            <input type="password" id="newPassword" name="newPassword" placeholder="New Password" required>
            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm New Password" required>
            <input type="submit" value="Change Password">
        </form>
        <#if success??>
            <p class="success-message">${success}</p>
        </#if>
        <#if error??>
            <p class="error-message">${error}</p>
        </#if>
    </div>
</div>
</body>

</html>