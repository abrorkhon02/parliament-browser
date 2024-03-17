<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Abgeordnete Page</title>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
    <style>
        @media only screen and (max-width: 768px) {
            body {
                padding-left: 20px;
            }
        }
        .main-content {
            padding-left: 300px;
            margin-top: 60px;
            z-index: 1;
            position: relative;
        }

        .abgeordnete-entry {
            border: 1px solid #ddd;
            margin-bottom: 20px;
            padding: 15px;
            background-color: #fff;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }

        .abgeordnete-image img {
            max-width: 100px;
            height: auto;
            border-radius: 50%;
        }

        .abgeordnete-info {
            margin-left: 120px;
        }

        #load-more-button {
            display: block;
            width: 200px;
            margin: 20px auto;
            padding: 10px;
            background-color: #0044cc;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }

        #load-more-button:hover {
            background-color: #003399;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <h2>Abgeordnete</h2>
    <br>
    <div class="abgeordnete-list" id="abgeordnete-list">
    </div>
    <button id="load-more-button">Load More</button>
    <br>
</div>
<script>
    let currentPage = 1;
    const limit = 10;

    function loadAbgeordnete() {
        fetch('/abgeordneteData?page=' + currentPage + '&limit=' + limit)
            .then(response => response.json())
            .then(abgeordneteData => {
                if (abgeordneteData.length > 0) {
                    abgeordneteData.forEach(function(abgeordnete) {
                        var wahlperiodenHtml = '<ul>';
                        abgeordnete.wahlperioden.forEach(function(wp) {
                            var vonDate = wp.von ? new Date(wp.von).toLocaleDateString() : 'n/a';
                            var bisDate = wp.bis ? new Date(wp.bis).toLocaleDateString() : 'n/a';
                            wahlperiodenHtml += '<li>WP: ' + wp.wp + ' (von: ' + vonDate + ', bis: ' + bisDate + ', Mandatsart: ' + wp.mandatsart + ')</li>';
                        });
                        wahlperiodenHtml += '</ul>';

                        var entryHtml =
                            '<div class="abgeordnete-entry">' +
                            '<div class="abgeordnete-image">' +
                            '<img src="" alt="Bild von ' + abgeordnete.name + ' ' + abgeordnete.firstName + '">' +
                            '</div>' +
                            '<div class="abgeordnete-info">' +
                            '<h3>' + abgeordnete.name + ' ' + abgeordnete.firstName + '</h3>' +
                            '<p>Geburtsdatum: ' + (abgeordnete.geburtsdatum ? new Date(abgeordnete.geburtsdatum).toLocaleDateString() : '') + ' - ' + 'ID: ' +abgeordnete.ID + '</p>' +
                            '<p>Partei: ' + abgeordnete.partei + '</p>' +
                            '<ul>' + wahlperiodenHtml + '</ul>' +
                            '<span class="status active">Active</span>' +
                            '</div>' +
                            '</div>';

                        $('#abgeordnete-list').append(entryHtml);
                    });
                    $("#load-more-button").prop('disabled', abgeordneteData.length < limit);
                } else {
                    $("#load-more-button").prop('disabled', true);
                }
            })
            .catch(error => {
                console.error('Error:', error);
                $("#load-more-button").prop('disabled', true);
            });
    }

    $('#load-more-button').on('click', function() {
        currentPage++;
        loadAbgeordnete();
    });
    loadAbgeordnete();
</script>
</body>
</html>