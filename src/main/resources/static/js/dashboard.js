// Wait for the HTML document to be fully loaded before running the script
document.addEventListener('DOMContentLoaded', () => {

    const profile = document.getElementById('profileDropdown');
    // --- Part 1: Your original code for the notification icon ---
    const notif = document.querySelector('.notifications');
    if (notif) {
        notif.setAttribute('role', 'button');
        notif.setAttribute('tabindex', '0');
        notif.addEventListener('keydown', function (e) {
            if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                notif.classList.add('active');
                setTimeout(() => notif.classList.remove('active'), 250);
                // In the future, you could open a dropdown panel here
            }
        });
    }

    // --- Part 2: New code to fetch and display announcements ---
    fetchAndDisplayAnnouncements();
    loadChartData();
});


/**
 * Fetches announcements from the API and displays them on the page.
 */
async function fetchAndDisplayAnnouncements() {
    const container = document.getElementById('alerts-container');
    // The full URL to your Spring Boot backend's endpoint
    const apiUrl = 'https://agrotech-y6s1.onrender.com/announcements';

    try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const announcements = await response.json();

        const allAnnouncementsHtml = []; // 1. Create an empty array

        announcements.forEach(announcement => {
            const alertDetails = getAlertDetails(announcement.type);
            const alertTime = new Date(announcement.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

            const announcementHtml = `
                <div class="alert-row ${alertDetails.className}">
                    <div class="alert-icon"><i class="${alertDetails.iconClass}"></i></div>
                    <div class="alert-content">
                        <strong>${announcement.title}</strong>
                        <div class="alert-text">${announcement.message}</div>
                    </div>
                    <div class="alert-time">${alertTime}</div>
                </div>
            `;
            
            // 2. Add the HTML to the array instead of the DOM
            allAnnouncementsHtml.push(announcementHtml);
        });

        // 3. Now, build the final HTML
        if (allAnnouncementsHtml.length > 0) {
            // Join all individual alerts into one string
            const listHtml = allAnnouncementsHtml.join('');

            // Create the final structure with the duplicated list
            const finalHtml = `
                <div class="alerts-wrapper">
                    <div class="alerts-list-group">${listHtml}</div>
                    <div class="alerts-list-group">${listHtml}</div>
                </div>
            `;

            // 4. Add the complete, wrapped content to the container once
            container.innerHTML = finalHtml;
        } else {
            // Handle no announcements
            container.innerHTML = '<p class="alert-info">No notifications right now.</p>';
        }
    } catch (error) {
        console.error('Failed to fetch announcements:', error);
        container.innerHTML = '<p class="alert-critical">Could not load announcements.</p>';
    }
}

/**
 * A helper function to map the notification type from your API
 * to the correct CSS class and Font Awesome icon.
 * @param {string} type - The notification type (e.g., "CRITICAL", "WARNING", "INFO")
 * @returns {object} - An object with className and iconClass
 */
function getAlertDetails(type) {
    switch (type.toUpperCase()) {
        case 'WEATHER':
            return { className: 'alert-critical', iconClass: 'fa-solid fa-triangle-exclamation' };
        case 'GOVERNMENT':
            return { className: 'alert-warning', iconClass: 'fa-solid fa-exclamation-circle' };
        case 'PEST ALERT':
        default:
            return { className: 'alert-info', iconClass: 'fa-solid fa-circle-info' };
    }
}

document.addEventListener('DOMContentLoaded', () => {
    fetchWeather();
  });

  function fetchWeather() {
    // 1. Get the user's current location
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(onSuccess, onError);
    } else {
      console.error('Geolocation is not supported by this browser.');
      updateWeatherError('Location N/A');
    }
  }

  function onSuccess(position) {
  const lat = position.coords.latitude;
  const lon = position.coords.longitude;
  
  const apiKey = 'd2984ab342c76f91a5c44fba918c4e1e'; 
  const apiUrl = `https://api.agromonitoring.com/agro/1.0/weather/forecast?lat=${lat}&lon=${lon}&appid=${apiKey}`;

  fetch(apiUrl)
    .then(response => {
      if (!response.ok) {
        throw new Error('Weather data not available.');
      }
      return response.json();
    })
    .then(data => {
      // 1. Process the API response (we take the first forecast item)
      if (data && data.length > 0) {
        
        // --- 1. Update the MAIN card (Current Weather) ---
        const currentForecast = data[0];
        const tempK = currentForecast.main.temp;
        const iconCode = currentForecast.weather[0].icon;
        const tempC = (tempK - 273.15).toFixed(0);
        const faIconClass = mapIconToFontAwesome(iconCode);
        updateWeatherCard(tempC, faIconClass); // (Existing function)

        // --- 2. Process the FULL list for the daily outlook ---
        const dailySummary = processDailyForecast(data);

        // --- 3. Display the new daily outlook ---
        displayDailyForecast(dailySummary);

      } else {
        throw new Error('No forecast data returned.');
      }
    })
    .catch(error => {
      console.error('Error fetching weather:', error);
      updateWeatherError('Data N/A');
    });
}

  // Callback function for geolocation error
  function onError(error) {
    console.error('Error getting location:', error.message);
    updateWeatherError('Location N/A');
  }

  /**
   * Updates the weather card elements in the DOM.
   * @param {string} temp - The temperature in Celsius.
   * @param {string} iconClass - The Font Awesome icon class (e.g., 'fa-sun').
   */
  function updateWeatherCard(temp, iconClass) {
    const tempElement = document.querySelector('.weather-card .temp');
    const iconElement = document.querySelector('.weather-card .weather-visual i');

    if (tempElement) {
      tempElement.textContent = `${temp}°C`;
    }
    
    if (iconElement) {
      // Replaces all existing classes with the new ones
      iconElement.className = `fa-solid ${iconClass}`;
    }
  }

  /**
   * Updates the card to show an error state.
   * @param {string} message - The error message to display.
   */
  function updateWeatherError(message) {
    const tempElement = document.querySelector('.weather-card .temp');
    if (tempElement) {
      tempElement.textContent = message;
      tempElement.style.fontSize = '1.5rem'; // Make error text smaller
    }
  }

  /**
   * Maps Agromonitoring (OpenWeatherMap) icon codes to Font Awesome classes.
   * @param {string} iconCode - The icon code from the API (e.g., '01d', '04n').
   * @returns {string} The corresponding Font Awesome class.
   */
  function mapIconToFontAwesome(iconCode) {
    const iconMap = {
      '01d': 'fa-sun',           // clear sky day
      '01n': 'fa-moon',          // clear sky night
      '02d': 'fa-cloud-sun',     // few clouds day
      '02n': 'fa-cloud-moon',    // few clouds night
      '03d': 'fa-cloud',         // scattered clouds
      '03n': 'fa-cloud',
      '04d': 'fa-cloud-meatball', // broken clouds
      '04n': 'fa-cloud-meatball',
      '09d': 'fa-cloud-showers-heavy', // shower rain
      '09n': 'fa-cloud-showers-heavy',
      '10d': 'fa-cloud-sun-rain', // rain day
      '10n': 'fa-cloud-moon-rain', // rain night
      '11d': 'fa-cloud-bolt',    // thunderstorm
      '11n': 'fa-cloud-bolt',
      '13d': 'fa-snowflake',     // snow
      '13n': 'fa-snowflake',
      '50d': 'fa-smog',          // mist
      '50n': 'fa-smog'
    };
    // Return the matching icon or a default 'question mark' icon if not found
    return iconMap[iconCode] || 'fa-circle-question';
  }

  /**
 * Processes the 3-hour forecast list into a daily summary.
 * @param {Array} data - The full forecast data array from the API.
 * @returns {Array} An array of objects, one for each day.
 */
function processDailyForecast(data) {
  const dailyData = {};

  // Loop through each 3-hour item
  for (const item of data) {
    const date = new Date(item.dt * 1000);
    const dayKey = date.toISOString().split('T')[0]; // "YYYY-MM-DD"

    // If this is the first time we see this day, initialize it
    if (!dailyData[dayKey]) {
      dailyData[dayKey] = {
        dayName: date.toLocaleDateString('en-US', { weekday: 'short' }),
        tempLow: item.main.temp_min,
        tempHigh: item.main.temp_max,
        totalRain: 0,
        icons: []
      };
    }

    // Update the daily values
    dailyData[dayKey].tempLow = Math.min(dailyData[dayKey].tempLow, item.main.temp_min);
    dailyData[dayKey].tempHigh = Math.max(dailyData[dayKey].tempHigh, item.main.temp_max);
    
    // Add rainfall if it exists for this 3-hour block
    if (item.rain && item.rain['3h']) {
      dailyData[dayKey].totalRain += item.rain['3h'];
    }
    
    // Collect all icons for the day
    dailyData[dayKey].icons.push(item.weather[0].icon);
  }

  // Convert the dailyData object into an array and clean up the values
  const dailySummary = Object.values(dailyData).map(day => {
    return {
      dayName: day.dayName,
      // Convert from Kelvin to Celsius and round
      tempLow: (day.tempLow - 273.15).toFixed(0),
      tempHigh: (day.tempHigh - 273.15).toFixed(0),
      // Round rain to one decimal place
      totalRain: day.totalRain.toFixed(1),
      // Get the most important icon for the day
      icon: getDominantDailyIcon(day.icons)
    };
  });

  // The API gives 5 days, but sometimes this spans 6 calendar days.
  // We'll take the first 5 days for a clean "5-Day Forecast".
  return dailySummary.slice(0, 5);
}

// === ADD THIS NEW FUNCTION ===
/**
 * Injects the 5-day forecast into the HTML.
 * @param {Array} dailySummary - The processed array from processDailyForecast.
 */
function displayDailyForecast(dailySummary) {
  const container = document.getElementById('forecast-outlook-list');
  if (!container) return; // Exit if the container isn't on the page

  container.innerHTML = ''; // Clear any old data

  for (const day of dailySummary) {
    // Get the Font Awesome icon class (uses your existing function)
    const faIcon = mapIconToFontAwesome(day.icon);

    const listItem = document.createElement('li');
    listItem.innerHTML = `
      <span class="outlook-day">${day.dayName}</span>
      <i class="outlook-icon fa-solid ${faIcon}"></i>
      <span class="outlook-temp">${day.tempHigh}° / ${day.tempLow}°</span>
      <span class="outlook-rain">
        <i class="fa-solid fa-tint"></i> ${day.totalRain} mm
      </span>
    `;
    container.appendChild(listItem);
  }
}

// === ADD THIS NEW HELPER FUNCTION ===
/**
 * Finds the "most important" weather icon for a given day.
 * (e.g., if it rains for only 3 hours, that's the icon we want to show)
 * @param {Array} icons - An array of icon codes (e.g., ['01d', '02d', '10d'])
 * @returns {string} The single most "severe" icon code.
 */
function getDominantDailyIcon(icons) {
  // We define the "severity" priority
  const priority = ['11d', '11n', // 1. Thunderstorm
                    '09d', '09n', // 2. Shower Rain
                    '10d', '10n', // 3. Rain
                    '13d', '13n', // 4. Snow
                    '50d', '50n', // 5. Mist
                    '04d', '04n', // 6. Broken Clouds
                    '03d', '03n', // 7. Scattered Clouds
                    '02d', '02n'  // 8. Few Clouds
                   ];
  
  for (const iconCode of priority) {
    if (icons.includes(iconCode)) {
      return iconCode; // Return the highest priority icon found
    }
  }

  return icons[0] || '01d'; // Default to the first icon, or clear sky
}

async function loadChartData() {

    // Define a key to store our data in sessionStorage
    const cacheKey = 'cropSuitabilityData';

    try {
        // --- 1. CHECK CACHE FIRST ---
        // Try to get the data from sessionStorage
        const cachedData = sessionStorage.getItem(cacheKey);

        if (cachedData) {
            // --- 2. CACHE HIT: Data was found ---
            console.log("Loading chart data from cache...");
            const apiChartData = JSON.parse(cachedData); // Parse the stored JSON string
            buildChart(apiChartData); // Build the chart immediately
            return; // Stop here, don't fetch from API
        }

        // --- 3. CACHE MISS: No data found, fetch from API ---
        console.log("Fetching new chart data from API...");
        const response = await fetch('https://agrocli-aiservice-python.onrender.com/api/analysis/crop-suitability');
        
        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`Failed to fetch chart data: ${response.status} - ${errorText}`);
        }
        
        const apiChartData = await response.json();

        // --- 4. SAVE TO CACHE ---
        // Save the new data to sessionStorage as a string
        sessionStorage.setItem(cacheKey, JSON.stringify(apiChartData));

        // --- 5. BUILD THE CHART ---
        buildChart(apiChartData);

    } catch (error) {
        console.error('Error loading chart:', error);
        const chartElement = document.getElementById('cropChart');
        if (chartElement) {
            chartElement.parentElement.innerHTML = `<p style="color:red;">Could not load chart data. See console for details.</p>`;
        }
    }
}

/**
 * This new function contains your original chart-building logic.
 * We call this either with cached data or new API data.
 * @param {object} apiChartData - The JSON data from the API.
 */
function buildChart(apiChartData) {
    const chartLabels = apiChartData.locations;
    const chartDatasets = apiChartData.crops.map(crop => ({
        label: crop.name,
        data: crop.suitability,
        backgroundColor: crop.color,
        borderColor: crop.color.replace('0.7', '1'),
        borderWidth: 1
    }));

    const ctx = document.getElementById('cropChart').getContext('2d');

    new Chart(ctx, {
        type: 'bar',
        data: {
            labels: chartLabels,
            datasets: chartDatasets
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'Suitability / Market Demand Index'
                    }
                },
                x: {
                     title: {
                        display: true,
                        text: 'Your Farm Locations'
                    }
                }
            },
            plugins: {
                tooltip: {
                    mode: 'index',
                    intersect: false
                },
                legend: {
                    position: 'bottom',
                }
            }
        }
    });
}

tsParticles.load("tsparticles", {
    background: { color: { value: "transparent" } },
    fpsLimit: 60,
    particles: {
      number: { value: 150 },
      color: { value: "#ffdd00" },
      move: { speed: 1, direction: "none", outModes: "bounce" },
      size: { value: { min: 2, max: 4 } },
      opacity: { value: 0.9 },
      move: {
        enable: true,
        speed: 25,
        direction: "bottom",
        straight: true,
        outModes: "out"
      }
    },
    detectRetina: true
  });

// --- Add this new function to your script ---
    async function loadUserProfile() {
        const userNameElement = document.getElementById('profileUserName');
        const userEmailElement = document.getElementById('profileUserEmail');
        try {
            // 1. Call your Spring Boot /users/me endpoint
            const response = await fetch('/users/me', {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            if (!response.ok) {
                // This happens if the cookie is expired or invalid
                userNameElement.textContent = 'Error loading profile';
                userEmailElement.textContent = 'Please log in again.';
                return;
            }

            // 2. Get the User JSON object from the response
            const user = await response.json();

            // 3. Populate the dropdown with the real data
            userNameElement.textContent = user.name; 
            userEmailElement.textContent = user.phone;

        } catch (error) {
            console.error('Failed to fetch user profile:', error);
            userNameElement.textContent = 'Could not connect';
        }
    }

    document.addEventListener('DOMContentLoaded', () => {
    const profileToggle = document.getElementById('profileToggle');
    const profileDropdown = document.getElementById('profileDropdown');

    if (profileToggle && profileDropdown) {
        profileToggle.addEventListener('click', (event) => {
            event.stopPropagation(); // Prevent the click from immediately bubbling up to the document
            profileDropdown.classList.toggle('hidden'); // Toggle the 'hidden' class
            loadUserProfile(); // Load user profile data when dropdown is opened
        });

        // Close the dropdown if the user clicks anywhere outside of it
        document.addEventListener('click', (event) => {
            if (!profileDropdown.contains(event.target) && !profileToggle.contains(event.target)) {
                profileDropdown.classList.add('hidden'); // Hide the dropdown
            }
        });
    }
});

document.addEventListener('DOMContentLoaded', () => {
    
    // ... (your other code for profileToggle, loadUserProfile, etc.) ...

    const logoutButton = document.getElementById('logoutButton');

    if (logoutButton) {
        logoutButton.addEventListener('click', async (event) => {
            event.preventDefault(); // Stop the <a> tag from navigating

            try {
                // 1. Call your Spring Boot logout endpoint
                const response = await fetch('/users/logout', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    }
                });

                if (response.ok) {
                    // 2. SUCCESS: Redirect to the login page
                    console.log('Logged out successfully.');
                    window.location.href = '/login.html'; // Or just '/'
                } else {
                    // Handle errors if needed
                    console.error('Logout failed.');
                }

            } catch (error) {
                console.error('Error during logout:', error);
            }
        });
    }

});