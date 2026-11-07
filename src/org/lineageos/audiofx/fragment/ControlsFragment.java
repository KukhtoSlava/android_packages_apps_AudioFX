/*
 * SPDX-FileCopyrightText: 2016 The CyanogenMod Project
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.audiofx.fragment;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.media.AudioDeviceInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;

import androidx.annotation.Nullable;

import com.google.android.material.materialswitch.MaterialSwitch;

import org.lineageos.audiofx.R;
import org.lineageos.audiofx.activity.MasterConfigControl;
import org.lineageos.audiofx.knobs.KnobCommander;
import org.lineageos.audiofx.knobs.KnobContainer;

public class ControlsFragment extends AudioFxBaseFragment {

    private static final String TAG = ControlsFragment.class.getSimpleName();
    private static final boolean DEBUG = false;

    KnobCommander mKnobCommander;
    KnobContainer mKnobContainer;
    MaterialSwitch mReverbSwitch;

    private final CompoundButton.OnCheckedChangeListener mReverbListener
            = (buttonView, isChecked) -> mConfig.setReverbEnabled(isChecked);

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mKnobCommander = KnobCommander.getInstance(getActivity());
    }

    @Override
    public void onPause() {
        MasterConfigControl.getInstance(getActivity()).getCallbacks().removeDeviceChangedCallback(
                mKnobContainer);
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        MasterConfigControl.getInstance(getActivity()).getCallbacks().addDeviceChangedCallback(
                mKnobContainer);
    }

    @Override
    public void updateFragmentBackgroundColors(int color) {
        color = controlAccent(color);
        if (mKnobContainer != null) {
            mKnobContainer.updateKnobHighlights(color);
        }
        if (mReverbSwitch != null) {
            updateSwitchColor(mReverbSwitch, color);
        }
    }


    public void updateEnabledState() {
        final AudioDeviceInfo device = mConfig.getCurrentDevice();
        boolean currentDeviceEnabled = mConfig.isCurrentDeviceEnabled();

        if (DEBUG) {
            Log.d(TAG, "updating with current device: " + device.getType());
        }

        if (mReverbSwitch != null) {
            mReverbSwitch.setChecked(mConfig.getReverbEnabled());
            mReverbSwitch.setEnabled(currentDeviceEnabled);
        }
    }

    /**
     * The preset colors are tuned for the dark knob panel. On the light panel some of
     * them (dance, folk, classical) are too pale, so knob arcs and the switch track get
     * a darker shade there. The equalizer area keeps the original color.
     */
    private int controlAccent(int color) {
        final int nightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        if (nightMode == Configuration.UI_MODE_NIGHT_YES) {
            return color;
        }
        final float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] *= 0.68f;
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private void updateSwitchColor(MaterialSwitch view, int color) {
        ColorStateList trackStates = new ColorStateList(
                new int[][]{
                        new int[]{-android.R.attr.state_enabled},
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{
                        color,
                        color,
                        getResources().getColor(R.color.radial_knob_arc_bg)
                }
        );

        view.setTrackTintList(trackStates);
        view.invalidate();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
            Bundle savedInstanceState) {
        return inflater.inflate(R.layout.controls_generic, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mKnobContainer = view.findViewById(R.id.knob_container);
        mReverbSwitch = view.findViewById(R.id.reverb_switch);

        updateFragmentBackgroundColors(getCurrentBackgroundColor());

        if (mReverbSwitch != null) {
            mReverbSwitch.setOnCheckedChangeListener(mReverbListener);
        }
    }


}
