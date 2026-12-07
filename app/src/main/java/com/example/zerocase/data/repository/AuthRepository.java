package com.example.zerocase.data.repository;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

/** Wraps Firebase Authentication. The only class allowed to call FirebaseAuth. */
public class AuthRepository {

    private static volatile AuthRepository instance;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private AuthRepository() { }

    public static AuthRepository getInstance() {
        if (instance == null) {
            synchronized (AuthRepository.class) {
                if (instance == null) instance = new AuthRepository();
            }
        }
        return instance;
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public String getCurrentEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public void signIn(String email, String password, RepoCallback<Void> callback) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toUserMessage(e)));
    }

    public void register(String email, String password, RepoCallback<Void> callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(toUserMessage(e)));
    }

    public void signOut() {
        auth.signOut();
    }

    /**
     * Converts Firebase exceptions into safe, user-friendly messages.
     * Never reveals whether an email is registered (prevents user enumeration).
     * Order matters: WeakPassword is a subclass of InvalidCredentials.
     */
    static String toUserMessage(Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return "No network connection. Check your internet and try again.";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Too many attempts. Please wait a few minutes.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password too weak: use at least 8 characters.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Registration failed. If you already have an account, log in instead.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            return "Invalid email or password.";
        }
        return "Authentication failed. Please try again.";
    }
}