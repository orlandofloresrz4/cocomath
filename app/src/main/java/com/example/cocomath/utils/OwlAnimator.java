package com.example.cocomath.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;

public class OwlAnimator {

    public static void startFloatAnimation(View view) {
        if (view == null) return;
        ObjectAnimator floatUp = ObjectAnimator.ofFloat(view, "translationY", 0f, -30f);
        floatUp.setDuration(2200);
        floatUp.setRepeatCount(ObjectAnimator.INFINITE);
        floatUp.setRepeatMode(ObjectAnimator.REVERSE);
        floatUp.setInterpolator(new AccelerateDecelerateInterpolator());
        floatUp.start();
    }

    public static void startBreatheAnimation(View view) {
        if (view == null) return;
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.08f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.08f);
        scaleX.setDuration(1800);
        scaleY.setDuration(1800);
        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        scaleX.setRepeatMode(ObjectAnimator.REVERSE);
        scaleY.setRepeatMode(ObjectAnimator.REVERSE);
        scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleX.start();
        scaleY.start();
    }

    public static void startSwayAnimation(View view) {
        if (view == null) return;
        ObjectAnimator sway = ObjectAnimator.ofFloat(view, "rotation", -7f, 7f);
        sway.setDuration(2800);
        sway.setRepeatCount(ObjectAnimator.INFINITE);
        sway.setRepeatMode(ObjectAnimator.REVERSE);
        sway.setInterpolator(new AccelerateDecelerateInterpolator());
        sway.start();
    }

    public static void startGlowPulse(View view) {
        if (view == null) return;
        ObjectAnimator pulse = ObjectAnimator.ofFloat(view, "alpha", 0.3f, 0.85f);
        pulse.setDuration(1800);
        pulse.setRepeatCount(ObjectAnimator.INFINITE);
        pulse.setRepeatMode(ObjectAnimator.REVERSE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();
    }

    public static void playEntryAnimation(View view) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setScaleX(0.3f);
        view.setScaleY(0.3f);
        view.setVisibility(View.VISIBLE);
        view.setRotation(-20f);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotation(0f)
                .setDuration(700)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    public static void playCelebrateAnimation(View view) {
        if (view == null) return;
        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.5f, 1f),
                ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.5f, 1f),
                ObjectAnimator.ofFloat(view, "rotation", 0f, 20f, -20f, 0f)
        );
        set.setDuration(700);
        set.setInterpolator(new BounceInterpolator());
        set.start();
    }

    public static void playShakeAnimation(View view) {
        if (view == null) return;
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX", 0f, -35f, 35f, -20f, 20f, -10f, 10f, 0f);
        shake.setDuration(550);
        shake.setInterpolator(new AccelerateDecelerateInterpolator());
        shake.start();
    }

    public static void stopAllAnimations(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.animate().translationY(0f).rotation(0f).scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).start();
    }
}
