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
            text-align: left;
        }

        .main-content {
            display: flex;
            flex-direction: column;
            align-items:flex-start;
            padding-top: 2rem;
            padding-left: 17.5rem;
            gap:2rem;
        }
        .content-wrapper{
            margin-left:4rem;
            padding: 2rem 3rem;
            background:#fff;
            overflow-y: auto;
            box-shadow: rgba(50, 50, 105, 0.15) 0px 2px 5px 0px, rgba(0, 0, 0, 0.05) 0px 1px 1px 0px;
            border-radius: 10px;
        }

        .users-table {
            margin-top: 1rem;
            overflow-y: auto;
            max-height: 30rem;
            width: 55rem;
        }

        .new-user{
            margin-bottom: 2rem;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin: 25px 0;
            font-size: 0.9em;
            border-radius: 5px 5px 0 0;
            overflow: hidden;
            box-shadow: 0 0 20px rgba(0,0,0,0.15);
        }

        table thead tr {
            background-color: #999da1;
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
            border-bottom: 2px solid #999da1;
        }

        form.user-add{
            margin-top:1rem;
            display: flex;
            flex-direction: column;
            gap: 0.2rem;
        }
        form input[type="text"], form input[type="password"], form select {
            padding: 10px;
            margin: 10px 0;
            border: 1px solid #ccc;
            border-radius: 5px;
        }

        form input[type="submit"] {
            color: #fff;
            background-color: #0044cc;
            border: none;
            padding: 10px;
            border-radius: 5px;
            cursor: pointer;
            font-size: 0.8em;
        }

        form input[type="submit"]:hover {
            background-color: #2a61d0;
        }

        form.delete input{
            margin-top:0.5rem;
            background-color: #aa0303;
        }
        form.delete input:hover{
            background-color: #ce0000;
        }

        .actions {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        form.update, form.delete {
            display: inline-flex;
            align-items: center;
            gap: 5px;
            margin: 0;
        }

        form.update input[type="text"],
        form.update select,
        form.update input[type="submit"],
        form.delete input[type="submit"] {
            margin: 0;
            font-size: 0.9em;
        }
        .error-message {
            color: red;
            font-size: 0.9rem;
            margin-top: 1rem;
            text-align: center;
        }

        .success-message {
            margin-top: 1rem;
            color: #28a745;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="content-wrapper">
    <div class="new-user">
    <h2>Add New User</h2>
    <form class="user-add" action="/admin/add-user" method="post">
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
        <h2>Existing Users</h2>
    <section class="users-table">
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
                            <div class="actions">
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
                            </div>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        <#else>
            <p>No users found.</p>
        </#if>
    </section>
        <#if success??>
            <p class="success-message">${success}</p>
        </#if>
        <#if error??>
        <p class="error-message">${error}</p>
            </div>
        </#if>
    </div>
</div>
<script>
    document.addEventListener('DOMContentLoaded', (event) => {
        const updateForms = document.querySelectorAll('.update');

        updateForms.forEach(form => {
            const inputs = form.querySelectorAll('input[type="text"], input[type="password"], select');
            const updateButton = form.querySelector('input[type="submit"]');

            updateButton.disabled = true;

            inputs.forEach(input => {
                input.addEventListener('change', () => {
                    updateButton.disabled = false;
                });
            });
        });
    });
</script>
</body>
</html>
