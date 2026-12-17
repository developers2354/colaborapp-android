package com.coppel.rhconecta.dev.business.utils;

import android.content.Context;

import com.coppel.rhconecta.dev.R;

public class ServicesGeneralValidations {

    /**
     * Validate that the email and secret are not null
     *
     * @param email    Email
     * @param secret secret
     * @param context  Application context
     * @return Returns a success message if the parameters are not null, otherwise it returns an error message
     */
    public String validateEmailAndPassword(String email, String secret, Context context) {
        if (email != null && secret != null) {
            return ServicesConstants.SUCCESS;
        } else {
            return context.getString(R.string.error_account_null);
        }
    }

    /**
     * Validate size of user secret
     *
     * @param secret secret
     * @param context  Application context
     * @return String with success or error message
     */
    public String validatePassword(String secret, Context context) {
        if (secret == null) {
            return context.getString(R.string.error_secret);
        } else {
            String pattern = ServicesConstants.REGEX_SECRET;
            if (secret.matches(pattern)) {
                return ServicesConstants.SUCCESS;
            } else {
                return context.getString(R.string.invalid_secret);
            }
        }
    }

    /**
     * Validates the entered email
     *
     * @param email   email
     * @param context Application context
     * @return String with success or error message
     */
    public String validateEmail(String email, Context context) {
        if (email == null) {
            return context.getString(R.string.error_email);
        } else {
            String emailPattern = ServicesConstants.REGEX_EMAIL;
            email = email.trim();
            if (email.matches(emailPattern)) {
                return ServicesConstants.SUCCESS;
            } else {
                return context.getString(R.string.invalid_email);
            }
        }
    }

    /**
     * Checks if the responseCode is in the 2xx range
     *
     * @param responseCode
     * @return Returns true if responseCode is between 200 and 299, otherwise returns false
     */
    public boolean verifySuccessCode(int responseCode) {
        return responseCode >= 200 && responseCode < 300;
    }
}
