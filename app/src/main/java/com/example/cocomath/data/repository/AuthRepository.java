package com.example.cocomath.data.repository;

import com.example.cocomath.data.model.User;
import com.example.cocomath.utils.FirebaseHelper;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;

public class AuthRepository {
    private final FirebaseHelper firebaseHelper;

    public AuthRepository() {
        this.firebaseHelper = new FirebaseHelper();
    }

    public FirebaseUser getCurrentUser() {
        return firebaseHelper.getCurrentUser();
    }

    public void signOut() {
        firebaseHelper.signOut();
    }

    public Task<AuthResult> loginUser(String email, String password) {
        return firebaseHelper.loginUser(email, password);
    }

    public Task<AuthResult> registerUser(String email, String password, String nombre) {
        return firebaseHelper.registerUser(email, password, nombre);
    }

    public Task<Void> sendPasswordReset(String email) {
        return firebaseHelper.sendPasswordReset(email);
    }

    public Task<User> loadUserFromFirestore(String uid) {
        return firebaseHelper.loadUserFromFirestore(uid);
    }

    public Task<Void> updateUserField(String uid, String field, Object value) {
        return firebaseHelper.updateUserField(uid, field, value);
    }

    public int getStudentId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? (user.getUid().hashCode() & Integer.MAX_VALUE) : 0;
    }
}
