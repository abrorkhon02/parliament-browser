<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Abgeordnete Page</title>
    <!-- ... include your CSS and other head tags ... -->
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
            display: flex; /* Updated */
            align-items: center; /* Ensure vertical alignment */
            border: 1px solid #ddd;
            margin-bottom: 20px;
            padding: 15px;
            background-color: #fff;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }
        .abgeordnete-image img {
            width: 100px; /* Fixed width */
            height: 100px; /* Fixed height */
            border-radius: 50%;
            object-fit: cover; /* Ensure the image covers the area */
        }
        .abgeordnete-info {
            margin-left: 20px; /* Adjusted for spacing between image and info */
        }
        #load-more-button {
            display: block;
            width: 200px;
            margin: 20px auto;
            padding: 10px;
            background-color: #007bff;
            color: white;
            border: none;
            border-radius: 5px;
            cursor: pointer;
        }
        #load-more-button:hover {
            background-color: #0056b3;
        }
        .collapsible {
            color: #444;
            cursor: pointer;
            border: none;
            text-align: left;
            outline: none;
            font-size: 15px;
            transition: 0.4s;
        }

        .active, .collapsible:hover {
            background-color: #ccc;
        }

        .content {
            padding: 0 18px;
            display: none;
            overflow: hidden;
            background-color: #f9f9f9;
        }
    </style>
</head>
<body>
<!-- Your existing navbar and topbar content -->
<#include "navbar.ftl">
<#include "topbar.ftl">
<!-- Main content -->
<div class="main-content">
    <h2>Abgeordnete</h2>
    <br>
    <div class="abgeordnete-list" id="abgeordnete-list">
        <!-- Abgeordnete entries will be inserted here by JavaScript -->
    </div>
    <!-- Load more button -->
    <button id="load-more-button">Load More</button>
    <br>
</div>
<script>
    $(document).ready(function() {
        let currentPage = 1;
        const limit = 10; // Set this to whatever number of items you want per page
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

                            // Handling lists (e.g., Fraktionen, Wahlperioden)
                            if(abgeordnete.fraktionen && abgeordnete.fraktionen.length > 0) {
                                detailHtml += '<h4>Fraktionen:</h4><ul>';
                                abgeordnete.fraktionen.forEach(function(fraktion) {
                                    detailHtml += '<li>' + fraktion.name + '</li>'; // Assuming 'name' is a key in your fraktion objects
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
                                '<div class="abgeordnete-image">' +
                                '<img src="' + (abgeordnete.imageUrl ? abgeordnete.imageUrl : defaultPlaceholderImageUrl) + '" alt="Abgeordnete Bild">' +
                                '</div>' +
                                '<div class="abgeordnete-info">' +
                                '<h3>' + abgeordnete.name + ' ' + abgeordnete.firstName + '</h3>' +
                                '<p>ID: ' + abgeordnete.ID + '</p>' +
                                '<button type="button" class="collapsible"><i class="fa-solid fa-caret-down"></i></button>' +
                                '<div class="content">' + detailHtml +
                                '</div>' +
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

        $(document).on('click', '.collapsible', function() {
            this.classList.toggle("active");
            var content = this.nextElementSibling;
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

        // Load the initial set of Abgeordnete
        loadAbgeordnete();
    });
</script>
</body>
</html>