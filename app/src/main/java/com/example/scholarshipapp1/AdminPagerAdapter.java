package com.example.scholarshipapp1;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AdminPagerAdapter extends FragmentStateAdapter {

    public AdminPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch(position){
            case 0: return new ApplicationsFragment();
            case 1: return new AdminScholarshipsFragment();
            case 2: return new ReportsFragment();
            default: return new ApplicationsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
