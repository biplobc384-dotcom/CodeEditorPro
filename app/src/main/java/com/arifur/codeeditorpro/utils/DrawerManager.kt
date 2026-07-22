package com.arifur.codeeditorpro.utils

import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar

object DrawerManager {
    
    // ড্রয়ার এবং টপ বার সেটআপ করার ফাংশন
    fun setupDrawer(drawerLayout: DrawerLayout, topBar: MaterialToolbar) {
        
        // টপ বারের হ্যামবার্গার (≡) আইকনে ক্লিক করলে ড্রয়ার স্লাইড করে বের হবে
        topBar.setNavigationOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }
    }
    
    // কোনো ফাইল সিলেক্ট করার পর ড্রয়ার অটোমেটিক বন্ধ করার জন্য এটি কাজে লাগবে
    fun closeDrawer(drawerLayout: DrawerLayout) {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        }
    }
}
