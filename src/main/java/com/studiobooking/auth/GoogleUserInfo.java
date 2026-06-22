package com.studiobooking.auth;

import com.google.gson.annotations.SerializedName;

/** Gson-deserialized response from the Google userinfo endpoint. */
public class GoogleUserInfo {
    public String  sub;
    public String  email;
    @SerializedName("email_verified")
    public boolean emailVerified;
    public String  name;
    public String  picture;
}
