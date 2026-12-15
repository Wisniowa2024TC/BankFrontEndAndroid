package com.example.demoemptyactivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.demoemptyactivity.network.ApiClient;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Login session. Kept in memory and mirrored to private prefs so that Android killing the app in
 * the background doesn't log the user out; an expired token gets a 401 and kicks to login.
 */
public final class Session {
    private static final String PREFS = "goonbank_session";
    private static boolean restored = false;

    public static String token;
    public static String accountId;
    public static String firstName = "";
    public static String lastName = "";
    public static String email = "";
    public static String accountNo = "";
    public static String currency = "PLN";
    public static double balance;

    private Session() {}

    /** Loads the saved session (and server URL) after a process restart. Safe to call repeatedly. */
    public static void restore(Context ctx) {
        ApiClient.init(ctx);
        if (restored) return;
        restored = true;
        if (isLoggedIn()) return;
        SharedPreferences p = prefs(ctx);
        token = p.getString("token", null);
        accountId = p.getString("account_id", null);
        firstName = p.getString("first_name", "");
        lastName = p.getString("last_name", "");
        email = p.getString("email", "");
        accountNo = p.getString("account_no", "");
        currency = p.getString("currency", "PLN");
        balance = Double.longBitsToDouble(p.getLong("balance", Double.doubleToLongBits(0)));
    }

    /** Persists the current session; call after a successful login. */
    public static void save(Context ctx) {
        restored = true;
        prefs(ctx).edit()
                .putString("token", token)
                .putString("account_id", accountId)
                .putString("first_name", firstName)
                .putString("last_name", lastName)
                .putString("email", email)
                .putString("account_no", accountNo)
                .putString("currency", currency)
                .putLong("balance", Double.doubleToLongBits(balance))
                .apply();
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isLoggedIn() {
        return token != null && accountId != null;
    }

    public static String bearer() {
        return "Bearer " + token;
    }

    public static void clear(Context ctx) {
        prefs(ctx).edit().clear().apply();
        token = null;
        accountId = null;
        firstName = lastName = email = accountNo = "";
        balance = 0;
    }

    /** Sends user to login, clearing the back stack. */
    public static void kickToLogin(Activity a, boolean expired) {
        clear(a);
        Intent i = new Intent(a, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (expired) i.putExtra("EXPIRED", true);
        a.startActivity(i);
        a.finish();
    }

    public static String money(double v) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("pl", "PL"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(v) + " zł";
    }

    public static String formatAccountNo(String no) {
        if (no == null) return "";
        StringBuilder sb = new StringBuilder();
        // Polish NRB style: 2 + groups of 4
        for (int i = 0; i < no.length(); i++) {
            if (i == 2 || (i > 2 && (i - 2) % 4 == 0)) sb.append(' ');
            sb.append(no.charAt(i));
        }
        return sb.toString();
    }
}
