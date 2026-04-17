package ru.kapustnicova.bookdepository;

import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import java.io.File;

public class PhotoDialogFragment extends DialogFragment {

    private static final String ARG_PHOTO_PATH = "photo_path";
    private ImageView mPhotoView;

    public static PhotoDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        PhotoDialogFragment fragment = new PhotoDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        String photoPath = getArguments().getString(ARG_PHOTO_PATH);

        View v = LayoutInflater.from(getActivity())
                .inflate(R.layout.dialog_photo, null);

        mPhotoView = v.findViewById(R.id.dialog_photo);

        if (photoPath != null && new File(photoPath).exists()) {
            // масштабируем изображение под экран
            Bitmap bitmap = PictureUtils.getScaledBitmap(photoPath, getActivity());
            mPhotoView.setImageBitmap(bitmap);
        } else {
            mPhotoView.setImageDrawable(null);
        }

        return new AlertDialog.Builder(getActivity())
                .setView(v)
                .setTitle("Обложка книги")
                .setPositiveButton("Закрыть", null)
                .create();
    }
}