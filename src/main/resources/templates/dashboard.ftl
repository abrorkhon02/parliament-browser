<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <script src="https://d3js.org/d3.v6.min.js"></script>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 0;
            background-color: #f4f4f4;
        }
        .selectors-container {
            display: flex;
            align-items: end;
            justify-content: space-around;
            margin-bottom: 20px;
            padding-left: 12%;
            padding-top: 30px;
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
            background-color: #007bff;
            color: white;
            cursor: pointer;
            border: none;
        }
        button:hover {
            background-color: #0056b3;
        }
        .section {
            margin-top: 40px;
            padding-left: 500px !important;
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            overflow: auto; /* Enables scrolling within the section if content exceeds max-height */
            display: none; /* Hide sections initially */
        }
        .tooltip {
            position: absolute;
            text-align: center;
            width: auto;
            height: auto;
            padding: 2px;
            font: 12px sans-serif;
            background: lightsteelblue;
            border: 0px;
            border-radius: 8px;
            pointer-events: none;
        }
        .bar {
            fill: #007bff; /* Change the color of bars to match the button */
        }
        .axis text {
            font-size: 12px; /* Adjust font size for better readability */
        }
        .axis path,
        .axis line {
            fill: none;
            stroke: #000;
            shape-rendering: crispEdges;
        }
    </style>
</head>
<body id="page-body">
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
            case 'bar-chart-POS':
                updateBarChart1(startDate, endDate);
                break;
            case 'radar-chart':
                updateRadarChart(startDate, endDate);
                break;
            case 'bubble-chart':
                updateBubbleChart(startDate, endDate);
                break;
            case 'bar-chart-redenProRedner':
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

    // Bar-Chart example -----------------------------------------------------------------------------------------------

    // Radar-Chart example --------------------------------------------------------------------------------------------

    // Assuming sentimentData is an array of objects structured as shown in your example
    let sentimentData = ${sentimentDataJson}; // This should be replaced by the actual function call that fetches data

    // Categorize sentiments
    let sentimentCategories = { positive: 0, neutral: 0, negative: 0 };
    sentimentData.forEach(doc => {
        doc.Sentences.forEach(sentence => {
            let sentimentValue = parseFloat(sentence.Sentiment);
            if (sentimentValue > 0.2) {
                sentimentCategories.positive += 1;
            } else if (sentimentValue < -0.2) {
                sentimentCategories.negative += 1;
            } else {
                sentimentCategories.neutral += 1;
            }
        });
    });

    // Convert to format suitable for radar chart
    let radarChartData = Object.keys(sentimentCategories).map(key => {
        return { axis: key, value: sentimentCategories[key] };
    });

    // Function to draw the radar chart
    function drawRadarChart(sentimentData) {
        const width = 400,
            height = 400,
            radius = Math.min(width, height) / 2;

        const svg = d3.select("#radar-chart").append("svg")
            .attr("width", width)
            .attr("height", height)
            .append("g")
            .attr("transform", 'translate(' + (width / 2) + ',' + (height / 2) + ')');

        const angleSlice = Math.PI * 2 / sentimentData.length;

        // Radar chart scales
        const rScale = d3.scaleLinear()
            .domain([0, d3.max(sentimentData, d => d.value)]) // Use the max value in your data as the domain
            .range([0, radius]);

        // Create the radar chart path
        const radarLine = d3.lineRadial()
            .curve(d3.curveLinearClosed)
            .radius(d => rScale(d.value))
            .angle((d,i) => i * angleSlice);

        // Append the radar chart
        svg.append("path")
            .datum(sentimentData)
            .attr("d", radarLine)
            .attr("fill", "steelblue")
            .attr("fill-opacity", 0.1)
            .attr("stroke", "steelblue")
            .attr("stroke-width", 2);

        // Add labels for each sentiment category
        sentimentData.forEach((d, i) => {
            svg.append("text")
                .attr("x", (rScale(d3.max(sentimentData, d => d.value)) + 10) * Math.sin(angleSlice * i))
                .attr("y", (rScale(d3.max(sentimentData, d => d.value)) + 10) * Math.cos(angleSlice * i))
                .attr("text-anchor", "middle")
                .text(d.axis);
        });
    }

    // Draw the radar chart
    drawRadarChart(radarChartData);

    // Bubble Chart example ------------------------------------------------------------------------------------------

    const namedEntitiesData = ${namedEntitiesDataJson}

    function drawBubbleChart(namedEntitiesData) {
        const width = 960,
            height = 500;

        const svg = d3.select("#bubble-chart").append("svg")
            .attr("width", width)
            .attr("height", height)
            .attr("class", "bubble");

        const bubble = d3.pack(namedEntitiesData)
            .size([width, height])
            .padding(1.5);

        const nodes = d3.hierarchy({children: namedEntitiesData})
            .sum(d => d.value);

        const bubbleData = bubble(nodes).descendants();

        const bubbles = svg.selectAll(".bubble")
            .data(bubbleData)
            .enter()
            .filter(d => !d.children)
            .append("g")
            .attr("transform", function(d) { return "translate(" + d.x + "," + d.y + ")"; });


        bubbles.append("circle")
            .attr("r", d => d.r)
            .attr("fill", "steelblue");

        bubbles.append("text")
            .attr("dy", ".3em")
            .style("text-anchor", "middle")
            .text(d => d.data.name);
    }

    let counts = {};
    namedEntitiesData.forEach(item => {
        item.NamedEntities.forEach(entity => {
            counts[entity] = (counts[entity] || 0) + 1;
        });
    });

    // Convert to array suitable for bubble chart
    let bubbleChartData = Object.keys(counts).map(key => ({
        name: key,
        value: counts[key]
    }));

    drawBubbleChart(bubbleChartData);

    // Bar Chart Reden Pro Redner--------------------------------------------------------------------------------------

    var speechCountData = ${speechDataJson};

    var formattedData = Object.keys(speechCountData).map(function(key) {
        return { speaker: key, speeches: speechCountData[key] };
    });

    function drawBarChartRedenProRedner(data) {
        var margin = {top: 20, right: 20, bottom: 70, left: 40},
            width = 960 - margin.left - margin.right,
            height = 500 - margin.top - margin.bottom; // Adjusted for better spacing

        var svg = d3.select("#bar-chart-redenProRedner").append("svg")
            .attr("width", width + margin.left + margin.right)
            .attr("height", height + margin.top + margin.bottom)
            .append("g")
            .attr("transform", "translate(" + margin.left + "," + margin.top + ")");

        var x = d3.scaleBand()
            .range([0, width])
            .padding(0.1);

        var y = d3.scaleLinear()
            .range([height, 0]);

        // Assuming 'data' is already in the required format
        x.domain(data.map(function(d) { return d.speaker; }));
        y.domain([0, d3.max(data, function(d) { return d.speeches; })]);

        svg.selectAll(".bar")
            .data(data)
            .enter().append("rect")
            .attr("class", "bar")
            .attr("x", function(d) { return x(d.speaker); })
            .attr("width", x.bandwidth())
            .attr("y", function(d) { return y(d.speeches); })
            .attr("height", function(d) { return height - y(d.speeches); })
            .attr("rx", 5) // Rounded corners
            .attr("ry", 5)
            .on('mouseover', function(event, d) {
                // Tooltip functionality remains unchanged
            })
            .on('mouseout', function(d) {
                // Tooltip functionality remains unchanged
            });

        svg.append("g")
            .attr("transform", "translate(0," + height + ")")
            .call(d3.axisBottom(x))
            .selectAll("text")
            .style("text-anchor", "end")
            .attr("dx", "-.8em")
            .attr("dy", ".15em")
            .attr("transform", "rotate(-65)");

        svg.append("g")
            .call(d3.axisLeft(y));
    }

    drawBarChartRedenProRedner(formattedData)

</script>
</html>