package com.example.zerocase.ui.investigation;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.zerocase.R;

/** The 4 tabs of an investigation. Placeholders are replaced in Steps 9 and 10. */
public class InvestigationPagerAdapter extends FragmentStateAdapter {

    public InvestigationPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:  return new BoardFragment();
            case 1:  return PlaceholderFragment.newInstance(R.string.placeholder_logs);
            case 2:  return PlaceholderFragment.newInstance(R.string.placeholder_messages);
            default: return PlaceholderFragment.newInstance(R.string.placeholder_timeline);
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}