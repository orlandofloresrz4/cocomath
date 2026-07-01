package com.example.cocomath.utils;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;

public class AnimationHelper {

    public static void fadeIn(View view, long duration) {
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);
        view.animate().alpha(1f).setDuration(duration).start();
    }

    public static void fadeOut(View view, long duration) {
        view.animate().alpha(0f).setDuration(duration)
                .withEndAction(() -> view.setVisibility(View.GONE)).start();
    }

    public static void slideUp(View view, long duration) {
        view.setTranslationY(view.getHeight());
        view.setVisibility(View.VISIBLE);
        view.animate().translationY(0).setDuration(duration)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    public static void slideDown(View view, long duration) {
        view.animate().translationY(view.getHeight()).setDuration(duration)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> view.setVisibility(View.GONE)).start();
    }

    public static void bounce(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 0.9f, 1.05f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 0.9f, 1.05f, 1f);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(500);
        set.setInterpolator(new BounceInterpolator());
        set.start();
    }

    public static void shake(View view) {
        ObjectAnimator translationX = ObjectAnimator.ofFloat(view, "translationX", 0f, -15f, 15f, -10f, 10f, -5f, 5f, 0f);
        translationX.setDuration(400);
        translationX.setInterpolator(new AccelerateDecelerateInterpolator());
        translationX.start();
    }

    public static void pulse(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.1f, 1f);
        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.setDuration(800);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }
}
