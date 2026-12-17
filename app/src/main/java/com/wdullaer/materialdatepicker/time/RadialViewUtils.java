/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.wdullaer.materialdatepicker.time;

import android.animation.Keyframe;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.res.Resources;
import android.view.View;

import com.coppel.rhconecta.dev.R;

/**
 * Utility class that centralises logic shared between {@link RadialSelectorView},
 * {@link RadialTextsView} and {@link CircleView}:
 *
 * <ul>
 *   <li>Circle-radius multiplier resolution (24h vs 12h, VERSION_1 vs VERSION_2).</li>
 *   <li>AM/PM y-center adjustment.</li>
 *   <li>Disappear / reappear {@link ObjectAnimator} construction.</li>
 * </ul>
 *
 * All methods are static so no instance is needed.
 */
public final class RadialViewUtils {

    /** Animation duration shared by disappear and reappear animators (ms). */
    public static final int ANIMATION_DURATION = 500;

    private RadialViewUtils() { /* utility class */ }

    // ─── Circle radius helpers ────────────────────────────────────────────────

    /**
     * Returns the circle-radius multiplier appropriate for the given controller.
     * In 24-hour mode (or VERSION_2) the larger multiplier is used.
     */
    public static float resolveCircleRadiusMultiplier(Resources res,
            TimePickerController controller) {
        if (controller.is24HourMode()
                || controller.getVersion() != TimePickerDialog.Version.VERSION_1) {
            return Float.parseFloat(
                    res.getString(R.string.mdtp_circle_radius_multiplier_24HourMode));
        }
        return Float.parseFloat(res.getString(R.string.mdtp_circle_radius_multiplier));
    }

    /**
     * Returns the AM/PM circle-radius multiplier.
     * Only meaningful when {@link #resolveCircleRadiusMultiplier} returned the 12-hour value.
     */
    public static float resolveAmPmCircleRadiusMultiplier(Resources res) {
        return Float.parseFloat(res.getString(R.string.mdtp_ampm_circle_radius_multiplier));
    }

    /**
     * Adjusts the y-center of a radial view to make room for the AM/PM circles.
     *
     * <p>In 12-hour mode the main circle must be shifted upward by 75 % of the AM/PM circle
     * radius so that the whole picker remains vertically centred.</p>
     *
     * @param yCenter                  Original vertical centre of the view.
     * @param circleRadius             Radius of the main circle (px).
     * @param amPmCircleRadiusMultiplier Multiplier for the AM/PM circle radius.
     * @param is24HourMode             Whether the picker is in 24-hour mode.
     * @return Adjusted y-center value.
     */
    public static int adjustYCenterForAmPm(int yCenter, int circleRadius,
            float amPmCircleRadiusMultiplier, boolean is24HourMode) {
        if (!is24HourMode) {
            int amPmCircleRadius = (int) (circleRadius * amPmCircleRadiusMultiplier);
            yCenter -= amPmCircleRadius * 0.75;
        }
        return yCenter;
    }

    // ─── Animator helpers ─────────────────────────────────────────────────────

    /**
     * Builds a "disappear" {@link ObjectAnimator} for a radial view.
     *
     * <p>The animator shrinks/expands the radius multiplier and fades the alpha to 0.</p>
     *
     * @param target                      The view to animate.
     * @param transitionMidRadiusMultiplier Mid-point radius multiplier.
     * @param transitionEndRadiusMultiplier End-point radius multiplier.
     * @param updateListener              Listener that calls {@link View#invalidate()} on each frame.
     * @return A configured {@link ObjectAnimator}.
     */
    public static ObjectAnimator buildDisappearAnimator(View target,
            float transitionMidRadiusMultiplier,
            float transitionEndRadiusMultiplier,
            ValueAnimator.AnimatorUpdateListener updateListener) {

        float midwayPoint = 0.2f;

        Keyframe kf0 = Keyframe.ofFloat(0f, 1);
        Keyframe kf1 = Keyframe.ofFloat(midwayPoint, transitionMidRadiusMultiplier);
        Keyframe kf2 = Keyframe.ofFloat(1f, transitionEndRadiusMultiplier);
        PropertyValuesHolder radiusDisappear = PropertyValuesHolder.ofKeyframe(
                "animationRadiusMultiplier", kf0, kf1, kf2);

        kf0 = Keyframe.ofFloat(0f, 1f);
        kf1 = Keyframe.ofFloat(1f, 0f);
        PropertyValuesHolder fadeOut = PropertyValuesHolder.ofKeyframe("alpha", kf0, kf1);

        ObjectAnimator animator = ObjectAnimator
                .ofPropertyValuesHolder(target, radiusDisappear, fadeOut)
                .setDuration(ANIMATION_DURATION);
        animator.addUpdateListener(updateListener);
        return animator;
    }

    /**
     * Builds a "reappear" {@link ObjectAnimator} for a radial view.
     *
     * <p>The animator is staggered against the disappear so both transitions feel seamless.</p>
     *
     * @param target                      The view to animate.
     * @param transitionMidRadiusMultiplier Mid-point radius multiplier.
     * @param transitionEndRadiusMultiplier End-point radius multiplier.
     * @param updateListener              Listener that calls {@link View#invalidate()} on each frame.
     * @return A configured {@link ObjectAnimator}.
     */
    public static ObjectAnimator buildReappearAnimator(View target,
            float transitionMidRadiusMultiplier,
            float transitionEndRadiusMultiplier,
            ValueAnimator.AnimatorUpdateListener updateListener) {

        float midwayPoint = 0.2f;
        float delayMultiplier = 0.25f;
        float totalDurationMultiplier = 1f + delayMultiplier;
        int totalDuration = (int) (ANIMATION_DURATION * totalDurationMultiplier);
        float delayPoint = (delayMultiplier * ANIMATION_DURATION) / totalDuration;
        midwayPoint = 1 - (midwayPoint * (1 - delayPoint));

        Keyframe kf0 = Keyframe.ofFloat(0f, transitionEndRadiusMultiplier);
        Keyframe kf1 = Keyframe.ofFloat(delayPoint, transitionEndRadiusMultiplier);
        Keyframe kf2 = Keyframe.ofFloat(midwayPoint, transitionMidRadiusMultiplier);
        Keyframe kf3 = Keyframe.ofFloat(1f, 1);
        PropertyValuesHolder radiusReappear = PropertyValuesHolder.ofKeyframe(
                "animationRadiusMultiplier", kf0, kf1, kf2, kf3);

        kf0 = Keyframe.ofFloat(0f, 0f);
        kf1 = Keyframe.ofFloat(delayPoint, 0f);
        kf2 = Keyframe.ofFloat(1f, 1f);
        PropertyValuesHolder fadeIn = PropertyValuesHolder.ofKeyframe("alpha", kf0, kf1, kf2);

        ObjectAnimator animator = ObjectAnimator
                .ofPropertyValuesHolder(target, radiusReappear, fadeIn)
                .setDuration(totalDuration);
        animator.addUpdateListener(updateListener);
        return animator;
    }

    /**
     * Computes the transition-mid and transition-end radius multipliers from a {@code disappearsOut}
     * flag, following the same convention used across all radial views.
     *
     * @param disappearsOut {@code true} if the numbers disappear outward.
     * @return float[2] where [0] = midMultiplier, [1] = endMultiplier.
     */
    public static float[] computeTransitionMultipliers(boolean disappearsOut) {
        float mid = 1f + (0.05f * (disappearsOut ? -1 : 1));
        float end = 1f + (0.3f  * (disappearsOut ?  1 : -1));
        return new float[]{mid, end};
    }
}
