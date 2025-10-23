  // /* ---------------------------
  //    Farm Health Doughnut Chart
  //    --------------------------- */
  // const farmCtx = document.getElementById('farmHealthChart');
  // if (farmCtx) {
  //   // Create doughnut chart showing 82% health
  //   const farmHealthChart = new Chart(farmCtx, {
  //     type: 'doughnut',
  //     data: {
  //       labels: ['Healthy', 'Not Healthy'],
  //       datasets: [{
  //         data: [82, 18],
  //         backgroundColor: ['#4CAF50', '#E6E6E6'],
  //         hoverBackgroundColor: ['#388E3C', '#dcdcdc'],
  //         borderWidth: 0
  //       }]
  //     },
  //     options: {
  //       cutout: '72%', // hollow center
  //       responsive: true,
  //       maintainAspectRatio: false,
  //       plugins: {
  //         tooltip: {
  //           enabled: true,
  //           callbacks: {
  //             label: function (context) {
  //               const label = context.label || '';
  //               const value = context.parsed ?? context.raw;
  //               return `${label}: ${value}%`;
  //             }
  //           }
  //         },
  //         legend: { display: false }
  //       }
  //     }
  //   });
  // }


// Wait for the HTML document to be fully loaded before running the script
document.addEventListener('DOMContentLoaded', () => {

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
});


/**
 * Fetches announcements from the API and displays them on the page.
 */
async function fetchAndDisplayAnnouncements() {
    const container = document.getElementById('alerts-container');
    // The full URL to your Spring Boot backend's endpoint
    const apiUrl = 'http://localhost:8080/announcements';

    try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const announcements = await response.json();

        // Clear any previous content (like a "Loading..." message)
        container.innerHTML = '';

        if (announcements.length === 0) {
            container.innerHTML = '<p>No new announcements.</p>';
            return;
        }

        // Loop through each announcement and create the HTML for it
        announcements.forEach(announcement => {
            const alertDetails = getAlertDetails(announcement.type);
            const alertTime = new Date(announcement.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
            console.log(alertTime);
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
            // Add the new HTML to the container
            container.insertAdjacentHTML('beforeend', announcementHtml);
        });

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