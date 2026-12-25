/*
 * OrityGL - Copyright (c) 2026 NatzxDev (https://github.com/Natzxdev). All rights reserved.
 * SPDX-License-Identifier: LicenseRef-OGL-1.0
 */
package com.natzxdev.oritygl;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.opengl.*;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public final class MainActivity extends Activity {
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(p, p, p, p);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo);
        root.addView(logo, new LinearLayout.LayoutParams(p * 7, p * 7));

        String[] gpu = detect();
        text("OrityGL", 30);
        text(getString(R.string.status), 16);
        text(getString(R.string.gpu, gpu[0]), 16);
        text(getString(R.string.gles, gpu[1]), 16);
        link(R.string.donate, "https://sociabuzz.com/natzxdev/give");
        link(R.string.repo, "https://github.com/Natzxdev/OrityGL");
        text(getString(R.string.credit), 12);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.BLACK);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void text(String value, int size) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(Color.WHITE);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, 16, 0, 0);
        root.addView(v);
    }

    private void link(int label, String url) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException e) {
                Toast.makeText(this, url, Toast.LENGTH_LONG).show();
            }
        });
        root.addView(b);
    }

    /** Returns {renderer, version} from a temporary 1x1 EGL context. */
    private String[] detect() {
        String unknown = getString(R.string.unknown);
        String[] out = {unknown, unknown};
        EGLDisplay d = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
        int[] v = new int[2];
        if (!EGL14.eglInitialize(d, v, 0, v, 1)) return out;
        EGLConfig[] c = new EGLConfig[1];
        int[] n = new int[1];
        int[] want = {EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT, EGL14.EGL_NONE};
        if (!EGL14.eglChooseConfig(d, want, 0, c, 0, 1, n, 0) || n[0] == 0) return out;
        EGLContext ctx = EGL14.eglCreateContext(d, c[0], EGL14.EGL_NO_CONTEXT,
                new int[]{EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE}, 0);
        EGLSurface s = EGL14.eglCreatePbufferSurface(d, c[0],
                new int[]{EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE}, 0);
        if (EGL14.eglMakeCurrent(d, s, s, ctx)) {
            out[0] = String.valueOf(GLES20.glGetString(GLES20.GL_RENDERER));
            out[1] = String.valueOf(GLES20.glGetString(GLES20.GL_VERSION));
        }
        EGL14.eglMakeCurrent(d, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
        EGL14.eglDestroySurface(d, s);
        EGL14.eglDestroyContext(d, ctx);
        EGL14.eglTerminate(d);
        return out;
    }
}
