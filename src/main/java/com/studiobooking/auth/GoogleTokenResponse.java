package com.studiobooking.auth;

/** Gson-deserialized response from the Google token endpoint. */
public class GoogleTokenResponse {
    public String access_token;
    public String id_token;
    public String token_type;
    public int    expires_in;
    public String scope;
}
