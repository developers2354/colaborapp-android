package com.coppel.rhconecta.dev.views.fragments.employmentLetters;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.core.content.ContextCompat;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.CoppelGeneralParameterResponse;
import com.coppel.rhconecta.dev.business.models.LetterGenerateResponse;
import com.coppel.rhconecta.dev.business.models.LetterPreviewResponse;
import com.coppel.rhconecta.dev.business.models.PreviewDataVO;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesConstants;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.databinding.FragmentPreviewLetterBinding;
import com.coppel.rhconecta.dev.views.activities.ConfigLetterActivity;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;

import java.io.File;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_LETTER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_EMAIL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_BANK_CREDIT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_IMSS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_INFONAVIT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_KINDERGARTEN;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_VISA_PASSPORT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_WORK_RECORD;

public class PreviewLetterFragment extends Fragment implements View.OnClickListener, IServicesContract.View,
        DialogFragmentWarning.OnOptionClick,DialogFragmentGetDocument.OnButtonClickListener{

    public static final String TAG = PreviewLetterFragment.class.getSimpleName();
    private ConfigLetterActivity parent;
   // private DialogFragmentLoader dialogFragmentLoader;
    private CoppelServicesPresenter coppelServicesPresenter;

    private DialogFragmentWarning dialogFragmentWarning;
    private String[] permissions = {Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    private final int PERMISSIONS_REQUEST_CODE = 10;

    private DialogFragmentGetDocument dialogFragmentGetDocument;
    /*Content Letter*/
    //@BindView(R.id.header1)
    TextView header1;
    //@BindView(R.id.header2)
    TextView header2;
    //@BindView(R.id.body)
    TextView body;
    //@BindView(R.id.footer1)
    TextView footer1;
    //@BindView(R.id.footer2)
    TextView footer2;

    //@BindView(R.id.editLetter)
    TextView editLetter;

    //@BindView(R.id.btnSend)
    Button btnSend;

    //@BindView(R.id.btnDownload)
    Button btnDownload;

    private DialogFragmentLoader dialogFragmentLoader;

    private File pdf;
    private boolean EXPIRED_SESSION;
    private boolean WARNING_PERMISSIONS;
    private boolean SHARE_PDF;

    private boolean successGenerate = false;
    private int typeLetter;
    private PreviewDataVO previewDataVO;
    private long mLastClickTime = 0;
    private com.coppel.rhconecta.dev.business.interfaces.ILettersNavigation ILettersNavigation;

    private FragmentPreviewLetterBinding binding;

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        ILettersNavigation = (com.coppel.rhconecta.dev.business.interfaces.ILettersNavigation) context;
    }

    public static PreviewLetterFragment getInstance(int tipoCarta){
        PreviewLetterFragment fragment = new PreviewLetterFragment();
        Bundle args = new Bundle();
        args.putInt(BUNDLE_LETTER,tipoCarta);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        typeLetter = getArguments().getInt(BUNDLE_LETTER);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        //View view = inflater.inflate(R.layout.fragment_preview_letter, container, false);
        //ButterKnife.bind(this, view);
        binding = FragmentPreviewLetterBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        header1 = binding.previewLetter.header1;
        header2 = binding.previewLetter.header2;
        body = binding.previewLetter.body;
        footer1 = binding.previewLetter.footer1;
        footer2 = binding.previewLetter.footer2;
        editLetter = binding.editLetter;
        btnSend = binding.btnSend;
        btnDownload = binding.btnDownload;

        setHasOptionsMenu(true);
        parent = (ConfigLetterActivity) getActivity();
        //parent.setToolbarTitle(getString(R.string.bonus));
        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
       // btnNext.setOnClickListener(this);
        editLetter.setOnClickListener(this);
        btnSend.setOnClickListener(this);
        btnDownload.setOnClickListener(this);

        return view;
    }

    private void setContentLetter(){

    if(previewDataVO != null){
        CoppelGeneralParameterResponse.Data<LetterPreviewResponse.Response> dataLetter = previewDataVO.getDataLetter();
        if (dataLetter == null || dataLetter.getResponse() == null) {
            showErrorAndFinish(getString(R.string.error_generic_service));
            return;
        }
        
        String rawHeader1 = dataLetter.getResponse().getEncabezado1();
        String rawHeader2 = dataLetter.getResponse().getEncabezado2();
        String rawCuerpo = dataLetter.getResponse().getCuerpo();
        String rawPie1 = dataLetter.getResponse().getPie1();
        String rawPie2 = dataLetter.getResponse().getPie2();

        String txtHeader1 = rawHeader1 != null ? rawHeader1.replaceAll("\n\n", "<br />") : "";
        String txtHeader2 = rawHeader2 != null ? rawHeader2.replaceAll("\n\n", "<br />") : "";
        String bodyJusfify = "<html><body><p align=\"justify\">" + (rawCuerpo != null ? rawCuerpo : "") + "</p></body></html>";
        String txtFooter1 = null;

        if (rawPie1 != null) {
            txtFooter1 = "<html><body><p align=\"justify\">" + rawPie1 + "</p></body></html>";
        }


        String txtFooter2 = rawPie2 != null ? rawPie2.replaceAll("\n\n","<br />") : "";


        /**/
         txtHeader1 = txtHeader1.replaceAll("<br />", "");
         txtHeader2 = txtHeader2.replaceAll("<br />", "");
         bodyJusfify = bodyJusfify.replaceAll("<br />", "");
         if(txtFooter1 != null) txtFooter1 = txtFooter1.replaceAll("\n\n", "<br />");
         txtFooter2 = txtFooter2.replaceAll("<br />", "");



        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            header1.setText(txtHeader1);
            header2.setText(txtHeader2);
            body.setText(Html.fromHtml(bodyJusfify, Html.FROM_HTML_MODE_COMPACT));
           // if(typeLetter == TYPE_KINDERGARTEN )
               if(txtFooter1 != null && !txtFooter1.isEmpty()) footer1.setText(Html.fromHtml(txtFooter1));
            //else{ footer1.setText(txtFooter1); }
            footer2.setText(txtFooter2);

        } else {
            header1.setText(txtHeader1);
            header2.setText(txtHeader2);
            body.setText(Html.fromHtml(bodyJusfify));
            //if(typeLetter == TYPE_KINDERGARTEN )
            if(txtFooter1 != null && !txtFooter1.isEmpty())footer1.setText(Html.fromHtml(txtFooter1));
           // else { footer1.setText(txtFooter1); }
            footer2.setText(txtFooter2);
        }
        }
    }

    public void setDataLetter(PreviewDataVO previewDataVO){
        this.previewDataVO = previewDataVO;
        setContentLetter();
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


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    public void onClick(View v) {

        if(v == editLetter){
            ILettersNavigation.showFragmentAtPosition(0,previewDataVO);
        } else if (v == btnSend) {
            if (SystemClock.elapsedRealtime() - mLastClickTime < 1000){
                return;
            }
            mLastClickTime = SystemClock.elapsedRealtime();

            onMailClick();
        } else if (v == btnDownload) {
            if (SystemClock.elapsedRealtime() - mLastClickTime < 1000){
                return;
            }
            mLastClickTime = SystemClock.elapsedRealtime();

            onDownloadClick();
        }
    }

    @Override
    public void showResponse(ServicesResponse response) {
        if (response == null) {
            return;
        }
        switch (response.getType()) {
            case ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL:

                successGenerate = true;
                LetterGenerateResponse letterGenerateResponse= (LetterGenerateResponse) response.getResponse();
                if (letterGenerateResponse != null &&
                        letterGenerateResponse.getData() != null &&
                        letterGenerateResponse.getData().getResponse() != null) {
                    String nameFile = String.format("Constancia_%s",getName());
                    pdf = AppUtilities.savePDFFile(
                            requireContext(),
                            nameFile.replace(" ", "_"),
                            letterGenerateResponse.getData().getResponse().getPdf()
                    );
                    if (pdf != null) {
                        SHARE_PDF = true;
                        showGetVoucherReadyDialog(DialogFragmentGetDocument.LETTER_DOWNLOADED,"");
                    } else {
                        showWarningDialog(getString(R.string.error_save_file));
                    }
                } else {
                    showWarningDialog(getString(R.string.error_save_file));
                }
                break;

            case ServicesRequestType.LETTERGENERATE_SENDMAIL:
                successGenerate = true;
                LetterGenerateResponse letterGenerateResponseSend= (LetterGenerateResponse) response.getResponse();
                String message = "";
                if (letterGenerateResponseSend != null &&
                        letterGenerateResponseSend.getData() != null &&
                        letterGenerateResponseSend.getData().getResponse() != null) {
                    message = letterGenerateResponseSend.getData().getResponse().getMensaje();
                }
                if(message == null) message = "";
                if(!message.isEmpty()) message = "\n" + message;

                showGetVoucherReadyDialog(DialogFragmentGetDocument.LETTER_SENT,message);
                break;
        }
    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        switch (coppelServicesError.getType()) {
            case ServicesRequestType.LETTERPREVIEW:

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        dialogFragmentWarning = new DialogFragmentWarning();
                        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), coppelServicesError.getMessage(), getString(R.string.accept));
                        dialogFragmentWarning.setOnOptionClick(new DialogFragmentWarning.OnOptionClick() {
                            @Override
                            public void onLeftOptionClick() {

                            }

                            @Override
                            public void onRightOptionClick() {
                                dialogFragmentWarning.close();
                                getActivity().setResult(Activity.RESULT_OK);
                                getActivity().finish();
                            }
                        });
                        dialogFragmentWarning.show(getActivity().getSupportFragmentManager(), DialogFragmentWarning.TAG);
                        // FIX: Null check para evitar NPE si showProgress() nunca fue llamado
                        if (dialogFragmentLoader != null) dialogFragmentLoader.close();
                    }
                }, 500);

                break;
            case ServicesRequestType.INVALID_TOKEN:
                EXPIRED_SESSION = true;
                showWarningDialog(getString(R.string.expired_session));
                break;

            case ServicesRequestType.LETTERGENERATE_DOWNLOADMAIL:
                showGetVoucherReadyDialog(DialogFragmentGetDocument.LETTER_DOWNLOAD_FAIL,"");
                break;

            case ServicesRequestType.LETTERGENERATE_SENDMAIL:
                showGetVoucherReadyDialog(DialogFragmentGetDocument.LETTER_SEND_FAIL,"");
                break;


        }
    }

    @Override
    public void showProgress() {
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        // FIX: Null check para evitar NPE si showProgress() nunca fue llamado
        if (dialogFragmentLoader != null) dialogFragmentLoader.close();
    }


    @Override
    public void onLeftOptionClick() {
        dialogFragmentWarning.close();
    }

    @Override
    public void onRightOptionClick() {
        if (EXPIRED_SESSION) {
            AppUtilities.closeApp(parent);
        } else if (WARNING_PERMISSIONS) {
            if (!ActivityCompat.shouldShowRequestPermissionRationale(parent, permissions[0]) &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(parent, permissions[1])) {
                AppUtilities.openAppSettings(parent);
            }
        }
        WARNING_PERMISSIONS = false;
        dialogFragmentWarning.close();

    }

    private void showWarningDialog(String message) {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), message, getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    private void showErrorAndFinish(String message) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                dialogFragmentWarning = new DialogFragmentWarning();
                dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), message, getString(R.string.accept));
                dialogFragmentWarning.setOnOptionClick(new DialogFragmentWarning.OnOptionClick() {
                    @Override
                    public void onLeftOptionClick() {
                    }

                    @Override
                    public void onRightOptionClick() {
                        dialogFragmentWarning.close();
                        if (getActivity() != null) {
                            getActivity().finish();
                        }
                    }
                });
                if (getActivity() != null && !getActivity().isFinishing()) {
                    dialogFragmentWarning.show(getActivity().getSupportFragmentManager(), DialogFragmentWarning.TAG);
                }
                if (dialogFragmentLoader != null) dialogFragmentLoader.close();
            }
        }, 500);
    }

    private void showPrintLetter(){
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                dialogFragmentWarning = new DialogFragmentWarning();
                dialogFragmentWarning.setSinlgeOptionData(getString(R.string.attention), getString(R.string.remember_print), getString(R.string.accept));
                dialogFragmentWarning.setOnOptionClick(new DialogFragmentWarning.OnOptionClick() {
                    @Override
                    public void onLeftOptionClick() {
                        dialogFragmentWarning.close();
                        if (SHARE_PDF) {
                            AppUtilities.openPDF(parent, pdf);
                            //AppUtilities.sharePDF(parent, pdf);
                        }
                        SHARE_PDF = false;

                        getActivity().setResult(Activity.RESULT_OK);
                        getActivity().finish();
                    }
                    @Override
                    public void onRightOptionClick() {
                        dialogFragmentWarning.close();

                        if (SHARE_PDF) {
                            AppUtilities.openPDF(parent, pdf);
                            //AppUtilities.sharePDF(parent, pdf);
                        }
                        SHARE_PDF = false;
                        getActivity().setResult(Activity.RESULT_OK);
                        getActivity().finish();
                    }
                });
                dialogFragmentWarning.show(getActivity().getSupportFragmentManager(), DialogFragmentWarning.TAG);
               // dialogFragmentLoader.close();
            }
        }, 500);
    }

    @Override
    public void onSend(String email) {
        if (email != null && !email.isEmpty()) {
            generateLetter(ServicesConstants.SHIPPING_OPTION_SEND_EMAIL,email);
            dialogFragmentGetDocument.close();
        } else {
            dialogFragmentGetDocument.setWarningMessage(getString(R.string.error_email));
        }
    }

    @Override
    public void onAccept() {
        dialogFragmentGetDocument.close();
        if(successGenerate) {
            successGenerate = false;
            showPrintLetter();
        }
    }


    private  void onMailClick(){
        showGetVoucherReadyDialog(DialogFragmentGetDocument.SEND_TO_LETTER,"");
    }

    private  void onDownloadClick(){
        requestPermissions();
    }


    private void requestPermissions() {
        if(Build.VERSION.SDK_INT <= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(parent, permissions[0]) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(parent, permissions[1]) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(permissions, PERMISSIONS_REQUEST_CODE);
            } else {
                String userEmail = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_EMAIL);
                generateLetter(ServicesConstants.SHIPPING_OPTION_DOWNLOAD_PDF,userEmail);
            }
        } else {
            String userEmail = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_EMAIL);
            generateLetter(ServicesConstants.SHIPPING_OPTION_DOWNLOAD_PDF,userEmail);
        }
    }

    private void showGetVoucherReadyDialog(int type,String content) {
        dialogFragmentGetDocument = new DialogFragmentGetDocument();
        dialogFragmentGetDocument.setContentText(content);
        dialogFragmentGetDocument.setType(type, parent);
        if (type == DialogFragmentGetDocument.SEND_TO_LETTER) {
            String userEmail = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_EMAIL);
            dialogFragmentGetDocument.setPreloadedText(userEmail);
        }
        dialogFragmentGetDocument.setOnButtonClickListener(this);
        dialogFragmentGetDocument.show(parent.getSupportFragmentManager(), DialogFragmentGetDocument.TAG);
    }


    private void generateLetter(int actionLetter,String email){

        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        String numEmployer = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_NUM_COLABORADOR);
        coppelServicesPresenter.requestLetterGenerateView(numEmployer,typeLetter,actionLetter,
                email,previewDataVO.getFieldsLetter(),typeLetter == TYPE_KINDERGARTEN ?   previewDataVO.getDataOptional() : null,previewDataVO.isHasStamp(),token);

    }

    private String getName(){
            switch (typeLetter){
                case TYPE_WORK_RECORD:
                    return getString(R.string.file_work_record);
                case TYPE_VISA_PASSPORT:
                    return getString(R.string.file_visa_passport);
                case TYPE_BANK_CREDIT:
                    return getString(R.string.file_bank_credit);
                case TYPE_IMSS:
                    return getString(R.string.file_imss);
                case TYPE_INFONAVIT:
                    return getString(R.string.file_infonavit);
                case TYPE_KINDERGARTEN:
                    return getString(R.string.file_kindergarten);
                default: return "";
        }

    }



}