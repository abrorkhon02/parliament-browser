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

        body, html {
            height: 100%;
            margin: 0;
            background: #EBEEF2;
        }

        .main-content {
            padding: 2rem 2rem 0 20rem;

        }

        .content-wrapper{
            display: flex;
            flex-direction: column;
            gap:1rem;
            background: #fff;
            padding: 2rem;
            border-radius: 10px;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
        }

        .abgeordnete-entry, .content {
            margin-bottom: 5px;
        }

        .abgeordnete-entry {
            display: flex;
            align-items: center;
            justify-content: space-between;
            background-color: #fff;
            padding: 15px;
            border-radius: 10px;
            margin-bottom: 10px;
            box-shadow: rgba(0, 0, 0, 0.09) 0px 3px 12px;
        }

        .content {
            padding: 18px;
            display: none;
            overflow: hidden;
            background-color: #f9f9f9;
            margin-bottom: 10px;
            animation: slideDown 0.3s ease-out;
            box-shadow: rgba(0, 0, 0, 0.08) 0px 4px 12px;
        }

        .abgeordnete-list{
            display: flex;
            flex-direction: column;
            gap: 0.3rem;
        }

        .abgeordnete-content {
            display: flex;
            align-items: center;
            flex-grow: 1;
        }

        .collapsible {
            padding:1rem 1.2rem;;
            margin-left: 20px;
            cursor: pointer;
            background: none;
            border: none;
            transition: all ease-in-out 0.3s ;
        }

        @keyframes slideDown {
            from {
                opacity: 0;
                transform: translateY(-20px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .abgeordnete-image img {
            width: 100px;
            height: 100px;
            border-radius: 50%;
            object-fit: cover;
        }

        .abgeordnete-info {
            margin-left: 20px;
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

        .active, .collapsible:hover {
            background-color: #ccc;
        }
    </style>
</head>
<body>
<#include "navbar.ftl">
<#include "topbar.ftl">
<div class="main-content">
    <div class="content-wrapper">
    <h2>Abgeordnete</h2>
    <div class="abgeordnete-list" id="abgeordnete-list">
    </div>
    <button id="load-more-button">Load More</button>
    </div>
</div>
<script>
    /**
     * @author Kai Zhang
     * */
    $(document).ready(function() {
        let currentPage = 1;
        const limit = 10;
        const defaultPlaceholderImageUrl = "https://www.shutterstock.com/image-vector/man-silhouette-icon-question-mark-260nw-192704537.jpg";

        function loadAbgeordnete() {
            fetch('/abgeordneteData?page=' + currentPage + '&limit=' + limit)
                .then(response => response.json())
                .then(abgeordneteData => {
                    if (abgeordneteData.length > 0) {
                        abgeordneteData.forEach(function(abgeordnete) {
                            var detailHtml = '<p>Geburtsdatum: ' + (abgeordnete.geburtsdatum ? new Date(abgeordnete.geburtsdatum).toLocaleDateString() : 'Unbekannt') + '</p>' +
                                '<p>Geburtsort: ' + (abgeordnete.geburtsort ? abgeordnete.geburtsort : 'Unbekannt') + '</p>' +
                                '<p>Beruf: ' + (abgeordnete.beruf ? abgeordnete.beruf : 'Unbekannt') + '</p>' +
                                '<p>Akademischer Titel: ' + (abgeordnete.akademischertitel ? abgeordnete.akademischertitel : 'Keiner') + '</p>' +
                                '<p>Religion: ' + (abgeordnete.religion ? abgeordnete.religion : 'Unbekannt') + '</p>' +
                                '<p>Vita: ' + (abgeordnete.vita ? abgeordnete.vita : 'Nicht verfügbar') + '</p>' +
                                '<p>Partei: ' + (abgeordnete.partei ? abgeordnete.partei : 'Unbekannt') + '</p>';

                            if(abgeordnete.fraktionen && abgeordnete.fraktionen.length > 0) {
                                detailHtml += '<h4>Fraktionen:</h4><ul>';
                                abgeordnete.fraktionen.forEach(function(fraktion) {
                                    detailHtml += '<li>' + fraktion.name + '</li>';
                                });
                                detailHtml += '</ul>';
                            }

                            if(abgeordnete.wahlperioden && abgeordnete.wahlperioden.length > 0) {
                                detailHtml += '<h4>Wahlperioden:</h4><ul>';
                                abgeordnete.wahlperioden.forEach(function(wp) {
                                    var von = wp.von ? new Date(wp.von).toLocaleDateString() : 'Unbekannt';
                                    var bis = wp.bis ? new Date(wp.bis).toLocaleDateString() : 'Unbekannt';
                                    detailHtml += '<li>WP: ' + wp.wp + ' (von: ' + von + ', bis: ' + bis + ', Mandatsart: ' + wp.mandatsart + ')</li>';
                                });
                                detailHtml += '</ul>';
                            }

                            var entryHtml =
                                '<div class="abgeordnete-entry">' +
                                '<div class="abgeordnete-content">' +
                                '<div class="abgeordnete-image">' +
                                '<img src="' + (abgeordnete.imageUrl ? abgeordnete.imageUrl : defaultPlaceholderImageUrl) + '" alt="Abgeordnete Bild">' +
                                '</div>' +
                                '<div class="abgeordnete-info">' +
                                '<h3>' + abgeordnete.name + ' ' + abgeordnete.firstName + '</h3>' +
                                '<p>ID: ' + abgeordnete.ID + '</p>' +
                                '</div>' +
                                '</div>' +
                                '<button type="button" class="collapsible"><i class="fa-solid fa-caret-down"></i></button>' +
                                '</div>' +
                                '<div class="content">' + detailHtml + '</div>';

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

        $(document).on('click', '.collapsible', function() {
            this.classList.toggle("active");
            var content = $(this).parent().next('.content')[0];
            if (content.style.display === "block") {
                content.style.display = "none";
            } else {
                content.style.display = "block";
            }
        });

        $('#load-more-button').on('click', function() {
            currentPage++;
            loadAbgeordnete();
        });

        loadAbgeordnete();
    });
</script>
</body>
</html>