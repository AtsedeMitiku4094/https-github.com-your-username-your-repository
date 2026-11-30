package com.example.myapp;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ImageHelper {

    public static String saveFromUri(Context context, Uri uri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream in = context.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, options);
            in.close();

            int sample = 1;
            while (options.outWidth / sample > 400 || options.outHeight / sample > 400) {
                sample *= 2;
            }
            options.inSampleSize = sample;
            options.inJustDecodeBounds = false;

            in = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, options);
            in.close();
            return saveBitmap(context, bitmap);
        } catch (Exception e) {
            return "";
        }
    }

    public static String saveBitmap(Context context, Bitmap bitmap) {
        if (bitmap == null) {
            return "";
        }
        File file = new File(context.getFilesDir(), "profile_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            return file.getAbsolutePath();
        } catch (IOException e) {
            return "";
        }
    }

    public static void load(ImageView view, String path) {
        if (path == null || path.isEmpty() || !new File(path).exists()) {
            view.setImageResource(R.drawable.ic_avatar);
        } else {
            view.setImageBitmap(BitmapFactory.decodeFile(path));
        }
    }
}