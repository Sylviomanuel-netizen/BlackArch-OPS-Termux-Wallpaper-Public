package com.termux.app.style;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.system.Os;
import android.system.ErrnoException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.RejectedExecutionException;
import android.widget.Toast;
import com.termux.app.TermuxActivity;
import com.termux.view.TerminalView;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Wallpaper-only feature. No root, shell execution, network server, or system wallpaper access.
 * Images are selected by the user through Android's picker, sampled to <= 2048 pixels per edge,
 * and stored in app-private storage. Worker threads handle image IO and decode.
 */
public final class TerminalWallpaperManager {
    public static final int REQUEST_PICK_WALLPAPER = 49371;
    private static final int MAX_SOURCE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_IMAGE_EDGE = 2048;
    private static final String FILE_NAME = "terminal-wallpaper.jpg";
    private static final String PREFS_NAME = "terminal_wallpaper_settings";
    private static final String KEY_VISIBILITY = "visibility_percent";
    private static final int DEFAULT_VISIBILITY = 60;

    private final TermuxActivity activity;
    private final TerminalView terminalView;
    private volatile boolean hostDestroyed;
    private static final Object FILE_LOCK = new Object();
    private static final AtomicLong generation = new AtomicLong();
    // Access only while holding FILE_LOCK.
    private static long activeOwnerId;
    private final long ownerId;

    // One active image task, one pending task.
    // Discard obsolete queued work under sustained input.
    private static final ThreadPoolExecutor IMAGE_WORKERS =
        new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(1),
            task -> new Thread(task, "termux-wallpaper-io"),
            new ThreadPoolExecutor.AbortPolicy()
        );

    // Caller must hold FILE_LOCK.
    private void scheduleImageWorkLocked(Runnable work) {
        IMAGE_WORKERS.getQueue().clear();
        try {
            IMAGE_WORKERS.execute(work);
        } catch (RejectedExecutionException error) {
            showMessage("Wallpaper processing unavailable");
        }
    }

    public TerminalWallpaperManager(TermuxActivity activity, TerminalView terminalView) {
        this.activity = activity;
        this.terminalView = terminalView;
        synchronized (FILE_LOCK) {
            ownerId = ++activeOwnerId;
            generation.incrementAndGet();
        }
    }


    /**
     * Invalidates this Activity's wallpaper callbacks.
     * Does not invalidate operations from newer Activities.
     */
    public void onHostDestroyed() {
        synchronized (FILE_LOCK) {
            hostDestroyed = true;
            if (ownerId == activeOwnerId) {
                generation.incrementAndGet();
                IMAGE_WORKERS.getQueue().clear();
            }
        }
    }

    private boolean isCurrentOwner() {
        synchronized (FILE_LOCK) {
            return !hostDestroyed && ownerId == activeOwnerId;
        }
    }

    public void showVisibilityDialog() {
        if (!isCurrentOwner()) return;
        final int previous = Math.max(0, Math.min(100,
            activity.getSharedPreferences(PREFS_NAME, Activity.MODE_PRIVATE)
                .getInt(KEY_VISIBILITY, DEFAULT_VISIBILITY)));

        android.widget.LinearLayout layout =
            new android.widget.LinearLayout(activity);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);

        int padding = Math.round(
            24f * activity.getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        android.widget.TextView label =
            new android.widget.TextView(activity);
        label.setText("Wallpaper visibility: " + previous + "%");

        android.widget.SeekBar slider =
            new android.widget.SeekBar(activity);
        slider.setMax(100);
        slider.setProgress(previous);

        layout.addView(label);
        layout.addView(slider);

        slider.setOnSeekBarChangeListener(
            new android.widget.SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(
                    android.widget.SeekBar seekBar,
                    int progress,
                    boolean fromUser
                ) {
                    if (!isCurrentOwner()) return;
                    label.setText("Wallpaper visibility: " + progress + "%");
                    terminalView.setTerminalWallpaperVisibility(progress);
                }

                @Override
                public void onStartTrackingTouch(
                    android.widget.SeekBar seekBar
                ) {}

                @Override
                public void onStopTrackingTouch(
                    android.widget.SeekBar seekBar
                ) {}
            }
        );

        new android.app.AlertDialog.Builder(activity)
            .setTitle("Wallpaper visibility")
            .setView(layout)
            .setPositiveButton("Save", (dialog, which) -> {
                if (!isCurrentOwner()) return;
                int value = slider.getProgress();
                activity.getSharedPreferences(
                    PREFS_NAME, Activity.MODE_PRIVATE
                ).edit().putInt(KEY_VISIBILITY, value).apply();

                terminalView.setTerminalWallpaperVisibility(value);
            })
            .setNegativeButton("Cancel", (dialog, which) -> {
                if (isCurrentOwner())
                    terminalView.setTerminalWallpaperVisibility(previous);
            })
            .setOnCancelListener(dialog -> {
                if (isCurrentOwner())
                    terminalView.setTerminalWallpaperVisibility(previous);
            })
            .show();
    }

    public void pickWallpaper() {
        if (!isCurrentOwner()) return;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        try {
            activity.startActivityForResult(
                Intent.createChooser(intent, "Select terminal wallpaper"), REQUEST_PICK_WALLPAPER);
        } catch (RuntimeException e) {
            showMessage("No compatible image picker available");
        }
    }

    public void loadSavedWallpaper() {
        int visibility = activity.getSharedPreferences(
            PREFS_NAME, Activity.MODE_PRIVATE
        ).getInt(KEY_VISIBILITY, DEFAULT_VISIBILITY);

        terminalView.setTerminalWallpaperVisibility(visibility);
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            final long requestedGeneration = generation.get();
            scheduleImageWorkLocked(() -> {
                if (hostDestroyed ||
                    generation.get() != requestedGeneration) return;
                File file = activity.getFileStreamPath(FILE_NAME);
                if (!file.isFile()) return;
                Bitmap bitmap = decodeBounded(file);
                if (bitmap != null) applyIfCurrent(bitmap, requestedGeneration, false);
            });
        }
    }

    public void onImageSelected(Uri uri) {
        if (uri == null) return;
        final long requestedGeneration;
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            requestedGeneration = generation.incrementAndGet();
            scheduleImageWorkLocked(() -> {
                File staging = null;
                File encoded = null;
                try {
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    staging = File.createTempFile("wallpaper-import-", ".img", activity.getCacheDir());
                    try (InputStream input = activity.getContentResolver().openInputStream(uri);
                         OutputStream output = new FileOutputStream(staging)) {
                        if (input == null) throw new IOException("Cannot read selected image");
                        byte[] buffer = new byte[8192];
                        int count;
                        int total = 0;
                        while ((count = input.read(buffer)) != -1) {
                            if (hostDestroyed ||
                                generation.get() != requestedGeneration) return;
                            total += count;
                            if (total > MAX_SOURCE_BYTES)
                                throw new IOException("Image exceeds 16 MiB import limit");
                            output.write(buffer, 0, count);
                        }
                    }
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    Bitmap bitmap = decodeBounded(staging);
                    if (bitmap == null) throw new IOException("Cannot decode selected image");
                    if (hostDestroyed ||
                        generation.get() != requestedGeneration) return;

                    encoded = File.createTempFile(
                        "terminal-wallpaper-", ".tmp", activity.getFilesDir());

                    try (FileOutputStream output = new FileOutputStream(encoded)) {
                        if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output))
                            throw new IOException("Could not encode wallpaper");
                        output.getFD().sync();
                    }

                    synchronized (FILE_LOCK) {
                        if (hostDestroyed ||
                            generation.get() != requestedGeneration ||
                            activity.isFinishing() || activity.isDestroyed()) return;

                        File destination = activity.getFileStreamPath(FILE_NAME);

                        try {
                            Os.rename(
                                encoded.getAbsolutePath(),
                                destination.getAbsolutePath());
                        } catch (ErrnoException e) {
                            throw new IOException("Could not commit wallpaper", e);
                        }
                    }

                    applyIfCurrent(bitmap, requestedGeneration, true);
                } catch (IOException | SecurityException e) {
                    showMessage("Wallpaper import failed: " + e.getMessage());
                } finally {
                    if (staging != null && staging.exists()) staging.delete();
                    if (encoded != null && encoded.exists()) encoded.delete();
                }
            });
        }
    }

    public void removeWallpaper() {
        synchronized (FILE_LOCK) {
            if (hostDestroyed || ownerId != activeOwnerId) return;
            generation.incrementAndGet();
            IMAGE_WORKERS.getQueue().clear();

            File file = activity.getFileStreamPath(FILE_NAME);
            if (file.exists() && !file.delete()) {
                showMessage("Could not delete saved wallpaper");
                return;
            }
        }

        terminalView.setTerminalWallpaper(null);
        showMessage("Terminal wallpaper removed");
    }

    private Bitmap decodeBounded(File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0 ||
                bounds.outWidth > 32768 || bounds.outHeight > 32768) return null;

            int sample = 1;
            while (bounds.outWidth / sample > MAX_IMAGE_EDGE ||
                   bounds.outHeight / sample > MAX_IMAGE_EDGE) {
                sample *= 2;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        } catch (RuntimeException | OutOfMemoryError error) {
            return null;
        }
    }

    private void applyIfCurrent(Bitmap bitmap, long requestedGeneration, boolean notify) {
        activity.runOnUiThread(() -> {
            if (!isCurrentOwner() ||
                generation.get() != requestedGeneration ||
                activity.isFinishing() || activity.isDestroyed()) return;
            terminalView.setTerminalWallpaper(bitmap);
            if (notify) showMessage("Terminal wallpaper applied");
        });
    }

    private void showMessage(String message) {
        activity.runOnUiThread(() -> {
            if (isCurrentOwner() &&
                !activity.isFinishing() && !activity.isDestroyed())
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
        });
    }
}
