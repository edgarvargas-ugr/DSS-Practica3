package es.ugr.dss.dssshop;

import okhttp3.Credentials;

public class AuthSession {

    private static String authHeader;

    public static void login(String user, String pass) { authHeader = Credentials.basic(user, pass); }
    public static String getAuth()      { return authHeader; }
    public static boolean isLoggedIn()  { return authHeader != null; }
    public static void logout()         { authHeader = null; }
}
