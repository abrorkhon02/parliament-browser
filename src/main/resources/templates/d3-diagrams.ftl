<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${title}</title>
    <script src="https://d3js.org/d3.v6.min.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 20px;
            background-color: #F1F4F8;
        }
        .selectors-container {
            display: flex;
            align-items: end;
            justify-content: space-around;
            margin-bottom: 20px;
            padding-left: 12%;
        }
        .selector, .date-selector {
            display: flex;
            flex-direction: column;
            margin-right: 10px;
        }
        .date-selector {
            display: flex;
            flex-direction: row;
            align-items: end;
        }
        .date-selector > div {
            margin-right: 10px;
        }
        label {
            font-size: 14px;
            margin-bottom: 5px;
        }
        select, input, button {
            padding: 8px;
            border: 1px solid #ccc;
            border-radius: 5px;
            font-size: 14px;
        }
        button {
            background-color: #3086FF;
            color: white;
            cursor: pointer;
            border: none;
        }
        button:hover {
            background-color: #0056b3;
        }
        .section {
            padding-left: 200px;
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            max-height: 600px; /* Adjust based on your content */
            overflow: auto; /* Enables scrolling within the section if content exceeds max-height */
            display: none; /* Hide sections initially */
        }
        h1 {
            font-size: 24px;
            color: #333;
        }
    </style>
</head>
<body id="page-body">
<#include "navbar.ftl">
<div class="selectors-container">
    <div class="selector">
        <label for="chartType">Choose a chart:</label>
        <select name="chartType" id="chartType">
            <option value="sunburst">Sunburst (Topics)</option>
            <option value="bar-chart-POS">Bar Chart (POS)</option>
            <option value="radar-chart">Radar Chart (Sentiments)</option>
            <option value="bubble-chart">Bubble Chart (Named Entities)</option>
            <option value="bar-chart-redenProRedner">Bar Chart (Häufigkeit der Reden pro Redner)</option>
        </select>
    </div>
    <div class="date-selector">
        <div>
            <label for="start-date">Start Date:</label>
            <input type="date" id="start-date" name="start-date">
        </div>
        <div>
            <label for="end-date">End Date:</label>
            <input type="date" id="end-date" name="end-date">
        </div>
        <button id="submit-time-filter">Submit</button>
    </div>
</div>
<div id="sunburst" class="section"><h1>Topics</h1></div>
<div id="bar-chart-POS" class="section"><h1>POS</h1></div>
<div id="radar-chart" class="section"><h1>Sentiments</h1></div>
<div id="bubble-chart" class="section"><h1>Named Entities</h1></div>
<div id="bar-chart-redenProRedner" class="section"><h1>Häufigkeit der Reden pro Redner</h1></div>

</body>
<script>
    // Hide all diagrams except for the Sunburst diagram on initial load
    function hideAllExceptSunburst() {
        document.querySelectorAll('.section').forEach(function(section) {
            if (section.id !== 'date-selector') { // Keep the date-selector visible
                section.style.display = 'none';
            }
        });
        document.getElementById('sunburst').style.display = 'block';
    }
    hideAllExceptSunburst();

    document.getElementById('chartType').addEventListener('change', function() {
        document.querySelectorAll('.section').forEach(function(section) {
            if (section.id !== 'date-selector') { // Keep the date-selector visible
                section.style.display = 'none';
            }
        });
        var selectedChart = this.value;
        document.getElementById(selectedChart).style.display = 'block';
    });

    function updateVisualization() {
        var startDate = document.getElementById('start-date').value;
        var endDate = document.getElementById('end-date').value;
        var selectedChart = document.getElementById('chartType').value;

        console.log("Updating" + selectedChart + "with data from" + startDate + "to" + endDate);
        switch(selectedChart) {
            case 'sunburst':
                updateSunburst(startDate, endDate);
                break;
            case 'sunburst':
                updateBarChart1(startDate, endDate);
                break;
            case 'sunburst':
                updateRadarChart(startDate, endDate);
                break;
            case 'sunburst':
                updateBubbleChart(startDate, endDate);
                break;
            case 'sunburst':
                updateBarChart2(startDate, endDate);
                break;
        }
    }

    // Attach an event listener to the submit button
    document.getElementById('submit-time-filter').addEventListener('click', function() {
        updateVisualization();
    });

    function updateSunburst(startDate, endDate) {
        // Placeholder: Implement the logic to update the Sunburst diagram
        console.log("Updating Sunburst diagram for range:" + startDate + "to" + endDate);
    }

    function updateBarChart1(startDate, endDate) {
        // Placeholder: Implement the logic to update the Sunburst diagram
        console.log("Updating BarChart1 diagram for range:" + startDate + "to" + endDate);
    }

    function updateRadarChart(startDate, endDate) {
        // Placeholder: Implement the logic to update the Sunburst diagram
        console.log("Updating RadarChart diagram for range:" + startDate + "to" + endDate);
    }

    function updateBubbleChart(startDate, endDate) {
        // Placeholder: Implement the logic to update the Sunburst diagram
        console.log("Updating BubbleChart diagram for range:" + startDate + "to" + endDate);
    }

    function updateBarChart2(startDate, endDate) {
        // Placeholder: Implement the logic to update the Sunburst diagram
        console.log("Updating BarChart2 diagram for range:" + startDate + "to" + endDate);
    }

    // Sunburst example ------------------------------------------------------------------------------------------------
    var data = {
        "name": "Root",
        "children": [
            {
                "name": "Category 1",
                "children": [
                    {"name": "Subcategory A", "value": 100},
                    {"name": "Subcategory B", "value": 50}
                ]
            },
            {
                "name": "Category 2",
                "children": [
                    {"name": "Subcategory C", "value": 75},
                    {"name": "Subcategory D", "value": 25}
                ]
            }
        ]
    };

    var width = 480;
    var height = 480;
    var radius = Math.min(width, height) / 2;

    var svg = d3.select('#sunburst').append('svg')
        .attr('width', width)
        .attr('height', height)
        .append('g')
        .attr('transform', 'translate(' + width / 2 + ',' + height / 2 + ')');

    var root = d3.hierarchy(data).sum(function(d) { return d.value; });

    var partition = d3.partition()
        .size([2 * Math.PI, radius]);

    partition(root);

    var arc = d3.arc()
        .startAngle(function(d) { return d.x0; })
        .endAngle(function(d) { return d.x1; })
        .innerRadius(function(d) { return d.y0; })
        .outerRadius(function(d) { return d.y1; });

    var path = svg.selectAll('path')
        .data(root.descendants())
        .enter().append('path')
        .attr('display', function(d) { return d.depth ? null : 'none'; })
        .attr('d', arc)
        .style('stroke', '#fff')
        .style('fill', function(d) { return d.children ? 'wheat' : '#ffaa00'; })
        .on('mouseover', function(d) {
            d3.select(this).style('fill', '#cccccc');
        })
        .on('mouseout', function(d) {
            d3.select(this).style('fill', function(d) { return d.children ? 'wheat' : '#ffaa00'; }); // Revert color on mouse out

        });

    svg.selectAll('text')
        .data(root.descendants().filter(function(d) { return d.depth && d.x1 - d.x0 > 0.03; })) // Filter small segments
        .enter().append('text')
        .attr("transform", function(d) {
            var x = (d.x0 + d.x1) / 2 * 180 / Math.PI;
            var y = (d.y0 + d.y1) / 2;
            return "rotate(" + (x - 90) + ")translate(" + y + ",0)" + (x < 180 ? "" : "rotate(180)");
        })
        .attr("dy", "0.35em")
        .text(function(d) { return d.data.name; })
        .style("text-anchor", function(d) { return (d.x0 + d.x1) / 2 < Math.PI ? "start" : "end"; })
        .style("font-size", "10px");

    // Bar-Chart example -----------------------------------------------------------------------------------------------
    var data = [
        {category: "Category A", value: 30},
        {category: "Category B", value: 80},
        {category: "Category C", value: 45},
        {category: "Category D", value: 60},
        {category: "Category E", value: 40},
        {category: "Category F", value: 70}
    ];

    var barWidth = 500;
    var barHeight = 300;
    var margin = {top: 20, right: 30, bottom: 40, left: 90};
    var chartWidth = barWidth - margin.left - margin.right;
    var chartHeight = barHeight - margin.top - margin.bottom;

    // Create SVG for bar chart
    var barSvg = d3.select('#bar-chart-POS').append('svg')
        .attr('width', barWidth)
        .attr('height', barHeight)
        .append('g')
        .attr('transform', 'translate(' + margin.left + ',' + margin.top + ')');

    // Set the scales
    var x = d3.scaleLinear()
        .domain([0, d3.max(data, function(d) { return d.value; })])
        .range([0, chartWidth]);

    var y = d3.scaleBand()
        .range([0, chartHeight])
        .padding(0.1)
        .domain(data.map(function(d) { return d.category; }));

    // Add bars
    barSvg.selectAll(".bar")
        .data(data)
        .enter().append("rect")
        .attr("class", "bar")
        .attr("y", function(d) { return y(d.category); })
        .attr("height", y.bandwidth())
        .attr("x", 0)
        .attr("width", function(d) { return x(d.value); })
        .style("fill", "#69b3a2")
        .on('mouseover', function(event, d) {
            d3.select(this).style('fill', '#cccccc'); // Change color on hover
        })
        .on('mouseout', function(d) {
            d3.select(this).style('fill', '#69b3a2');
        });

    // Add the Y Axis
    barSvg.append("g")
        .call(d3.axisLeft(y));

    // Add the X Axis
    barSvg.append("g")
        .attr("transform", "translate(0," + chartHeight + ")")
        .call(d3.axisBottom(x));

    // Radar-Chart example --------------------------------------------------------------------------------------------
    var radarData = [
        {axis: "Dimension A", value: 0.6},
        {axis: "Dimension B", value: 0.8},
        {axis: "Dimension C", value: 0.5}
    ];

    var radarWidth = 300,
        radarHeight = 300,
        radius = Math.min(radarWidth, radarHeight) / 2,
        levels = 5, // Number of concentric circles
        factor = 1, // Scaling factor for radar chart
        factorLegend = 0.85;

    var radarSvg = d3.select('#radar-chart').append('svg')
        .attr('width', radarWidth)
        .attr('height', radarHeight)
        .append('g')
        .attr('transform', 'translate(' + radarWidth / 2 + ',' + radarHeight / 2 + ')');

    // Draw concentric circles
    for(var j = 0; j < levels; j++) {
        var levelFactor = radius * ((j + 1) / levels);
        radarSvg.selectAll('.levels')
            .data([1]) // Dummy data for circle
            .enter()
            .append('svg:circle')
            .attr('r', levelFactor)
            .attr('class', 'grid-circle')
            .style('fill', '#CDCDCD')
            .style('stroke', '#CDCDCD')
            .style('fill-opacity', 0.1)
            .style('stroke-opacity', 0.8);
    }

    // Calculate the angle for each axis
    var angleSlice = Math.PI * 2 / radarData.length;

    // Draw the radar chart axes
    var axisGrid = radarSvg.append('g').attr('class', 'axisWrapper');
    radarData.forEach(function(d, i) {
        var angle = angleSlice * i;
        var lineCoords = polarToCartesian(angle, radius);
        var labelCoords = polarToCartesian(angle, radius * factorLegend);

        // Draw axis line
        axisGrid.append('line')
            .attr('x1', 0)
            .attr('y1', 0)
            .attr('x2', lineCoords.x)
            .attr('y2', lineCoords.y)
            .attr('class', 'line')
            .style('stroke', 'black')
            .style('stroke-width', '1px');

        // Draw axis label
        axisGrid.append('text')
            .attr('x', labelCoords.x)
            .attr('y', labelCoords.y)
            .attr('class', 'legend')
            .style('font-family', 'sans-serif')
            .style('font-size', '10px')
            .attr('text-anchor', 'middle')
            .attr('dy', '0.35em')
            .text(d.axis);
    });

    // Function to convert polar coordinates to cartesian
    function polarToCartesian(angle, distance) {
        return {
            x: Math.cos(angle) * distance,
            y: Math.sin(angle) * distance
        };
    }

    // Bubble Chart example ------------------------------------------------------------------------------------------

    // Sample data for bubble chart
    var bubbleData = [
        {name: "Entity A", value: 30},
        {name: "Entity B", value: 80},
        {name: "Entity C", value: 45},
        {name: "Entity D", value: 60},
        {name: "Entity E", value: 20},
        {name: "Entity F", value: 0}
    ];

    var bubbleWidth = 480,
        bubbleHeight = 480;

    var bubbleSvg = d3.select('#bubble-chart').append('svg')
        .attr('width', bubbleWidth)
        .attr('height', bubbleHeight)
        .append('g')
        .attr('transform', 'translate(' + bubbleWidth / 2 + ',' + bubbleHeight / 2 + ')');

    // Create a scale for your bubble sizes
    var scaleRadius = d3.scaleSqrt()
        .domain([0, d3.max(bubbleData, function(d) { return d.value; })])
        .range([0, 50]); // Adjust the range based on your bubble sizes

    // Create a simulation for positioning bubbles
    var simulation = d3.forceSimulation(bubbleData)
        .force('charge', d3.forceManyBody().strength(5))
        .force('center', d3.forceCenter(0, 0))
        .force('collision', d3.forceCollide().radius(function(d) {
            return scaleRadius(d.value);
        }))
        .on('tick', ticked);

    function ticked() {
        var u = bubbleSvg
            .selectAll('circle')
            .data(bubbleData);

        u.enter()
            .append('circle')
            .attr('r', function(d) { return scaleRadius(d.value); })
            .merge(u)
            .attr('cx', function(d) { return d.x; })
            .attr('cy', function(d) { return d.y; })
            .style('fill', d => d.value > 0 ? '#69b3a2' : '#ccc')
            .style('stroke', 'black')
            .style('stroke-width', '1px')
            // Adding hover effects
            .on('mouseover', function(event, d) {
                d3.select(this)
                    .style('stroke', '#cccccc')
                    .style('stroke-width', '2px'); // Highlight the bubble border on hover

                // Optionally, display a tooltip
                bubbleSvg.append("text")
                    .attr('x', d.x)
                    .attr('y', d.y - scaleRadius(d.value) - 10) // Adjust position based on your needs
                    .attr("class", "hover-label")
                    .text(d.name + ": " + d.value)
                    .style('text-anchor', 'middle');
            })
            .on('mouseout', function(d) {
                d3.select(this)
                    .style('stroke', 'black')
                    .style('stroke-width', '1px'); // Revert bubble border to original on mouse out

                // Remove the tooltip
                bubbleSvg.select(".hover-label").remove();
            });

        u.exit().remove();
    }
</script>
</html>