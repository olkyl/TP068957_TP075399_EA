/**
 * User Management JavaScript Functions
 * Used by: manageUser.jsp, registerUser.jsp
 * @author Charlotte Goh
 */

// ========== FACULTY FIELD TOGGLE ==========

/**
 * Toggle faculty field visibility based on selected role
 * Shows faculty dropdown for ACADEMIC_LEADER and LECTURER roles
 */
function toggleFacultyField() {
    var role = document.getElementById('role');
    var facultyField = document.getElementById('facultyField');
    var facultySelect = document.getElementById('facultyId');
    
    // Exit if elements don't exist
    if (!role || !facultyField || !facultySelect) return;

    if (role.value === 'ACADEMIC_LEADER' || role.value === 'LECTURER') {
        facultyField.style.display = 'block';
        facultySelect.required = true;
    } else {
        facultyField.style.display = 'none';
        facultySelect.required = false;
        facultySelect.value = '';
    }
}

// ========== FORM RESET ==========

/**
 * Reset form and hide faculty field
 * Used by registerUser.jsp
 */
function resetForm() {
    var facultyField = document.getElementById('facultyField');
    var facultySelect = document.getElementById('facultyId');
    
    if (facultyField) {
        facultyField.style.display = 'none';
    }
    if (facultySelect) {
        facultySelect.required = false;
    }
}

// ========== DELETE MODAL FUNCTIONS ==========

/**
 * Open delete confirmation modal
 * @param {string} itemId - ID of the item to delete
 * @param {string} itemName - Name of the item (for display)
 */
function confirmDelete(itemId, itemName) {
    var deleteIdField = document.getElementById('deleteUserId') || document.getElementById('deleteItemId');
    var deleteNameField = document.getElementById('deleteUserName') || document.getElementById('deleteItemName');
    var passwordField = document.getElementById('adminPassword');
    var modal = document.getElementById('deleteModal');
    
    if (deleteIdField) deleteIdField.value = itemId;
    if (deleteNameField) deleteNameField.textContent = itemName;
    if (passwordField) passwordField.value = '';
    if (modal) modal.style.display = 'block';
}

/**
 * Close delete confirmation modal
 */
function closeDeleteModal() {
    var modal = document.getElementById('deleteModal');
    if (modal) modal.style.display = 'none';
}

// ========== PAGE INITIALIZATION ==========

/**
 * Initialize page on DOM ready
 */
document.addEventListener('DOMContentLoaded', function() {
    // Show faculty field if editing Academic Leader or Lecturer
    toggleFacultyField();
});