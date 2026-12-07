package com.example.zerocase.ui.investigation;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.zerocase.R;

/** The 4 tabs of an investigation. The Timeline placeholder is replaced in Step 10. */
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
            default: return PlaceholderFragment.newInstance(R.string.placeholder_timeline);
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}