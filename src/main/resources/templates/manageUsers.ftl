<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Panel - User Management</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css"
          integrity="sha512-z3gLpd7yknf1YoNbCzqRKc4qyor8gaKU1qmn+CShxbuBusANI9QpRohGBreCFkKxLhei6S9CQXFEbbKuqLg0DA=="
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
    <style>
        body, html {
            height: 100%;
            margin: 0;
            font-family: "Poppins", sans-serif;
            background: #EBEEF2;
        }

        h1, h2 {
            color: #333;
            text-align: center;
            padding: 0 20px;
        }

        .main-content {
            display: flex;
            flex-direction: column;
            align-items:flex-start;
            padding-top: 5rem;
            padding-left: 20rem;
            gap:2rem;
        }

        .users-table{
            margin-top:2rem;
        }
        table {
            border-collapse: collapse;
            margin: 25px 0;
            font-size: 0.9em;
            border-radius: 5px 5px 0 0;
            overflow: hidden;
            box-shadow: 0 0 20px rgba(0,0,0,0.15);
        }

        table thead tr {
            background-color: #009879;
            color: #ffffff;
            text-align: left;
        }

        table th, table td {
            padding: 12px 15px;
        }

        table tbody tr {
            border-bottom: 1px solid #dddddd;
        }

        table tbody tr:nth-of-type(even) {
            background-color: #f3f3f3;
        }

        table tbody tr:last-of-type {
            border-bottom: 2px solid #009879;
        }

        h2{
            margin-bottom: 1rem;
        }

        form input[type="text"], form input[type="password"], form select {
            padding: 5px;
            margin-right: 10px;
            font-size: 0.8em;
        }

        form input[type="submit"] {
            padding: 5px 10px;
            color: #fff;
            background-color: #009879;
            border: none;
            border-radius: 3px;
            cursor: pointer;
            font-size: 0.8em;
        }

        form input[type="submit"]:hover {
            background-color: #007961;
        }

        form.delete input{
            margin-top:0.5rem;
            background-color: #aa0303;
        }
        form.delete input:hover{
            background-color: #ce0000;
        }

        .error-message {
            color: red;
            font-size: 0.9rem;
            margin-top: 1rem;
            text-align: center;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="new-user">
    <h2>Add New User</h2>
    <form action="/admin/add-user" method="post">
        <input type="text" name="login" placeholder="Login" required>
        <input type="password" name="password" placeholder="Password" required>
        <select name="role">
            <option value="ADMIN">Admin</option>
            <option value="MANAGER">Manager</option>
            <option value="USER">User</option>
        </select>
        <input type="submit" value="Add User">
    </form>
    </div>
    <section class="users-table">
        <h2>Existing Users</h2>
        <#if users??>
            <table>
                <thead>
                <tr>
                    <th>Login</th>
                    <th>Role</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <#list users as user>
                    <tr>
                        <td>${user.login}</td>
                        <td>${user.role}</td>
                        <td>
                            <form class="update" action="/admin/update-user/${user.id}" method="post">
                                <input type="text" name="login" value="${user.login}" required>
                                <input type="password" name="password" placeholder="New Password">
                                <select name="role">
                                    <option value="ADMIN" <#if user.role == 'ADMIN'>selected</#if>>Admin</option>
                                    <option value="MANAGER" <#if user.role == 'MANAGER'>selected</#if>>Manager</option>
                                    <option value="USER" <#if user.role == 'USER'>selected</#if>>User</option>
                                </select>
                                <input type="submit" value="Update">
                            </form>
                            <form class="delete" action="/admin/delete-user/${user.id}" method="post">
                                <input type="submit" value="Delete">
                            </form>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        <#else>
            <p>No users found.</p>
        </#if>
    </section>
</div>
</body>
</html>
