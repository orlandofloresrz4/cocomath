package com.example.cocomath.utils;

import android.util.Log;
import com.example.cocomath.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public FirebaseHelper() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    public void signOut() {
        if (mAuth != null) {
            mAuth.signOut();
        }
    }

    public Task<Void> saveUserToFirestore(User user) {
        if (user == null || user.getUid() == null) {
            return Tasks.forException(new IllegalArgumentException("User or UID is null"));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("uid", user.getUid());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("monedas", user.getMonedas());
        data.put("nivel", user.getNivel());
        data.put("puntaje", user.getPuntaje());
        return db.collection("users").document(user.getUid()).set(data, SetOptions.merge());
    }

    public Task<User> loadUserFromFirestore(String uid) {
        return db.collection("users").document(uid).get()
                .continueWith(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        return documentToUser(task.getResult());
                    }
                    return new User();
                });
    }

    public Task<Void> updateUserField(String uid, String field, Object value) {
        return db.collection("users").document(uid).update(field, value);
    }

    public Task<Void> updateUser(String uid, Map<String, Object> updates) {
        return db.collection("users").document(uid).update(updates);
    }

    public Task<AuthResult> loginUser(String email, String password) {
        return mAuth.signInWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> registerUser(String email, String password, String nombre) {
        Task<AuthResult> authTask = mAuth.createUserWithEmailAndPassword(email, password);
        authTask.addOnSuccessListener(authResult -> {
            FirebaseUser firebaseUser = authResult.getUser();
            if (firebaseUser != null) {
                User newUser = new User(firebaseUser.getUid(), nombre, email);
                saveUserToFirestore(newUser).addOnFailureListener(e ->
                    Log.e(TAG, "Failed to save user to Firestore", e)
                );
            }
        });
        return authTask;
    }

    public Task<Void> sendPasswordReset(String email) {
        return mAuth.sendPasswordResetEmail(email);
    }

    private User documentToUser(DocumentSnapshot doc) {
        User user = new User();
        user.setUid(doc.getString("uid"));
        user.setUsername(doc.getString("username"));
        user.setEmail(doc.getString("email"));

        if (doc.contains("monedas")) user.setMonedas(doc.getLong("monedas").intValue());
        if (doc.contains("nivel")) user.setNivel(doc.getLong("nivel").intValue());
        if (doc.contains("puntaje")) user.setPuntaje(doc.getLong("puntaje").intValue());
        if (doc.contains("diagnosticoCompletado")) user.setDiagnosticoCompletado(doc.getBoolean("diagnosticoCompletado"));

        return user;
    }
}
