/**
 * Student Enrollment JavaScript Functions
 * Used by: enrollStudents.jsp
 * @author Charlotte Goh
 */

// ========== MODAL FUNCTIONS ==========

/**
 * Open the enrollment modal
 */
function openEnrollModal() {
    var modal = document.getElementById('enrollModal');
    if (modal) {
        modal.style.display = 'block';
        // Reset all checkboxes
        resetCheckboxes();
        updateSelectedCount(getAvailableSlots());
    }
}

/**
 * Close the enrollment modal
 */
function closeEnrollModal() {
    var modal = document.getElementById('enrollModal');
    if (modal) {
        modal.style.display = 'none';
        resetCheckboxes();
    }
}

/**
 * Reset all checkboxes in the modal
 */
function resetCheckboxes() {
    var checkboxes = document.querySelectorAll('input[name="studentIds"]');
    checkboxes.forEach(function(cb) {
        cb.checked = false;
        highlightRow(cb, false);
    });
    
    var selectAll = document.getElementById('selectAll');
    if (selectAll) {
        selectAll.checked = false;
    }
}

// ========== SELECTION FUNCTIONS ==========

/**
 * Get the available slots from the hidden field or display
 */
function getAvailableSlots() {
    var countDisplay = document.getElementById('selectedCount');
    if (countDisplay) {
        var match = countDisplay.textContent.match(/\/ (\d+)/);
        if (match) {
            return parseInt(match[1]);
        }
    }
    return 10; // Default fallback
}

/**
 * Update the selected count display
 * @param {number} maxSlots - Maximum number of students that can be enrolled
 */
function updateSelectedCount(maxSlots) {
    var checkboxes = document.querySelectorAll('input[name="studentIds"]:checked');
    var count = checkboxes.length;
    
    var countDisplay = document.getElementById('selectedCount');
    if (countDisplay) {
        countDisplay.textContent = 'Selected: ' + count + ' / ' + maxSlots;
        
        // Change color if over limit
        if (count > maxSlots) {
            countDisplay.classList.add('over-limit');
        } else {
            countDisplay.classList.remove('over-limit');
        }
    }
    
    // Highlight selected rows
    var allCheckboxes = document.querySelectorAll('input[name="studentIds"]');
    allCheckboxes.forEach(function(cb) {
        highlightRow(cb, cb.checked);
    });
    
    // Update select all checkbox state
    updateSelectAllState();
    
    // Enable/disable enroll button
    var enrollBtn = document.getElementById('enrollBtn');
    if (enrollBtn) {
        if (count === 0 || count > maxSlots) {
            enrollBtn.disabled = true;
            enrollBtn.style.opacity = '0.5';
        } else {
            enrollBtn.disabled = false;
            enrollBtn.style.opacity = '1';
        }
    }
}

/**
 * Highlight or unhighlight a row based on selection
 * @param {HTMLElement} checkbox - The checkbox element
 * @param {boolean} isSelected - Whether the row is selected
 */
function highlightRow(checkbox, isSelected) {
    var row = checkbox.closest('tr');
    if (row) {
        if (isSelected) {
            row.classList.add('selected-row');
        } else {
            row.classList.remove('selected-row');
        }
    }
}

/**
 * Toggle select all checkboxes
 * @param {HTMLElement} selectAllCheckbox - The select all checkbox
 * @param {number} maxSlots - Maximum number of students that can be selected
 */
function toggleSelectAll(selectAllCheckbox, maxSlots) {
    var checkboxes = document.querySelectorAll('input[name="studentIds"]');
    var isChecked = selectAllCheckbox.checked;
    
    if (isChecked) {
        // Only select up to maxSlots
        var count = 0;
        checkboxes.forEach(function(cb) {
            if (count < maxSlots) {
                cb.checked = true;
                count++;
            } else {
                cb.checked = false;
            }
        });
        
        if (checkboxes.length > maxSlots) {
            alert('Only ' + maxSlots + ' student(s) can be enrolled. First ' + maxSlots + ' have been selected.');
            selectAllCheckbox.checked = false;
        }
    } else {
        // Uncheck all
        checkboxes.forEach(function(cb) {
            cb.checked = false;
        });
    }
    
    updateSelectedCount(maxSlots);
}

/**
 * Update the select all checkbox based on individual selections
 */
function updateSelectAllState() {
    var checkboxes = document.querySelectorAll('input[name="studentIds"]');
    var checkedBoxes = document.querySelectorAll('input[name="studentIds"]:checked');
    var selectAll = document.getElementById('selectAll');
    
    if (selectAll) {
        if (checkedBoxes.length === 0) {
            selectAll.checked = false;
            selectAll.indeterminate = false;
        } else if (checkedBoxes.length === checkboxes.length) {
            selectAll.checked = true;
            selectAll.indeterminate = false;
        } else {
            selectAll.checked = false;
            selectAll.indeterminate = true;
        }
    }
}

// ========== FORM VALIDATION ==========

/**
 * Validate enrollment form before submit
 * @param {number} maxSlots - Maximum slots available
 */
function validateEnrollForm(maxSlots) {
    var checkboxes = document.querySelectorAll('input[name="studentIds"]:checked');
    var count = checkboxes.length;
    
    if (count === 0) {
        alert('Please select at least one student to enroll.');
        return false;
    }
    
    if (count > maxSlots) {
        alert('Cannot enroll ' + count + ' students. Only ' + maxSlots + ' slot(s) available.');
        return false;
    }
    
    return confirm('Enroll ' + count + ' student(s) to this class?');
}

// ========== PAGE INITIALIZATION ==========

document.addEventListener('DOMContentLoaded', function() {
    // Close modal when clicking outside of it
    var modal = document.getElementById('enrollModal');
    if (modal) {
        modal.addEventListener('click', function(event) {
            if (event.target === modal) {
                closeEnrollModal();
            }
        });
    }
    
    // Close modal on Escape key
    document.addEventListener('keydown', function(event) {
        if (event.key === 'Escape') {
            closeEnrollModal();
        }
    });
    
    // Add form validation
    var enrollForm = document.getElementById('enrollForm');
    if (enrollForm) {
        enrollForm.addEventListener('submit', function(event) {
            var maxSlots = getAvailableSlots();
            if (!validateEnrollForm(maxSlots)) {
                event.preventDefault();
            }
        });
    }
    
    // Initial update of selected count
    var countDisplay = document.getElementById('selectedCount');
    if (countDisplay) {
        updateSelectedCount(getAvailableSlots());
    }
});
