package com.example.zerocase.ui.investigation;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/** The 4 tabs of an investigation. */
public class InvestigationPagerAdapter extends FragmentStateAdapter {

    public InvestigationPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:  return new BoardFragment();
            case 1:  return new LogsFragment();
            case 2:  return new MessagesFragment();
            default: return new TimelineFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}