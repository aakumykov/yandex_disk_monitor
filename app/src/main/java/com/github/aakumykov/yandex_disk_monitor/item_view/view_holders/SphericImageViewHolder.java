package com.github.aakumykov.yandex_disk_monitor.item_view.view_holders;

import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.github.aakumykov.yandex_disk_monitor.R;
import com.github.aakumykov.yandex_disk_monitor.item_view.ViewHolderCallback;
import com.github.aakumykov.yandex_disk_monitor.model.CloudItem;
import com.gitlab.aakumykov.exception_utils_module.ExceptionUtils;
import com.panoramagl.PLICamera;
import com.panoramagl.PLImage;
import com.panoramagl.PLManager;
import com.panoramagl.PLSphericalPanorama;
import com.panoramagl.utils.PLUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class SphericImageViewHolder extends ItemViewHolder {

    private static final String TAG = SphericImageViewHolder.class.getSimpleName();
    private final PLManager mPlManager;

    public SphericImageViewHolder(@NonNull View itemView, ViewHolderCallback callback) {
        super(itemView, callback);
        ViewGroup sphericImageView = itemView.findViewById(R.id.sphericImageView);

        mPlManager = new PLManager(itemView.getContext());
        mPlManager.setContentView(sphericImageView);

//        mPlManager.activateOrientation();
        mPlManager.setAcceleratedTouchScrollingEnabled(false);
        mPlManager.setAccelerometerEnabled(true);
        mPlManager.setResetEnabled(false);
    }

    @Override
    public void prepare(@NonNull CloudItem cloudItem) {

        final String imageFilePath = cloudItem.getImageFilePath();

        if (null == imageFilePath) {
            showError("Image file path is null.");
            return;
        }

        PLSphericalPanorama panorama = new PLSphericalPanorama();
        final PLICamera camera = panorama.getCamera();
        camera.lookAt(0.0f, 0.0f);

//        PLRotation plRotation = camera.getLookAtRotation();

        camera.setZoomFactor(2f);
        camera.zoomIn(true);


        File file = new File(cloudItem.getImageFilePath());

        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            byte[] bytesArray = new byte[fileInputStream.available()];
            fileInputStream.read(bytesArray);

            panorama.setImage(new PLImage(PLUtils.getBitmap(bytesArray), false));
            mPlManager.setPanorama(panorama);
        }
        catch (IOException e) {
            showError(ExceptionUtils.getErrorMessage(e));
            Log.e(TAG, ExceptionUtils.getErrorMessage(e), e);
//            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void release(@NonNull CloudItem cloudItem) {
        mPlManager.onDestroy();
    }
}
