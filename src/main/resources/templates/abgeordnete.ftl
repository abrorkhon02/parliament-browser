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
                padding-left: 20px; /* Provide some padding on smaller screens where the navbar might not be as wide or is collapsed */
            }
        }
        /* Ensure the main content is not obscured or overlapped */
        .main-content {
            padding-left: 300px;
            margin-top: 60px; /* Adjust based on your navbar's height */
            z-index: 1;
            position: relative;
        }

        /* Style for each Abgeordnete entry */
        .abgeordnete-entry {
            border: 1px solid #ddd;
            margin-bottom: 20px;
            padding: 15px;
            background-color: #fff;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
        }

        /* Style for the Abgeordnete image */
        .abgeordnete-image img {
            max-width: 100px; /* Adjust based on your preference */
            height: auto;
            border-radius: 50%;
        }

        /* Info section within an Abgeordnete entry */
        .abgeordnete-info {
            margin-left: 120px; /* Adjust so it does not overlap with the image */
        }

        /* Style for the 'Load More' button */
        #load-more-button {
            display: block;
            width: 200px; /* or 100% for full width */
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
    // JavaScript for handling the "load more" functionality
    let currentPage = 1;
    const limit = 10; // Set this to whatever number of items you want per page

    function loadAbgeordnete() {
        fetch('/abgeordneteData?page=' + currentPage + '&limit=' + limit)
            .then(response => response.json())
            .then(abgeordneteData => {
                if (abgeordneteData.length > 0) {
                    // Inside your loadAbgeordnete function, modify the entryHtml construction with concatenations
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
                    // Enable the button if we got 'limit' number of items, else disable
                    $("#load-more-button").prop('disabled', abgeordneteData.length < limit);
                } else {
                    // If no data, disable the button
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

    // Load initial set of Abgeordnete
    loadAbgeordnete();
</script>
</body>
</html>