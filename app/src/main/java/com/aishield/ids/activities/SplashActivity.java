package com.aishield.ids.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.aishield.ids.R;
import com.aishield.ids.repository.UserRepository;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView imgLogo = findViewById(R.id.imgLogo);
        if (imgLogo != null) {
            Animation alphaAnim = AnimationUtils.loadAnimation(this, android.R.anim.fade_in);
            alphaAnim.setDuration(1200);
            imgLogo.startAnimation(alphaAnim);
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            UserRepository userRepository = UserRepository.getInstance(SplashActivity.this);
            if (userRepository.isUserLoggedIn()) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
            finish();
        }, 2000);
    }
}
