package com.coppel.rhconecta.dev.views.fragments;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.graphics.ImageDecoder;
import android.os.Build;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ProfileResponse;
import com.coppel.rhconecta.dev.databinding.FragmentProfileBinding;
import com.coppel.rhconecta.dev.presentation.profile_actions.profile_details.ProfileDetailsActivity;
import com.coppel.rhconecta.dev.resources.db.RealmHelper;
import com.coppel.rhconecta.dev.resources.db.models.UserPreference;
import com.coppel.rhconecta.dev.views.activities.HomeActivity;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentCamera;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.CameraUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import java.util.Arrays;

//import butterknife.BindView;
//import butterknife.ButterKnife;

/**
 * A simple {@link Fragment} subclass.
 */
public class ProfileFragment extends Fragment implements View.OnClickListener, DialogFragmentWarning.OnOptionClick,
        DialogFragmentCamera.OnCaptureListener {

    public static final String TAG = ProfileFragment.class.getSimpleName();
    private String[] permissions = {Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    private final int CAMERA_PERMISSIONS_REQUEST_CODE = 10;
    private final int STORAGE_PERMISSIONS_REQUEST_CODE = 15;
    private final int PICK_IMAGE = 20;
    private ProfileDetailsActivity parent;
    private DialogFragmentCamera dialogFragmentCamera;
    private DialogFragmentWarning dialogFragmentWarning;
    private boolean WARNING_PERMISSIONS;
    private ProfileResponse.Response profileResponse;
    private UserPreference userPreferences;
    private OnPictureChangedListener onPictureChanged;
    private FragmentProfileBinding binding;

    ImageView imgvProfile;
    ImageView imgvEdit;
    TextView txvName;
    TextView txvCollaboratorNumberValue;
    TextView txvCenterValue;
    TextView txvPositionValue;
    TextView txvEnterpriseValue;
    TextView txvErh;
    TextView txvErhValue;
    TextView txvManagerValue;
    TextView txvPayrollTypeValue;
    TextView txvAdmissionDateValue;
    TextView txvSeniorityDateValue;
    TextView txvRfcValue;
    TextView txvCurpValue;
    TextView txvNssValue;
    TextView txvEmailValue;
    LinearLayout linPicker;
    ImageView imgvCamera;
    ImageView imgvGallery;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    try {
                        Bitmap selectedImage;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            selectedImage = ImageDecoder.decodeBitmap(ImageDecoder.createSource(parent.getContentResolver(), uri));
                        } else {
                            selectedImage = MediaStore.Images.Media.getBitmap(parent.getContentResolver(), uri);
                        }

                        if (RealmHelper.updateProfileImage(profileResponse.getCorreo(), selectedImage)) {
                            AppUtilities.setProfileImage(parent, profileResponse.getCorreo(), profileResponse.getFotoPerfil(), imgvProfile);
                            if (onPictureChanged != null) {
                                onPictureChanged.pictureChanged();
                            }
                        } else {
                            showErrorSavingImageDialog();
                        }
                    } catch (Exception e) {
                        showErrorSavingImageDialog();
                    }
                }
            });

//    @BindView(R.id.numberImgEdit)
//    ImageView numberImgEdit;
//    @BindView(R.id.editCollaboratorNumberValue)
//    EditText editCollaboratorNumberValue;
//    @BindView(R.id.btnEditNumberCollaborator)
//    ImageView btnEditNumberCollaborator;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_profile, container, false);
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View view  = binding.getRoot();
        //ButterKnife.bind(this, view);

        imgvProfile = binding.imgvProfile;
        imgvEdit = binding.imgvEdit;
        txvName = binding.txvName;
        txvCollaboratorNumberValue = binding.txvCollaboratorNumberValue;
        txvCenterValue = binding.txvCenterValue;
        txvPositionValue = binding.txvPositionValue;
        txvEnterpriseValue = binding.txvEnterpriseValue;
        txvErh = binding.txvErh;
        txvErhValue = binding.txvErhValue;
        txvManagerValue = binding.txvManagerValue;
        txvPayrollTypeValue = binding.txvPayrollTypeValue;
        txvAdmissionDateValue = binding.txvAdmissionDateValue;
        txvSeniorityDateValue = binding.txvSeniorityDateValue;
        txvRfcValue = binding.txvRfcValue;
        txvCurpValue = binding.txvCurpValue;
        txvNssValue = binding.txvNssValue;
        txvEmailValue = binding.txvEmailValue;
        linPicker = binding.linPicker;
        imgvCamera = binding.imgvCamera;
        imgvGallery = binding.imgvGallery;

        setHasOptionsMenu(true);
        parent = (ProfileDetailsActivity) getActivity();
        profileResponse = parent.getProfileResponse();
        userPreferences = RealmHelper.getUserPreferences(profileResponse.getCorreo());
        imgvEdit.setOnClickListener(this);
        imgvCamera.setOnClickListener(this);
        imgvGallery.setOnClickListener(this);

//        numberImgEdit.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                txvCollaboratorNumberValue.setVisibility(View.GONE);
//                numberImgEdit.setVisibility(View.GONE);
//                editCollaboratorNumberValue.setVisibility(View.VISIBLE);
//                btnEditNumberCollaborator.setVisibility(View.VISIBLE);
//                if(editCollaboratorNumberValue.requestFocus()) {
//                    int pos = editCollaboratorNumberValue.getText().length();
//                    editCollaboratorNumberValue.setSelection(pos);
//                    InputMethodManager imm = (InputMethodManager) parent.getSystemService(Context.INPUT_METHOD_SERVICE);
//                    imm.showSoftInput(editCollaboratorNumberValue, InputMethodManager.SHOW_IMPLICIT);
//                }
//            }
//        });

//        btnEditNumberCollaborator.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                editColab();
//            }
//        });

//        editCollaboratorNumberValue.setOnEditorActionListener(new TextView.OnEditorActionListener() {
//            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
//                if (actionId == EditorInfo.IME_ACTION_DONE) {
//                    editColab();
//                    return true;
//                }
//                return false;
//            }
//        });

        initProfile();
        return view;
    }

//    private  void editColab(){
//        String newNumber = editCollaboratorNumberValue.getText().toString();
//        if (parent.editColaborador(newNumber)) {
//            txvCollaboratorNumberValue.setVisibility(View.VISIBLE);
//            numberImgEdit.setVisibility(View.VISIBLE);
//            editCollaboratorNumberValue.setVisibility(View.GONE);
//            btnEditNumberCollaborator.setVisibility(View.GONE);
//            initProfile();
//        }
//    }

    private void initProfile() {
        if (userPreferences != null && userPreferences.getImage() != null && userPreferences.getImage().length > 0) {
            AppUtilities.loadLocalProfileImage(parent, BitmapFactory.decodeByteArray(userPreferences.getImage(), 0, userPreferences.getImage().length), imgvProfile);
        } else {
            AppUtilities.loadServiceProfileImage(parent, profileResponse.getFotoPerfil(), imgvProfile);
        }
        txvName.setText(TextUtilities.capitalizeText(getActivity(),profileResponse.getNombreColaborador()));
        txvCollaboratorNumberValue.setText(profileResponse.getColaborador());
//        editCollaboratorNumberValue.setText(profileResponse.getColaborador());
        txvCenterValue.setText(profileResponse.getCentro() + " - " + profileResponse.getNombreCentro());
        txvPositionValue.setText(profileResponse.getPuesto() + " - " + profileResponse.getNombrePuesto());
        txvEnterpriseValue.setText(profileResponse.getNombreEmpresa());

        /**Se oculta la etiqueta de ERH en caso de que no se obtenga valor en dicho atributo*/
        if(profileResponse.getNombreErh() != null && !profileResponse.getNombreErh().isEmpty()){
            txvErh.setVisibility(View.VISIBLE);
            //txvErhValue.setText(profileResponse.getNombreErh());
            txvErhValue.setText(String.format("%s - %s",String.valueOf(profileResponse.getErh()), profileResponse.getNombreErh()));
            txvErhValue.setVisibility(View.VISIBLE);
        }else {
            txvErh.setVisibility(View.GONE);
            txvErhValue.setText("");
            txvErhValue.setVisibility(View.GONE);
        }

        txvManagerValue.setText(profileResponse.getGte() + " - " + profileResponse.getNombreGte());
        txvPayrollTypeValue.setText(profileResponse.getTipoNominaDescripcion());
        txvAdmissionDateValue.setText(profileResponse.getFechaIngreso());
        txvSeniorityDateValue.setText(profileResponse.getAntiguedad());
        txvRfcValue.setText(profileResponse.getRfc());
        txvCurpValue.setText(profileResponse.getCurp());
        txvNssValue.setText(profileResponse.getNss());
        txvEmailValue.setText(profileResponse.getCorreo());
    }

    @Override
    public void onClick(View view) {

        if(view == binding.imgvEdit){
            if (linPicker.getVisibility() == View.VISIBLE) {
                linPicker.setVisibility(View.GONE);
            } else {
                linPicker.setVisibility(View.VISIBLE);
            }
        } else if (view == binding.imgvCamera) {
            requestCameraPermissions();
            linPicker.setVisibility(View.GONE);
        } else if (view == binding.imgvGallery) {
            openGallery();
            linPicker.setVisibility(View.GONE);
        }
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        menu.clear();
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                parent.onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openGallery() {
        pickMedia.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    private void openCamera() {
        dialogFragmentCamera = new DialogFragmentCamera();
        dialogFragmentCamera.setOnCaptureListener(this);
        dialogFragmentCamera.show(parent.getSupportFragmentManager(), DialogFragmentCamera.TAG);
    }

    private void requestCameraPermissions() {
        if (ContextCompat.checkSelfPermission(parent, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSIONS_REQUEST_CODE);
        } else {
            openCamera();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        switch (requestCode) {
            case PICK_IMAGE:
                if (resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
                    try {

                        Bitmap selectedImage =  MediaStore.Images.Media.getBitmap(parent.getContentResolver(), data.getData());
                        //Bitmap selectedImage = CameraUtilities.saveTemporalImage(MediaStore.Images.Media.getBitmap(parent.getContentResolver(), data.getData())); DEVUELVE EL BITMAP EN NULL

                        if (RealmHelper.updateProfileImage(profileResponse.getCorreo(), selectedImage)) {
                            AppUtilities.setProfileImage(parent, profileResponse.getCorreo(), profileResponse.getFotoPerfil(), imgvProfile);
                        } else {
                            showErrorSavingImageDialog();
                        }
                    } catch (Exception e) {
                        //e.printStackTrace();
                        showErrorSavingImageDialog();
                    }
                }
                break;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case CAMERA_PERMISSIONS_REQUEST_CODE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    showErrorPermissionDialog();
                }
                break;
            case STORAGE_PERMISSIONS_REQUEST_CODE:
                if (AppUtilities.validatePermissions(permissions.length, grantResults)) {
                    openGallery();
                } else {
                    showErrorPermissionDialog();
                }
                break;
        }
    }

    @Override
    public void onLeftOptionClick() {
    }

    @Override
    public void onRightOptionClick() {
        if (WARNING_PERMISSIONS) {
            if (!ActivityCompat.shouldShowRequestPermissionRationale(parent, permissions[0]) &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(parent, permissions[1]) &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(parent, permissions[2])) {
                WARNING_PERMISSIONS = false;
                AppUtilities.openAppSettings(parent);
            }
        }
        dialogFragmentWarning.close();
    }

    @Override
    public void onPictureTaken(Bitmap bitmap) {
        if (bitmap != null) {
            if (RealmHelper.updateProfileImage(profileResponse.getCorreo(), bitmap)) {
                AppUtilities.setProfileImage(parent, profileResponse.getCorreo(), profileResponse.getFotoPerfil(), imgvProfile);
                if (onPictureChanged != null) {
                    onPictureChanged.pictureChanged();
                }
            } else {
                showErrorSavingImageDialog();
            }
        } else {
            showErrorSavingImageDialog();
        }
        dialogFragmentCamera.close();
    }

    private void showErrorSavingImageDialog() {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), getString(R.string.error_save_image), getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    private void showErrorPermissionDialog() {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), getString(R.string.permissions_needed), getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
        WARNING_PERMISSIONS = true;
    }

    public interface OnPictureChangedListener {
        void pictureChanged();
    }

    public void setOnPictureChanged(OnPictureChangedListener onPictureChanged) {
        this.onPictureChanged = onPictureChanged;
    }
}
