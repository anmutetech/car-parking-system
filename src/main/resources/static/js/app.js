/**
 * ParkSmart — Shared Frontend Utilities
 */

// Auto-refresh dashboard stats every 30 seconds if on dashboard
(function () {
    if (window.location.pathname === '/') {
        setInterval(async () => {
            try {
                const res = await fetch('/api/parking/stats');
                if (!res.ok) return;
                const stats = await res.json();
                // Update stat cards if elements exist
                updateEl('availableSlots', stats.availableSlots);
                updateEl('occupiedSlots', stats.occupiedSlots);
                updateEl('activeRecords', stats.activeRecords);
            } catch (_) { /* silent */ }
        }, 30000);
    }
})();

function updateEl(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
}

// Uppercase license plate inputs
document.querySelectorAll('input[style*="uppercase"]').forEach(input => {
    input.addEventListener('input', () => {
        const pos = input.selectionStart;
        input.value = input.value.toUpperCase();
        input.setSelectionRange(pos, pos);
    });
});

// Close modal on overlay click
document.querySelectorAll('.modal-overlay').forEach(overlay => {
    overlay.addEventListener('click', (e) => {
        if (e.target === overlay) overlay.style.display = 'none';
    });
});

// Keyboard ESC to close modal
document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
        document.querySelectorAll('.modal-overlay').forEach(m => m.style.display = 'none');
    }
});

console.log('%c🅿 ParkSmart v1.0.0 loaded', 'color:#f5c842;font-weight:bold;font-size:14px;');
