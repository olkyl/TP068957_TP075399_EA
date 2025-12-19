package controller.UTIL;

import model.MyUser;
import model.MyUserFacade;

/**
 * Utility class for common validation and formatting functions
 * @author Charlotte Goh
 */
public class ValidationUtil {

    // ========== FORMATTING METHODS ==========

    public static String formatEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return email;
        }
        return email.trim().toLowerCase();
    }
    
    /**
     * Capitalize each word in a string ghh
     * e.g. "john doe smith" -> "John Doe Smith"
     */
    public static String capitalizeFullName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return name;
        }
        
        String[] words = name.trim().toLowerCase().split("\\s+");
        StringBuilder result = new StringBuilder();
        
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1));
                }
                result.append(" ");
            }
        }
        
        return result.toString().trim();
    }

    /**
     * Format IC number - uppercase letters, remove invalid characters
     * e.g. "abc123def456" -> "ABC123DEF456"
     */
    public static String formatIcNumber(String icNumber) {
        if (icNumber == null || icNumber.trim().isEmpty()) {
            return icNumber;
        }
        
        // Remove spaces and convert to uppercase
        return icNumber.trim().toUpperCase().replaceAll("[^A-Za-z0-9]", "");
    }

    /**
     * Format phone number - remove non-digits
     * e.g. "012-345 6789" -> "0123456789"
     */
    public static String formatPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return phone;
        }
        
        // Remove non-numbers
        return phone.replaceAll("[^0-9]", "");
    }

    // ========== FIELD VALIDATIONS ==========

    /**
     * Validate full name
     */
    public static String validateFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Full Name is required!";
        }
        
        if (fullName.trim().length() < 2) {
            return "Full Name must be at least 2 characters!";
        }
        
        return null;
    }

    /**
     * Validate IC number format
     * - Only letters and numbers
     * - 8 to 20 characters
     */
    public static String validateIcFormat(String icNumber) {
        if (icNumber == null || icNumber.trim().isEmpty()) {
            return "IC Number is required!";
        }
        
        // Remove spaces for validation
        String cleaned = icNumber.trim().replaceAll("\\s+", "");
        
        // Check length
        if (cleaned.length() < 8) {
            return "IC Number must be at least 8 characters!";
        }
        if (cleaned.length() > 20) {
            return "IC Number cannot exceed 20 characters!";
        }
        
        // Check if contains only letters and numbers
        if (!cleaned.matches("[A-Za-z0-9]+")) {
            return "IC Number must contain only letters and numbers!";
        }
        
        return null;
    }

    /**
     * Validate phone number format
     * - Only numbers
     * - Up to 20 characters
     */
    public static String validatePhoneFormat(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone Contact is required!";
        }
        
        // Remove non-digits for validation
        String cleaned = phone.replaceAll("[^0-9]", "");
        
        // Check if empty after cleaning
        if (cleaned.isEmpty()) {
            return "Phone Contact must contain numbers!";
        }
        
        // Check length
        if (cleaned.length() > 20) {
            return "Phone Contact cannot exceed 20 digits!";
        }
        
        // Check minimum length
        if (cleaned.length() < 7) {
            return "Phone Contact must be at least 7 digits!";
        }
        
        return null;
    }

    // ========== PASSWORD VALIDATIONS ==========

    /**
     * Validate password change (for Edit Profile)
     */
    public static String validatePasswordChange(MyUser user, String currentPassword, 
            String newPassword, String confirmPassword) {
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return null; // Not changing password
        }
        
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            return "Please enter your current password to change it!";
        }
        
        if (!user.getPassword().equals(currentPassword)) {
            return "Current password is incorrect!";
        }
        
        if (!newPassword.equals(confirmPassword)) {
            return "New passwords do not match!";
        }
        
        if (newPassword.length() < 3) {
            return "New password must be at least 3 characters!";
        }
        
        return null;
    }

    /**
     * Validate password match (for Registration)
     */
    public static String validatePasswordMatch(String password, String confirmPassword) {
        if (password == null || password.trim().isEmpty()) {
            return "Password is required!";
        }
        
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Confirm Password is required!";
        }
        
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match!";
        }
        
        if (password.length() < 3) {
            return "Password must be at least 3 characters!";
        }
        
        return null;
    }

    // ========== USER VALIDATIONS ==========

    /**
     * Validate if email already exists
     */
    public static String validateEmailExists(String email, MyUserFacade myUserFacade) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required!";
        }
        
        if (myUserFacade.userExists(email)) {
            return "Email already exists!";
        }
        
        return null;
    }

    /**
     * Validate IC number uniqueness (for new user)
     */
    public static String validateIcExists(String icNumber, MyUserFacade myUserFacade) {
        if (icNumber == null || icNumber.trim().isEmpty()) {
            return "IC Number is required!";
        }
        
        if (myUserFacade.icExists(icNumber)) {
            return "IC Number already registered!";
        }
        
        return null;
    }

    /**
     * Validate IC number uniqueness (for existing user - exclude self)
     */
    public static String validateIcNumber(MyUser user, String newIcNumber, MyUserFacade myUserFacade) {
        if (newIcNumber == null || newIcNumber.trim().isEmpty()) {
            return "IC Number is required!";
        }
        
        // Format for comparison
        String formattedNew = formatIcNumber(newIcNumber);
        String formattedOld = formatIcNumber(user.getIcNumber());
        
        if (!formattedOld.equals(formattedNew) && myUserFacade.icExists(formattedNew)) {
            return "IC Number already registered by another user!";
        }
        
        return null;
    }

    // ========== PROFILE FIELD VALIDATIONS ==========

    /**
     * Validate required profile fields (with format validation)
     */
    public static String validateProfileFields(String fullName, String icNumber, 
            String gender, String phoneContact, String homeAddress) {
        
        // Validate full name
        String nameError = validateFullName(fullName);
        if (nameError != null) {
            return nameError;
        }
        
        // Validate IC format
        String icError = validateIcFormat(icNumber);
        if (icError != null) {
            return icError;
        }
        
        // Validate gender
        if (gender == null || gender.trim().isEmpty()) {
            return "Gender is required!";
        }
        
        // Validate phone format
        String phoneError = validatePhoneFormat(phoneContact);
        if (phoneError != null) {
            return phoneError;
        }
        
        // Validate home address
        if (homeAddress == null || homeAddress.trim().isEmpty()) {
            return "Home Address is required!";
        }
        
        return null;
    }

    /**
     * Validate required registration fields (includes email and password)
     */
    public static String validateRegistrationFields(String email, String password, 
            String fullName, String icNumber, String gender, String phoneContact, String homeAddress) {
        
        if (email == null || email.trim().isEmpty()) {
            return "Email is required!";
        }
        if (password == null || password.trim().isEmpty()) {
            return "Password is required!";
        }
        
        return validateProfileFields(fullName, icNumber, gender, phoneContact, homeAddress);
    }

    // ========== ROLE VALIDATIONS ==========

    /**
     * Validate faculty is required for Academic Leader or Lecturer
     */
    public static String validateFacultyRequired(String role, String facultyId) {
        if (role.equals("ACADEMIC_LEADER") || role.equals("LECTURER")) {
            if (facultyId == null || facultyId.trim().isEmpty()) {
                return "Faculty is required for " + role.replace("_", " ") + "!";
            }
        }
        return null;
    }

    /**
     * Validate role is valid
     */
    public static String validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return "Role is required!";
        }
        
        if (!role.equals("ADMIN") && !role.equals("ACADEMIC_LEADER") && 
            !role.equals("LECTURER") && !role.equals("STUDENT")) {
            return "Invalid user type!";
        }
        
        return null;
    }

    // ========== SUPERADMIN VALIDATIONS ==========

    /**
     * Validate cannot remove last SUPERADMIN
     */
    public static String validateSuperAdminCount(String currentRole, String newRole, MyUserFacade myUserFacade) {
        if (currentRole.equals("SUPERADMIN") && !newRole.equals("SUPERADMIN")) {
            int count = myUserFacade.countUsersByRole("SUPERADMIN");
            if (count <= 1) {
                return "Cannot remove the last Super Admin!";
            }
        }
        return null;
    }

    /**
     * Validate cannot delete last SUPERADMIN
     */
    public static String validateCanDeleteSuperAdmin(MyUser user, MyUserFacade myUserFacade) {
        if (user.getRole().equals("SUPERADMIN")) {
            int count = myUserFacade.countUsersByRole("SUPERADMIN");
            if (count <= 1) {
                return "Cannot delete the last Super Admin!";
            }
        }
        return null;
    }

    /**
     * Validate admin password for delete confirmation
     */
    public static String validateAdminPassword(MyUser currentUser, String adminPassword) {
        if (adminPassword == null || adminPassword.trim().isEmpty()) {
            return "Please enter your password to confirm!";
        }
        
        if (!currentUser.getPassword().equals(adminPassword)) {
            return "Incorrect password!";
        }
        
        return null;
    }

    /**
     * Validate cannot delete self
     */
    public static String validateNotDeletingSelf(String userIdToDelete, String currentUserId) {
        if (userIdToDelete.equals(currentUserId)) {
            return "You cannot delete yourself!";
        }
        return null;
    }
    
    // ========== STUDENT ENROLLMENT VALIDATIONS ==========

    /**
     * Validate enrollment capacity
     * @param currentEnrollment current number of students enrolled
     * @param maxCapacity maximum class size
     * @param studentsToEnroll number of students attempting to enroll
     * @return error message or null if valid
     */
    public static String validateEnrollmentCapacity(int currentEnrollment, int maxCapacity, int studentsToEnroll) {
        if (studentsToEnroll <= 0) {
            return "Please select at least one student to enroll!";
        }
        
        int availableSlots = maxCapacity - currentEnrollment;
        
        if (availableSlots <= 0) {
            return "Class is full! No more students can be enrolled.";
        }
        
        if (studentsToEnroll > availableSlots) {
            return "Cannot enroll " + studentsToEnroll + " student(s). Only " + availableSlots + " slot(s) available.";
        }
        
        return null;
    }

    /**
     * Check if class is full
     * @param currentEnrollment current number of students enrolled
     * @param maxCapacity maximum class size
     * @return true if class is full
     */
    public static boolean isClassFull(int currentEnrollment, int maxCapacity) {
        return currentEnrollment >= maxCapacity;
    }

    /**
     * Get available slots in a class
     * @param currentEnrollment current number of students enrolled
     * @param maxCapacity maximum class size
     * @return number of available slots (minimum 0)
     */
    public static int getAvailableSlots(int currentEnrollment, int maxCapacity) {
        int available = maxCapacity - currentEnrollment;
        return Math.max(available, 0);
    }

    /**
     * Validate student can be enrolled
     * @param studentId student ID to enroll
     * @param isAlreadyEnrolled whether student is already enrolled in a class
     * @return error message or null if valid
     */
    public static String validateStudentEnrollment(String studentId, boolean isAlreadyEnrolled) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return "Student ID is required!";
        }
        
        if (isAlreadyEnrolled) {
            return "Student is already enrolled in a class!";
        }
        
        return null;
    }
}