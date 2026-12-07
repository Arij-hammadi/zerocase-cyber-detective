package com.example.zerocase.ui.investigation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.zerocase.databinding.FragmentPlaceholderBinding;

/** TEMPORARY: stands in for the Logs, Messages and Timeline tabs until Steps 9-10. */
public class PlaceholderFragment extends Fragment {

    private static final String ARG_TEXT = "text";

    public static PlaceholderFragment newInstance(@StringRes int text) {
        Bundle args = new Bundle();
        args.putInt(ARG_TEXT, text);
        PlaceholderFragment fragment = new PlaceholderFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FragmentPlaceholderBinding b = FragmentPlaceholderBinding.inflate(inflater, container, false);
        b.placeholderText.setText(requireArguments().getInt(ARG_TEXT));
        return b.getRoot();
    }
}