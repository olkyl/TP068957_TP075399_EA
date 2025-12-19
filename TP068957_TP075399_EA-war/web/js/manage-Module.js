/**
 * Module Management JavaScript Functions
 * Used by: manageModule.jsp
 * @author Charlotte Goh
 */

// ========== WORD COUNTING ==========

/**
 * Count words in a given text
 * @param {string} text - The text to count words in
 * @returns {number} - Number of words
 */
function countWords(text) {
    if (!text || text.trim() === '') return 0;
    return text.trim().split(/\s+/).length;
}

/**
 * Update word count display for a textarea
 * @param {HTMLElement} textField - The textarea element
 * @param {HTMLElement} displayElement - The element to show word count
 * @param {number} maxWords - Maximum allowed words (default: 200)
 */
function updateWordCount(textField, displayElement, maxWords) {
    if (!textField || !displayElement) return;
    
    maxWords = maxWords || 200;
    var words = countWords(textField.value);
    displayElement.textContent = words + ' / ' + maxWords + ' words';

    if (words > maxWords) {
        displayElement.style.color = 'red';
    } else {
        displayElement.style.color = 'black';
    }
}

/**
 * Initialize word counter for create form description field
 */
function initCreateFormWordCounter() {
    var descField = document.getElementById('moduleDesc');
    var wordCountDisplay = document.getElementById('wordCount');

    if (descField && wordCountDisplay) {
        // Show initial count
        updateWordCount(descField, wordCountDisplay, 200);
        
        descField.addEventListener('input', function() {
            updateWordCount(this, wordCountDisplay, 200);
        });
    }
}

/**
 * Initialize word counter for edit form description field
 */
function initEditFormWordCounter() {
    var descFieldEdit = document.getElementById('moduleDescEdit');
    var wordCountDisplayEdit = document.getElementById('wordCountEdit');

    if (descFieldEdit && wordCountDisplayEdit) {
        // Show initial count
        updateWordCount(descFieldEdit, wordCountDisplayEdit, 200);

        descFieldEdit.addEventListener('input', function() {
            updateWordCount(this, wordCountDisplayEdit, 200);
        });
    }
}

// ========== DELETE MODAL FUNCTIONS ==========

/**
 * Open delete confirmation modal for module
 * @param {string} moduleId - ID of the module to delete
 * @param {string} moduleName - Name of the module (for display)
 */
function confirmDelete(moduleId, moduleName) {
    var deleteIdField = document.getElementById('deleteModuleId') || document.getElementById('deleteItemId');
    var deleteNameField = document.getElementById('deleteModuleName') || document.getElementById('deleteItemName');
    var modal = document.getElementById('deleteModal');
    
    if (deleteIdField) deleteIdField.value = moduleId;
    if (deleteNameField) deleteNameField.textContent = moduleName;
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
 * Initialize module management page
 */
document.addEventListener('DOMContentLoaded', function() {
    initCreateFormWordCounter();
    initEditFormWordCounter();
});