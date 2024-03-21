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
            background-color: #0044cc;
            color: white;
            cursor: pointer;
            border: none;
        }
        button:hover {
            background-color: #003399;
        }
        .section {
            margin-top: 40px;
            padding-left: 500px !important;
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            overflow: auto;
            display: none;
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
            fill: #007bff;
        }
        .axis text {
            font-size: 12px;
        }
        .axis path,
        .axis line {
            fill: none;
            stroke: #000;
            shape-rendering: crispEdges;
        }
        .radar-chart .axis-label {
            fill: #333;
            font-family: Arial, sans-serif;
            font-size: 12px;
        }
        .radar-area {
            fill-opacity: 0.7;
        }
        .radar-area:hover {
            fill-opacity: 0.9;
        }
    </style>
</head>
<body id="page-body">
<#include "topbar.ftl">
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
    function hideAllExceptSunburst() {
        document.querySelectorAll('.section').forEach(function(section) {
            if (section.id !== 'date-selector') {
                section.style.display = 'none';
            }
        });
        document.getElementById('sunburst').style.display = 'block';
    }
    hideAllExceptSunburst();

    document.getElementById('chartType').addEventListener('change', function() {
        document.querySelectorAll('.section').forEach(function(section) {
            if (section.id !== 'date-selector') {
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

    document.getElementById('submit-time-filter').addEventListener('click', function() {
        updateVisualization();
    });

    function updateSunburst(startDate, endDate) {
        console.log("Updating Sunburst diagram for range:" + startDate + "to" + endDate);
    }

    function updateBarChart1(startDate, endDate) {
        console.log("Updating BarChart1 diagram for range:" + startDate + "to" + endDate);
    }

    function updateRadarChart(startDate, endDate) {
        const url = "/sentimentsByDate?start=" + startDate + "&end=" + endDate;

        fetch(url)
            .then(response => response.json())
            .then(data => {
                let sentimentCategories = { positive: 0, neutral: 0, negative: 0 };
                data.forEach(doc => {
                    doc.Sentences.forEach(sentence => {
                        let sentimentValue = parseFloat(sentence.Sentiment);
                        if (sentimentValue > 0.2) sentimentCategories.positive += 1;
                        else if (sentimentValue < -0.2) sentimentCategories.negative += 1;
                        else sentimentCategories.neutral += 1;
                    });
                });

                let radarChartData = Object.keys(sentimentCategories).map(key => {
                    return { axis: key, value: sentimentCategories[key] };
                });

                d3.select("#radar-chart svg").remove();

                drawRadarChart(radarChartData);
            })
            .catch(error => console.error('Error fetching sentiment data:', error));
    }

    function updateBubbleChart(startDate, endDate) {
        const url = "/namedEntitiesByDate?start=" + startDate + "&end=" + endDate;

        fetch(url)
            .then(response => response.json())
            .then(data => {
                let counts = {};
                data.forEach(item => {
                    item.NamedEntities.forEach(entity => {
                        counts[entity] = (counts[entity] || 0) + 1;
                    });
                });

                let bubbleChartData = Object.keys(counts).map(key => ({
                    name: key,
                    value: counts[key]
                })).sort((a, b) => b.value - a.value);

                let topEntities = bubbleChartData.slice(0, 50);

                d3.select("#bubble-chart svg").remove();

                drawBubbleChart(topEntities);
            })
            .catch(error => console.error('Error fetching named entity data:', error));
    }
    function updateBarChart2(startDate, endDate) {
        const url = "/speechesByDate?start=" + startDate + "&end=" + endDate;

        fetch(url)
            .then(response => response.json())
            .then(data => {
                var updatedData = Object.keys(data).map(speakerID => ({
                    speaker: speakerID,
                    speeches: data[speakerID]
                }));

                d3.select("#bar-chart-redenProRedner svg").remove();

                drawBarChartRedenProRedner(updatedData);
            })
            .catch(error => console.error('Error fetching speech data:', error));
    }

    // Sunburst example ------------------------------------------------------------------------------------------------

    let sunburstData = JSON.parse(${categoryDataJson});

    // Your drawSunburstChart function goes here

    function drawSunburstChart(data) {
        const width = 600;
        const height = 600;
        const radius = Math.min(width, height) / 2;

        const svg = d3.select('#sunburst')
            .append('svg')
            .attr('width', width)
            .attr('height', height)
            .append('g')
            .attr('transform', 'translate(' + (width / 2) + ',' + (height / 2) + ')');

        const color = d3.scaleOrdinal(d3.quantize(d3.interpolateRainbow, data.children.length + 1));

        const partition = d3.partition()
            .size([2 * Math.PI, radius]);

        const root = d3.hierarchy(data)
            .sum(d => d.size)
            .sort((a, b) => b.value - a.value);

        partition(root);

        const arc = d3.arc()
            .startAngle(d => d.x0)
            .endAngle(d => d.x1)
            .innerRadius(d => d.y0)
            .outerRadius(d => d.y1);

        // Create a tooltip div
        const tooltip = d3.select("body").append("div")
            .attr("class", "tooltip")
            .style("opacity", 0);

        svg.selectAll('path')
            .data(root.descendants())
            .enter().append('path')
            .attr('d', arc)
            .attr('fill', d => {
                while (d.depth > 1) d = d.parent;
                return color(d.data.name);
            })
            .attr('stroke', 'white')
            // Mouseover event to show the tooltip
            .on('mouseover', function(event, d) {
                tooltip.transition()
                    .duration(200)
                    .style("opacity", .9);
                tooltip.html('Name: ' + d.data.name + '<br>Value: ' + d.value.toFixed(2))
                    .style("left", (event.pageX) + "px")
                    .style("top", (event.pageY - 28) + "px");
            })
            // Mousemove event to make the tooltip follow the cursor
            .on('mousemove', function(event) {
                tooltip.style("left", (event.pageX) + "px")
                    .style("top", (event.pageY - 28) + "px");
            })
            // Mouseout event to hide the tooltip
            .on('mouseout', function() {
                tooltip.transition()
                    .duration(500)
                    .style("opacity", 0);
            });
    }

    drawSunburstChart(sunburstData)

    // Bar-Chart POS example -----------------------------------------------------------------------------------------------

    let POSData = ${posDataJson};

    function drawBarChart(data) {
        const margin = {top: 20, right: 30, bottom: 40, left: 90},
            width = 1200 - margin.left - margin.right,
            height = 600 - margin.top - margin.bottom;

        // Create SVG container
        const svg = d3.select("#bar-chart-POS").append("svg")
            .attr("width", width + margin.left + margin.right)
            .attr("height", height + margin.top + margin.bottom)
            .append("g")
            .attr("transform", "translate(" + margin.left + "," + margin.top + ")");

        // Create x scale
        const x = d3.scaleLinear()
            .domain([0, d3.max(data, d => d.count)])
            .range([0, width]);

        // Create y scale
        const y = d3.scaleBand()
            .range([0, height])
            .domain(data.map(d => d._id))
            .padding(0.1);

        // Append y-axis
        svg.append("g")
            .call(d3.axisLeft(y));

        // Append bars and add hover effects
        svg.selectAll("rect")
            .data(data)
            .enter().append("rect")
            .attr("x", x(0))
            .attr("y", d => y(d._id))
            .attr("width", d => x(d.count))
            .attr("height", y.bandwidth())
            .attr("fill", "#69b3a2")
            .on("mouseover", function(event, d) {
                d3.select(this).attr("fill", "#31708E"); // Change color on hover

                // Show tooltip with count on hover
                d3.select(".tooltip")
                    .style("opacity", 1)
                    .html("Count: " + d.count) // Using string concatenation for tooltip content
                    .style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 10) + "px");
            })
            .on("mouseout", function() {
                d3.select(this).attr("fill", "#69b3a2"); // Reset color when not hovering

                // Hide the tooltip when not hovering
                d3.select(".tooltip").style("opacity", 0);
            });

        // Append x-axis
        svg.append("g")
            .attr("transform", "translate(0," + height + ")")
            .call(d3.axisBottom(x).ticks(5))
            .selectAll("text")
            .attr("transform", "translate(-10,0)rotate(-45)")
            .style("text-anchor", "end");
    }

    drawBarChart(POSData);

    // Radar-Chart example --------------------------------------------------------------------------------------------

    let sentimentData = ${sentimentDataJson};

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

    let radarChartData = Object.keys(sentimentCategories).map(key => {
        return { axis: key, value: sentimentCategories[key] };
    });

    function drawRadarChart(sentimentData) {
        const width = 1200, height = 600;
        const radius = Math.min(width, height) / 2;

        const angleSlice = Math.PI * 2 / sentimentData.length;

        const rScale = d3.scaleLinear()
            .range([0, radius])
            .domain([0, d3.max(sentimentData, d => d.value)]);

        const svg = d3.select("#radar-chart").append("svg")
            .attr("width", width)
            .attr("height", height)
            .append("g")
            .attr("transform", "translate(" + (width / 2) + "," + (height / 2) + ")");

        var tooltip = d3.select("body").append("div")
            .attr("class", "tooltip")
            .style("opacity", 0)
            .style("position", "absolute")
            .style("text-align", "center")
            .style("width", "auto")
            .style("padding", "10px")
            .style("background", "rgba(255, 255, 255, 0.8)")
            .style("border", "1px solid #000")
            .style("border-radius", "5px")
            .style("pointer-events", "none");

        const totalSum = sentimentData.reduce((acc, cur) => acc + cur.value, 0);

        const levels = 5;
        const levelFactor = radius / levels;
        for (let j = 0; j <= levels; j++) {
            let levelGroup = svg.append("g");
            levelGroup.selectAll(".grid-circle")
                .data([1])
                .enter()
                .append("circle")
                .attr("class", "grid-circle")
                .attr("r", levelFactor * j)
                .style("fill", "none")
                .style("stroke", "#CDCDCD")
                .style("stroke-opacity", 0.5)
                .style("stroke-dasharray", "2,2");
        }

        svg.selectAll(".radial-line")
            .data(sentimentData)
            .enter()
            .append("line")
            .attr("x1", 0)
            .attr("y1", 0)
            .attr("x2", (d, i) => rScale(rScale.domain()[1]) * Math.cos(angleSlice * i - Math.PI/2))
            .attr("y2", (d, i) => rScale(rScale.domain()[1]) * Math.sin(angleSlice * i - Math.PI/2))
            .attr("class", "radial-line")
            .style("stroke", "grey")
            .style("stroke-width", "1px");

        const radarLine = d3.radialLine()
            .curve(d3.curveLinearClosed)
            .radius(d => rScale(d.value))
            .angle((d, i) => i * angleSlice);

        svg.selectAll(".radar-area")
            .data([sentimentData])
            .enter()
            .append("path")
            .attr("class", "radar-area")
            .attr("d", radarLine)
            .style("fill", "#1a75ff")
            .style("fill-opacity", 0.3)
            .style("stroke", "#002db3")
            .style("stroke-width", 2)
            .on('mouseover', function(event, d) {
                tooltip.transition().duration(200).style("opacity", 1);
                let tooltipHtml = "Values:<br/>";
                d.forEach(data => {
                    const percentage = ((data.value / totalSum) * 100).toFixed(2); // Calculate percentage
                    tooltipHtml += data.axis + ": " + percentage + "%<br/>";
                });
                tooltip.html(tooltipHtml)
                    .style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 10) + "px");
            })
            .on('mouseout', function() {
                tooltip.transition().duration(500).style("opacity", 0);
            });

        svg.selectAll(".axis-label")
            .data(sentimentData)
            .enter().append("text")
            .attr("class", "axis-label")
            .attr("x", (d, i) => rScale(rScale.domain()[1] * 1.1) * Math.cos(angleSlice * i - Math.PI/2))
            .attr("y", (d, i) => rScale(rScale.domain()[1] * 1.1) * Math.sin(angleSlice * i - Math.PI/2))
            .text(d => d.axis)
            .style("text-anchor", "middle")
            .attr("font-size", "12px");
    }

    drawRadarChart(radarChartData);

    // Bubble Chart example ------------------------------------------------------------------------------------------

    const namedEntitiesData = ${namedEntitiesDataJson}

    function drawBubbleChart(bubbleChartData) {
        const width = 1200, height = 600;

        d3.select("#bubble-chart svg").remove();

        const svg = d3.select("#bubble-chart").append("svg")
            .attr("width", width)
            .attr("height", height)
            .attr("class", "bubble");

        const bubble = d3.pack()
            .size([width, height])
            .padding(1.5);

        const nodes = d3.hierarchy({children: bubbleChartData})
            .sum(d => d.value);

        const bubbleData = bubble(nodes).descendants();

        const tooltip = d3.select('body').selectAll('.tooltip').data([0]).join('div')
            .attr('class', 'tooltip')
            .style('opacity', 0)
            .style('position', 'absolute')
            .style('text-align', 'center')
            .style('width', '120px')
            .style('height', 'auto')
            .style('padding', '2px')
            .style('font', '12px sans-serif')
            .style('background', 'lightsteelblue')
            .style('border-radius', '8px')
            .style('pointer-events', 'none');

        const bubbles = svg.selectAll(".bubble")
            .data(bubbleData.filter(d => !d.children))
            .enter().append("g")
            .attr("transform", d => "translate(" + d.x + "," + d.y + ")");

        bubbles.append("circle")
            .attr("r", d => d.r)
            .attr("fill", "steelblue")
            .on('mouseover', (event, d) => {
                tooltip.transition().duration(200).style("opacity", .9);
                tooltip.html("Entity: " + d.data.name + "<br/>Count: " + d.data.value)
                    .style("left", (event.pageX) + "px")
                    .style("top", (event.pageY - 28) + "px");
            })
            .on('mousemove', (event, d) => {
                tooltip.style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 10) + "px");
            })
            .on('mouseout', () => {
                tooltip.transition().duration(500).style("opacity", 0);
            });

        bubbles.append("text")
            .attr("dy", ".3em")
            .style("text-anchor", "middle")
            .text(d => d.data.name.substring(0, d.r / 3));
    }

    let counts = {};
    namedEntitiesData.forEach(item => {
        item.NamedEntities.forEach(entity => {
            counts[entity] = (counts[entity] || 0) + 1;
        });
    });

    let bubbleChartData = Object.keys(counts).map(key => ({
        name: key,
        value: counts[key]
    })).sort((a, b) => b.value - a.value);

    let topEntities = bubbleChartData.slice(0, 50);

    drawBubbleChart(topEntities);

    // Bar Chart Reden Pro Redner--------------------------------------------------------------------------------------

    var speechCountData = ${speechDataJson};

    var formattedData = Object.keys(speechCountData).map(function(key) {
        return {
            speaker: key,
            speeches: speechCountData[key].count,
            imageUrl: speechCountData[key].imageUrl || null
        };
    });

    function drawBarChartRedenProRedner(data) {
        var margin = {top: 20, right: 20, bottom: 70, left: 40},
            width = 1200 - margin.left - margin.right,
            height = 600 - margin.top - margin.bottom;

        var defaultPlaceholderImageUrl = "https://www.shutterstock.com/image-vector/man-silhouette-icon-question-mark-260nw-192704537.jpg"; // Update this path

        var svg = d3.select("#bar-chart-redenProRedner").append("svg")
            .attr("width", width + margin.left + margin.right)
            .attr("height", height + margin.top + margin.bottom)
            .append("g")
            .attr("transform", "translate(" + margin.left + "," + margin.top + ")");

        var x = d3.scaleBand().rangeRound([0, width]).padding(0.1),
            y = d3.scaleLinear().rangeRound([height, 0]);

        x.domain(data.map(function(d) { return d.speaker; }));
        y.domain([0, d3.max(data, function(d) { return d.speeches; })]);

        var tooltip = d3.select("body").append("div")
            .attr("class", "tooltip")
            .style("opacity", 0)
            .style("position", "absolute")
            .style("text-align", "center")
            .style("width", "120px")
            .style("height", "auto")
            .style("padding", "2px")
            .style("font", "12px sans-serif")
            .style("background", "lightsteelblue")
            .style("border", "0px")
            .style("border-radius", "8px")
            .style("pointer-events", "none");

        svg.selectAll(".bar")
            .data(data)
            .enter().append("rect")
            .attr("class", "bar")
            .attr("x", function(d) { return x(d.speaker); })
            .attr("width", x.bandwidth())
            .attr("y", function(d) { return y(d.speeches); })
            .attr("height", function(d) { return height - y(d.speeches); })
            .on('mouseover', function(event, d) {
                var imageUrlToShow = d.imageUrl ? d.imageUrl : defaultPlaceholderImageUrl;

                var tooltipHtml = "ID: " + d.speaker + "<br/>Speeches: " + d.speeches;
                tooltipHtml += "<br/><img src='" + imageUrlToShow + "' alt='Image' style='width:100px;height:auto;'>";

                tooltip.html(tooltipHtml)
                    .style("left", (event.pageX + 10) + "px")
                    .style("top", (event.pageY - 28) + "px")
                    .transition().duration(200).style("opacity", .9);
            })
            .on('mouseout', function() {
                tooltip.transition().duration(500).style("opacity", 0);
            });

        svg.append("g")
            .attr("transform", "translate(0," + height + ")")
            .call(d3.axisBottom(x));

        svg.append("g")
            .call(d3.axisLeft(y));
    }

    drawBarChartRedenProRedner(formattedData);

</script>
</html>