/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodrescue.ui.donor;

import foodrescue.model.UserAccount;
import foodrescue.model.UserProfile;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.*;

/**
 * Reusable profile management dialog for Food Donor roles.
 * @author edaimer
 */
public final class DonorProfileDialog {

    private DonorProfileDialog() {
    }

    // Displays the current profile and allows personal information updates.
    public static boolean showDialog(Component parent, UserAccount account) {

        UserProfile profile = account.getProfile();

        JTextField txtUsername = new JTextField(account.getUsername());
        txtUsername.setEditable(false);

        JTextField txtName = new JTextField(profile.getName());
        JTextField txtEmail = new JTextField(profile.getEmail());
        JTextField txtPhone = new JTextField(profile.getPhone());

        JPasswordField txtCurrentPassword = new JPasswordField();
        JPasswordField txtNewPassword = new JPasswordField();
        JPasswordField txtConfirmPassword = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);

        panel.add(new JLabel("Full Name:"));
        panel.add(txtName);

        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);

        panel.add(new JLabel("Phone Number:"));
        panel.add(txtPhone);

        panel.add(new JLabel("Change Password (Optional)"));
        panel.add(new JLabel(""));

        panel.add(new JLabel("Current Password:"));
        panel.add(txtCurrentPassword);

        panel.add(new JLabel("New Password:"));
        panel.add(txtNewPassword);

        panel.add(new JLabel("Confirm New Password:"));
        panel.add(txtConfirmPassword);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    parent,
                    panel,
                    "Manage Profile",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return false;
            }

            char[] currentPassword = txtCurrentPassword.getPassword();
            char[] newPassword = txtNewPassword.getPassword();
            char[] confirmPassword = txtConfirmPassword.getPassword();

            try {
                // Validate profile information using the existing model.
                UserProfile updatedProfile = new UserProfile(
                        txtName.getText().trim(),
                        txtEmail.getText().trim(),
                        txtPhone.getText().trim()
                );

                boolean changingPassword =
                        currentPassword.length > 0
                        || newPassword.length > 0
                        || confirmPassword.length > 0;

                // Verify the current password before changing credentials.
                if (changingPassword) {

                    if (!account.verifiesPassword(currentPassword)) {
                        throw new IllegalArgumentException(
                                "Current password is incorrect.");
                    }

                    if (newPassword.length == 0) {
                        throw new IllegalArgumentException(
                                "Please enter a new password.");
                    }

                    if (!Arrays.equals(newPassword, confirmPassword)) {
                        throw new IllegalArgumentException(
                                "New passwords do not match.");
                    }

                    account.changePassword(newPassword);
                }

                account.setProfile(updatedProfile);

                JOptionPane.showMessageDialog(
                        parent,
                        "Profile updated successfully!"
                );

                return true;

                } catch (IllegalArgumentException ex) {

        String message = ex.getMessage();

        // Notify users when password fields must be reentered.
        if (currentPassword.length > 0
                || newPassword.length > 0
                || confirmPassword.length > 0) {

            message += "\n\nPassword fields will be cleared for security."
                    + "\nReenter your passwords if you wish to change your password.";
        }

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Validation Error",
                JOptionPane.ERROR_MESSAGE
        );

            } finally {
                // Clear sensitive password information after use.
                Arrays.fill(currentPassword, '\0');
                Arrays.fill(newPassword, '\0');
                Arrays.fill(confirmPassword, '\0');

                txtCurrentPassword.setText("");
                txtNewPassword.setText("");
                txtConfirmPassword.setText("");
            }
        }
    }
}
