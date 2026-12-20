// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.util.Log;
import android.view.Display;

/**
 * visionOS output in the Cardboard layout: the whole screen at its physical resolution (a Galaxy
 * S25's 2340x1080 in landscape, so 1170x1080 for each eye) is cut in two, the left eye's half and the
 * right's. display.c draws one SurfaceFlinger layer for each eye.
 *
 * Whether the two pictures are different ones is the guest's: a right-eye frame carries
 * kDisplayEyeRight (kernel/display_link.h). Until the guest sends one, both eyes show the left
 * picture and {@link #real()} is false; the UI says so, as this is not stereo.
 */
final class VisionStereo {
    private static final String TAG = "VisionStereo";
    /** Whether PanelView lays the panel out as two eyes over the whole screen. */
    static volatile boolean active;

    private VisionStereo() {}

    static void enter(Activity a) {
        active = true;
        a.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        try {
            DisplayLink.setStereo(true);
        } catch (UnsatisfiedLinkError e) {
            Log.w(TAG, "no stereo in this build", e);
            active = false;
        }
        Display d = a.getDisplay();
        if (d != null) {
            Display.Mode m = d.getMode();
            Log.i(TAG, "screen " + m.getPhysicalWidth() + "x" + m.getPhysicalHeight()
                    + ", an eye " + Math.max(m.getPhysicalWidth(), m.getPhysicalHeight()) / 2 + "x"
                    + Math.min(m.getPhysicalWidth(), m.getPhysicalHeight()));
        }
    }

    static void leave() {
        active = false;
        try { DisplayLink.setStereo(false); } catch (UnsatisfiedLinkError ignored) { }
    }

    /** True once the guest sends a right-eye picture of its own. */
    static boolean real() {
        try { return active && DisplayLink.stereoIsReal(); } catch (UnsatisfiedLinkError e) { return false; }
    }
}
