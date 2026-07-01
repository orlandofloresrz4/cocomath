package com.example.cocomath.ui.auth;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.example.cocomath.R;

public class Owl3DManager {

    private static final int OWL_SIZE_DP = 260;
    private static final int GLOW_SIZE_DP = 340;

    private ImageView owlImage;
    private View glowView;
    private ObjectAnimator floatAnimator;
    private ObjectAnimator rotateAnimator;
    private ObjectAnimator breatheAnimator;
    private boolean isIdle = true;
    private boolean isLookingAtEmail = false;
    private boolean isClosingEyes = false;

    private ViewGroup containerView;
    private ViewGroup parentBoundary;
    private boolean dragEnabled = false;
    private float dragStartRawX, dragStartRawY;
    private float lastTouchRawX, lastTouchRawY;
    private long lastTouchTime;
    private float velocityX, velocityY;
    private boolean isThrowing = false;
    private Handler physicsHandler;
    private Runnable physicsRunnable;
    private static final float FRICTION = 0.97f;
    private static final float BOUNCE_DAMPING = 0.7f;
    private static final float VELOCITY_THRESHOLD = 1f;

    public Owl3DManager(Context context, ViewGroup container, EditText etEmail, EditText etPassword) {
        int owlSizePx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, OWL_SIZE_DP, context.getResources().getDisplayMetrics());
        int glowSizePx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, GLOW_SIZE_DP, context.getResources().getDisplayMetrics());

        glowView = new View(context);
        FrameLayout.LayoutParams glowParams = new FrameLayout.LayoutParams(glowSizePx, glowSizePx);
        glowParams.gravity = Gravity.CENTER;
        glowView.setLayoutParams(glowParams);
        glowView.setBackgroundResource(R.drawable.bg_owl_glow);
        glowView.setAlpha(0f);
        container.addView(glowView);

        owlImage = new ImageView(context);
        FrameLayout.LayoutParams owlParams = new FrameLayout.LayoutParams(owlSizePx, owlSizePx);
        owlParams.gravity = Gravity.CENTER;
        owlImage.setLayoutParams(owlParams);
        owlImage.setImageResource(R.drawable.fondobuho);
        owlImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        owlImage.setAlpha(0f);
        owlImage.setScaleX(0.3f);
        owlImage.setScaleY(0.3f);
        owlImage.setClickable(true);
        owlImage.setOnClickListener(v -> bounceClick());
        container.addView(owlImage);

        playEntryAnimation();
        setupInputListeners(etEmail, etPassword);
    }

    private void playEntryAnimation() {
        glowView.animate()
                .alpha(0.6f)
                .setDuration(600)
                .start();

        owlImage.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(new OvershootInterpolator())
                .withEndAction(this::setupAnimations)
                .start();
    }

    private void setupAnimations() {
        floatAnimator = ObjectAnimator.ofFloat(owlImage, "translationY", -25f, 25f);
        floatAnimator.setDuration(2800);
        floatAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        floatAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        floatAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnimator.start();

        rotateAnimator = ObjectAnimator.ofFloat(owlImage, "rotation", -6f, 6f);
        rotateAnimator.setDuration(3500);
        rotateAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        rotateAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        rotateAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        rotateAnimator.start();

        breatheAnimator = ObjectAnimator.ofFloat(owlImage, "scaleX", 1f, 1.06f);
        breatheAnimator.setDuration(2000);
        breatheAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        breatheAnimator.setRepeatMode(ObjectAnimator.REVERSE);
        breatheAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        breatheAnimator.start();

        ObjectAnimator glowPulse = ObjectAnimator.ofFloat(glowView, "alpha", 0.35f, 0.75f);
        glowPulse.setDuration(2200);
        glowPulse.setRepeatCount(ObjectAnimator.INFINITE);
        glowPulse.setRepeatMode(ObjectAnimator.REVERSE);
        glowPulse.setInterpolator(new AccelerateDecelerateInterpolator());
        glowPulse.start();
    }

    private void setupInputListeners(EditText etEmail, EditText etPassword) {
        if (etEmail == null || etPassword == null) return;
        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && !isLookingAtEmail) {
                    lookAtEmail();
                } else if (s.length() == 0 && isLookingAtEmail) {
                    resetToIdle();
                }
                if (s.length() > 0) bounceClick();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        etPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0 && !isClosingEyes) {
                    closeEyes();
                } else if (s.length() == 0 && isClosingEyes) {
                    resetToIdle();
                }
                if (s.length() > 0) bounceClick();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void lookAtEmail() {
        isLookingAtEmail = true;
        isIdle = false;
        pauseAnimations();

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
            ObjectAnimator.ofFloat(owlImage, "rotation", 0f, -18f),
            ObjectAnimator.ofFloat(owlImage, "scaleX", 1f, 1.18f),
            ObjectAnimator.ofFloat(owlImage, "scaleY", 1f, 1.18f)
        );
        set.setDuration(500);
        set.setInterpolator(new OvershootInterpolator());
        set.start();
    }

    private void closeEyes() {
        isClosingEyes = true;
        isIdle = false;
        pauseAnimations();

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(owlImage, "scaleX", 1f, 0.88f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(owlImage, "scaleY", 1f, 0.82f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(350);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    private void resetToIdle() {
        isLookingAtEmail = false;
        isClosingEyes = false;
        isIdle = true;

        AnimatorSet set = new AnimatorSet();
        set.playTogether(
            ObjectAnimator.ofFloat(owlImage, "rotation", owlImage.getRotation(), 0f),
            ObjectAnimator.ofFloat(owlImage, "scaleX", owlImage.getScaleX(), 1f),
            ObjectAnimator.ofFloat(owlImage, "scaleY", owlImage.getScaleY(), 1f)
        );
        set.setDuration(350);
        set.setInterpolator(new OvershootInterpolator());
        set.start();

        new Handler(Looper.getMainLooper()).postDelayed(this::resumeAnimations, 400);
    }

    private void pauseAnimations() {
        if (floatAnimator != null && floatAnimator.isRunning()) floatAnimator.pause();
        if (rotateAnimator != null && rotateAnimator.isRunning()) rotateAnimator.pause();
        if (breatheAnimator != null && breatheAnimator.isRunning()) breatheAnimator.pause();
    }

    private void resumeAnimations() {
        if (floatAnimator != null && floatAnimator.isPaused()) floatAnimator.resume();
        if (rotateAnimator != null && rotateAnimator.isPaused()) rotateAnimator.resume();
        if (breatheAnimator != null && breatheAnimator.isPaused()) breatheAnimator.resume();
    }

    public void celebrate() {
        pauseAnimations();

        AnimatorSet celebrateSet = new AnimatorSet();
        celebrateSet.playTogether(
            ObjectAnimator.ofFloat(owlImage, "scaleX", 1f, 1.6f, 1f),
            ObjectAnimator.ofFloat(owlImage, "scaleY", 1f, 1.6f, 1f),
            ObjectAnimator.ofFloat(owlImage, "rotation", 0f, 20f, -20f, 0f)
        );
        celebrateSet.setDuration(700);
        celebrateSet.setInterpolator(new BounceInterpolator());
        celebrateSet.start();

        ObjectAnimator glowFlash = ObjectAnimator.ofFloat(glowView, "alpha", 0.5f, 1f, 0.5f);
        glowFlash.setDuration(700);
        glowFlash.start();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isIdle) {
                resumeAnimations();
            }
        }, 1500);
    }

    public void shakeHead() {
        pauseAnimations();

        ObjectAnimator shakeX = ObjectAnimator.ofFloat(owlImage, "translationX", 0f, 40f, -40f, 25f, -25f, 15f, -15f, 0f);
        shakeX.setDuration(650);
        shakeX.setInterpolator(new AccelerateDecelerateInterpolator());
        shakeX.start();

        if (glowView != null) {
            glowView.setBackgroundResource(R.drawable.bg_owl_red_glow);
            ObjectAnimator flash = ObjectAnimator.ofFloat(glowView, "alpha", 0.5f, 1f, 0.5f);
            flash.setDuration(650);
            flash.start();

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                glowView.setBackgroundResource(R.drawable.bg_owl_glow);
                if (isIdle) {
                    resumeAnimations();
                }
            }, 900);
        }
    }

    public void setOnOwlClickListener(View.OnClickListener listener) {
        owlImage.setOnClickListener(listener);
    }

    public void enableDragAndThrow(ViewGroup boundary) {
        this.parentBoundary = boundary;
        this.containerView = (ViewGroup) owlImage.getParent();
        dragEnabled = true;
        physicsHandler = new Handler(Looper.getMainLooper());
        cancelThrow();

        owlImage.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pauseAnimations();
                    cancelThrow();
                    isIdle = false;
                    dragStartRawX = event.getRawX();
                    dragStartRawY = event.getRawY();
                    lastTouchRawX = event.getRawX();
                    lastTouchRawY = event.getRawY();
                    lastTouchTime = System.currentTimeMillis();
                    velocityX = 0;
                    velocityY = 0;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float dx = event.getRawX() - lastTouchRawX;
                    float dy = event.getRawY() - lastTouchRawY;
                    long now = System.currentTimeMillis();
                    long dt = now - lastTouchTime;
                    if (dt > 0) {
                        float vx = dx / dt * 1000f * 0.25f;
                        float vy = dy / dt * 1000f * 0.25f;
                        velocityX = velocityX * 0.5f + vx * 0.5f;
                        velocityY = velocityY * 0.5f + vy * 0.5f;
                    }
                    containerView.setTranslationX(containerView.getTranslationX() + dx);
                    containerView.setTranslationY(containerView.getTranslationY() + dy);
                    clampContainerPosition();
                    lastTouchRawX = event.getRawX();
                    lastTouchRawY = event.getRawY();
                    lastTouchTime = now;
                    return true;

                case MotionEvent.ACTION_UP:
                    float dist = Math.abs(event.getRawX() - dragStartRawX)
                               + Math.abs(event.getRawY() - dragStartRawY);
                    if (dist < 20) {
                        bounceClick();
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            isIdle = true;
                            resumeAnimations();
                        }, 400);
                    } else {
                        startThrow();
                    }
                    return true;
            }
            return false;
        });
    }

    public void returnOwlToOrigin() {
        cancelThrow();
        containerView.animate()
                .translationX(0)
                .translationY(0)
                .setDuration(400)
                .setInterpolator(new OvershootInterpolator())
                .withEndAction(() -> {
                    isIdle = true;
                    if (floatAnimator == null || !floatAnimator.isRunning()) {
                        resumeAnimations();
                    }
                })
                .start();
    }

    private void clampContainerPosition() {
        if (parentBoundary == null || containerView == null) return;
        float tx = containerView.getTranslationX();
        float ty = containerView.getTranslationY();
        float maxLeft = -containerView.getLeft();
        float maxRight = parentBoundary.getWidth() - containerView.getLeft() - containerView.getWidth();
        float maxTop = -containerView.getTop();
        float maxBottom = parentBoundary.getHeight() - containerView.getTop() - containerView.getHeight();
        containerView.setTranslationX(Math.max(maxLeft, Math.min(maxRight, tx)));
        containerView.setTranslationY(Math.max(maxTop, Math.min(maxBottom, ty)));
    }

    private void startThrow() {
        if (Math.abs(velocityX) < VELOCITY_THRESHOLD && Math.abs(velocityY) < VELOCITY_THRESHOLD) {
            if (isIdle) resumeAnimations();
            return;
        }
        isThrowing = true;
        physicsRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isThrowing) return;
                float newTx = containerView.getTranslationX() + velocityX;
                float newTy = containerView.getTranslationY() + velocityY;
                float maxLeft = -containerView.getLeft();
                float maxRight = parentBoundary.getWidth() - containerView.getLeft() - containerView.getWidth();
                float maxTop = -containerView.getTop();
                float maxBottom = parentBoundary.getHeight() - containerView.getTop() - containerView.getHeight();
                if (newTx < maxLeft) {
                    newTx = maxLeft;
                    velocityX = -velocityX * BOUNCE_DAMPING;
                } else if (newTx > maxRight) {
                    newTx = maxRight;
                    velocityX = -velocityX * BOUNCE_DAMPING;
                }
                if (newTy < maxTop) {
                    newTy = maxTop;
                    velocityY = -velocityY * BOUNCE_DAMPING;
                } else if (newTy > maxBottom) {
                    newTy = maxBottom;
                    velocityY = -velocityY * BOUNCE_DAMPING;
                }
                containerView.setTranslationX(newTx);
                containerView.setTranslationY(newTy);
                velocityX *= FRICTION;
                velocityY *= FRICTION;
                if (Math.abs(velocityX) > VELOCITY_THRESHOLD || Math.abs(velocityY) > VELOCITY_THRESHOLD) {
                    physicsHandler.postDelayed(this, 16);
                } else {
                    isThrowing = false;
                    isIdle = true;
                    resumeAnimations();
                }
            }
        };
        physicsHandler.post(physicsRunnable);
    }

    private void cancelThrow() {
        isThrowing = false;
        if (physicsHandler != null && physicsRunnable != null) {
            physicsHandler.removeCallbacks(physicsRunnable);
        }
    }

    private void bounceClick() {
        pauseAnimations();
        owlImage.animate()
                .scaleX(1.3f).scaleY(1.3f)
                .setDuration(150)
                .withEndAction(() -> owlImage.animate()
                        .scaleX(1f).scaleY(1f)
                        .setDuration(150)
                        .withEndAction(() -> {
                            if (isIdle) resumeAnimations();
                        })
                        .start())
                .start();
    }

    public void destroy() {
        cancelThrow();
        if (floatAnimator != null) floatAnimator.cancel();
        if (rotateAnimator != null) rotateAnimator.cancel();
        if (breatheAnimator != null) breatheAnimator.cancel();
        owlImage.animate().cancel();
        glowView.animate().cancel();
    }
}
