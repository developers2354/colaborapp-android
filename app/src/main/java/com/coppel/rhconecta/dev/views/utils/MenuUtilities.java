package com.coppel.rhconecta.dev.views.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;

import androidx.appcompat.content.res.AppCompatResources;

import com.coppel.rhconecta.dev.CoppelApp;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.Configuration.AppConfig;
import com.coppel.rhconecta.dev.business.models.VoucherResponseV2;
import com.coppel.rhconecta.dev.resources.db.RealmHelper;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.resources.db.models.NotificationsUser;
import com.coppel.rhconecta.dev.resources.db.models.UserPreference;
import com.coppel.rhconecta.dev.resources.db.models.MainSection;
import com.coppel.rhconecta.dev.resources.db.models.SectionDb;
import com.coppel.rhconecta.dev.views.fragments.badge.BadgeUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.realm.Realm;
import io.realm.RealmList;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_BADGE;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_BENEFICIOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_BIENESTAR_INTEGRAL;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_CALCULATOR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_CARTASCONFIG;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_CELULA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_COMUNICADOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_CONVENCION;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_COVID_SURVEY;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_HOLIDAYS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_LINEA_DE_DENUNCIA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_QR;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_SAVINGS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_STAYHOME;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_COCREA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_TRAVEL_EXPENSES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_VACANCIES;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_VISIONARIOS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.ENDPOINT_LINKS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.FLAG_ICONS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.TITLE_COCREA;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.BLOCK_WHEATHER;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.TITLE_WHEATHER;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.USER_ACCESS;
import static com.coppel.rhconecta.dev.business.Configuration.AppConfig.YES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_AGUINALDO;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_FONDOAHORRO;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_GASOLINA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_NOMINA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_PENSION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.ICON_PTU;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_APP_BIENESTAR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_BADGE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_BENEFITS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CALCULATOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CELULA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_LINEA_DE_DENUNCIA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_MY_MOVEMENTS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COLLABORATOR_AT_HOME;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COLLAGE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COVID_SURVEY;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_EXPENSES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAYS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAYS_COL;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_HOLIDAYS_GTE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_LETTERS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_NOTICE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_QR_CODE;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_SAVING_FUND;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_COCREA;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_VACANTES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_VISIONARIES;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_WHEATHER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_ID_CONVENCION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_INTERAL_VACANCY;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.OPTION_CONVENCION;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_EMPRESA;
import static io.realm.Realm.getApplicationContext;

public class MenuUtilities {
    static Map<String, Integer> sectionsMap = null;
    static Map<String, Integer> subSectionsMap = null;

    public static List<MainSection> getMainSection() {
        return RealmHelper.getListSection();
    }

    public static List<SectionDb> getSubSection() {
        return RealmHelper.getListSubSection();
    }

    public static Map<String, Integer> getSectionsMap() {
        if (sectionsMap == null) {
            sectionsMap = new HashMap<>();
            sectionsMap.put(OPTION_VISIONARIES, 1);
            sectionsMap.put(OPTION_NOTICE, 2);
            sectionsMap.put(OPTION_BENEFITS, 3);
            sectionsMap.put(OPTION_COCREA, 4);
            sectionsMap.put(OPTION_COVID_SURVEY, 5);
            sectionsMap.put(OPTION_WHEATHER, 6);
            sectionsMap.put(OPTION_COLLAGE, 7);
            sectionsMap.put(AppConstants.OPTION_PROFILE, 8);
            sectionsMap.put(OPTION_SAVING_FUND, 9);
            sectionsMap.put(OPTION_LETTERS, 10);
            sectionsMap.put(OPTION_EXPENSES, 11);
            sectionsMap.put(AppConstants.OPTION_EXPENSES_COL, 12);
            sectionsMap.put(AppConstants.OPTION_EXPENSES_GTE, 13);
            sectionsMap.put(OPTION_HOLIDAYS, 14);
            sectionsMap.put(OPTION_HOLIDAYS_COL, 15);
            sectionsMap.put(OPTION_HOLIDAYS_GTE, 16);
            sectionsMap.put(AppConstants.OPTION_PAYROLL_VOUCHER, 17);
            sectionsMap.put(OPTION_COLLABORATOR_AT_HOME, 18);
            sectionsMap.put(OPTION_QR_CODE, 20);
            sectionsMap.put(OPTION_INTERAL_VACANCY, 21);
            sectionsMap.put(OPTION_CALCULATOR, 22);
        }
        return sectionsMap;
    }

    public static Map<String, Integer> getSubSectionsMap() {
        if (subSectionsMap == null) {
            subSectionsMap = new HashMap<>();
            subSectionsMap.put(AppConstants.OPTION_REMOVE, 2);
            subSectionsMap.put(AppConstants.OPTION_PAY, 3);
            subSectionsMap.put(AppConstants.OPTION_ADITIONAL_SAVED, 4);
            subSectionsMap.put(AppConstants.OPTION_WORK_RECORD, 5);
            subSectionsMap.put(AppConstants.OPTION_VISA_PASSPORT, 6);
            subSectionsMap.put(AppConstants.OPTION_BANK_CREDIT, 7);
            subSectionsMap.put(AppConstants.OPTION_INFONAVIT, 8);
            subSectionsMap.put(AppConstants.OPTION_IMSS, 9);
            subSectionsMap.put(AppConstants.OPTION_KINDERGARTEN, 10);
            subSectionsMap.put(AppConstants.OPTION_AUTHORIZE_REQUESTS, 11);
            subSectionsMap.put(AppConstants.OPTION_CONTROLS_LIQ, 12);
            subSectionsMap.put(AppConstants.OPTION_HOLIDAY_REQUESTS, 13);
            subSectionsMap.put(AppConstants.OPTION_CALENDAR_GRAL, 14);
            subSectionsMap.put(AppConstants.OPTION_ADITIONAL_DAYS, 15);
            subSectionsMap.put(AppConstants.OPTION_PAYROLL_VOUCHER, 16);
            subSectionsMap.put(AppConstants.OPTION_BONUS, 17);
            subSectionsMap.put(AppConstants.OPTION_GAS, 18);
            subSectionsMap.put(AppConstants.OPTION_PTU, 19);
            subSectionsMap.put(AppConstants.OPTION_ALIMONY, 20);
            subSectionsMap.put(OPTION_SAVING_FUND, 21);
            subSectionsMap.put(OPTION_MY_MOVEMENTS, 22);
        }
        return subSectionsMap;
    }

    /**
     *
     */
    public static List<HomeMenuItem> getHomeMenuItems(Context context, String email, boolean isSlide, int[] notifications, boolean enableCoCrea) {

        JsonObject links = AppUtilities.getJsonObjectFromSharedPreferences(context, ENDPOINT_LINKS);
        String title_cocrea = AppUtilities.getStringFromSharedPreferences(context, TITLE_COCREA);
        if (title_cocrea == null || title_cocrea.isEmpty())
            title_cocrea = context.getString(R.string.title_cocrea);

        String title_wheather = AppUtilities.getStringFromSharedPreferences(context, TITLE_WHEATHER);
        if (title_wheather == null || title_wheather.isEmpty())
            title_wheather = context.getString(R.string.title_wheather);

        Map<String, Integer> sections = getSectionsMap();
        /*Setamos el menu por default*/
        ArrayList<HomeMenuItem> listMenuDefault = new ArrayList<>(Arrays.asList(
                new HomeMenuItem(context.getString(R.string.notices), OPTION_NOTICE, notifications[0]), //2
                new HomeMenuItem(context.getString(R.string.payroll_voucher), AppConstants.OPTION_PAYROLL_VOUCHER),//17
                new HomeMenuItem(context.getString(R.string.benefits), OPTION_BENEFITS), //3
                new HomeMenuItem(context.getString(R.string.badge), OPTION_BADGE),
                new HomeMenuItem(context.getString(R.string.loan_saving_fund), OPTION_SAVING_FUND),//9
                new HomeMenuItem(context.getString(R.string.title_linea_denuncia), OPTION_LINEA_DE_DENUNCIA),//NUEVA
                new HomeMenuItem(context.getString(R.string.employment_letters), OPTION_LETTERS),//10
                new HomeMenuItem(context.getString(R.string.travel_expenses), OPTION_EXPENSES),//11
                new HomeMenuItem(context.getString(R.string.request_holidays), OPTION_HOLIDAYS),//14
                new HomeMenuItem(context.getString(R.string.title_collage), OPTION_COLLAGE),//7
                new HomeMenuItem(context.getString(R.string.visionaries), OPTION_VISIONARIES, notifications[1]), //1
                new HomeMenuItem(context.getString(R.string.collaborator_at_home), OPTION_COLLABORATOR_AT_HOME, notifications[2]),//18
                new HomeMenuItem(context.getString(R.string.qrCode), OPTION_QR_CODE),//20
                new HomeMenuItem(context.getString(R.string.covid_survey_title), OPTION_COVID_SURVEY),//5
                new HomeMenuItem(title_wheather, OPTION_WHEATHER),//6
                new HomeMenuItem(context.getString(R.string.entry_home_vacantes), OPTION_VACANTES),
                new HomeMenuItem(context.getString(R.string.title_calculator), OPTION_CALCULATOR),
                new HomeMenuItem(context.getString(R.string.celula), OPTION_CELULA),
                new HomeMenuItem(context.getString(R.string.convencion), OPTION_CONVENCION),
                new HomeMenuItem(context.getString(R.string.bienestar_integral), OPTION_APP_BIENESTAR)


        ));

        if(blockCompanyAccess()){
            listMenuDefault.remove(3);
            Log.d("prueba", "bloqueando icono de gafete");
        }

        List<MainSection> mainSections = RealmHelper.getListSection();

        if (enableCoCrea) {
            listMenuDefault.add(new HomeMenuItem(title_cocrea, OPTION_COCREA)); //4
        }

        HashMap<String, HomeMenuItem> mapNames = new HashMap<>();

        String numgColaborator = AppUtilities.getStringFromSharedPreferences(
                CoppelApp.getContext(),
                SHARED_PREFERENCES_NUM_COLABORADOR
        );

        List<NotificationsUser> notificationSaved = RealmHelper.getNotifications(numgColaborator);

        Map<Integer, Integer> mapNotification = new HashMap<>();
        mapNotification.put(9, 0);//fondo
        mapNotification.put(10, 0);//Vacaciones
        mapNotification.put(11, 0);//Gastos

        if (notificationSaved != null) {
            for (NotificationsUser notification : notificationSaved) {
                int count = mapNotification.get(notification.getID_SISTEMA()) + 1;
                mapNotification.put(
                        notification.getID_SISTEMA(),
                        count
                );
            }
        }

        for (HomeMenuItem item : listMenuDefault)
            mapNames.put(item.getTAG(), item);

        UserPreference userPreferences = RealmHelper.getUserPreferences(email);
        ArrayList<HomeMenuItem> homeMenuItems = new ArrayList<>();

        if (userPreferences != null && userPreferences.getMenuItems() != null && userPreferences.getMenuItems().size() > 0 && !isSlide) {

            RealmList<HomeMenuItem> menus = userPreferences.getMenuItems();

            // Identificamos qué tiene el usuario actualmente
            Map<String, HomeMenuItem> savedItemsMap = new HashMap<>();
            List<String> savedTags = new ArrayList<>();
            for (HomeMenuItem item : menus) {
                savedItemsMap.put(item.getTAG(), item);
                savedTags.add(item.getTAG());
            }

            // RECONSTRUCCIÓN INTELIGENTE
            // Creamos una lista temporal basada en lo que el usuario YA ORDENÓ
            ArrayList<HomeMenuItem> synchronizedList = new ArrayList<>(menus);

            //  INSERTAR SOLO LO NUEVO EN SU POSICIÓN "IDEAL"
            // Iteramos la lista default para encontrar qué iconos NO tiene el usuario
            for (int i = 0; i < listMenuDefault.size(); i++) {
                HomeMenuItem defaultItem = listMenuDefault.get(i);

                if (!savedTags.contains(defaultItem.getTAG())) {
                    // Si el icono es nuevo (como el Gafete la primera vez),
                    // lo insertamos en la posición 'i' que definiste en listMenuDefault
                    if (i <= synchronizedList.size()) {
                        synchronizedList.add(i, defaultItem);
                    } else {
                        synchronizedList.add(defaultItem);
                    }
                    // Actualizamos savedTags para evitar duplicados si hubiera inconsistencias
                    savedTags.add(defaultItem.getTAG());
                }
            }

            Realm realm = Realm.getDefaultInstance();
            try {
                if (!realm.isInTransaction()) realm.beginTransaction();

                // Actualizamos la lista de Realm con el nuevo contenido pero manteniendo el orden
                menus.clear();
                menus.addAll(synchronizedList);

                for (int i = 0; i < menus.size(); i++) {
                        /* Sincronización de Notificaciones */
                        /*Actualizamos el nombre de las opciones del menu guardadas*/
                        if (menus.get(i).getName().compareToIgnoreCase(mapNames.get(menus.get(i).getTAG()).getName()) != 0) {
                            menus.get(i).setName(mapNames.get(menus.get(i).getTAG()).getName());
                        }


                        /***Notificaciones de Fondo de ahorro**/
                        if (menus.get(i).getTAG().equals(OPTION_SAVING_FUND)) { // agrega notificaciones a vacaciones
                            if (mapNotification.containsKey(9)) {
                                menus.get(i).setNotifications(mapNotification.get(9));
                            }
                        }


                        /***Notificaciones de Vacaciones**/
                        if (menus.get(i).getTAG().equals(OPTION_HOLIDAYS)) { // agrega notificaciones a vacaciones
                            if (mapNotification.containsKey(10)) {
                                menus.get(i).setNotifications(mapNotification.get(10));
                            }
                        }

                        /***Notificaciones de Gastos de viaje**/
                        if (menus.get(i).getTAG().equals(OPTION_EXPENSES)) { // agrega notificaciones a vacaciones
                            if (mapNotification.containsKey(11)) {
                                menus.get(i).setNotifications(mapNotification.get(11));
                            }
                        }

                        if (menus.get(i).getTAG().equals(OPTION_NOTICE)) { // agrega notificaciones a comunicados
                            if (notifications.length > 0) {
                                menus.get(i).setNotifications(notifications[0]);
                            }
                        }

                        if (menus.get(i).getTAG().equals(OPTION_VISIONARIES)) { // agrega notificaciones a videos visionarios
                            if (notifications.length > 1) {
                                menus.get(i).setNotifications(notifications[1]);
                            }
                        }

                        if (menus.get(i).getTAG().equals(OPTION_COLLABORATOR_AT_HOME)) { // agrega notificaciones a videos colaborador en casa
                            if (notifications.length > 1) {
                                menus.get(i).setNotifications(notifications[2]);
                            }
                        }
                    }
                realm.commitTransaction();
            } catch (Exception e) {
                if (realm.isInTransaction()) realm.cancelTransaction();
                Log.e("MenuUtilities", "Error actualizando menu: " + e.getMessage());
            } finally {
                realm.close();
            }

            homeMenuItems.addAll(menus);
        } else {
            homeMenuItems.addAll(listMenuDefault);
        }

        // Se verifica la visibilidad de las opciones
        //boolean blockStayHome = AppUtilities.getStringFromSharedPreferences(context, BLOCK_STAYHOME).equals(YES);
        //boolean blockQr = AppUtilities.getStringFromSharedPreferences(context, BLOCK_QR).equals(YES);
        //boolean blockCovidSurvey = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COVID_SURVEY).equals(YES);
        //boolean blockCoCrea = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COCREA).equals(YES);
        //boolean blockWheather = AppUtilities.getStringFromSharedPreferences(context, BLOCK_WHEATHER).equals(YES);
        //boolean blocklineaDenuncia = AppUtilities.getStringFromSharedPreferences(context, BLOCK_LINEA_DE_DENUNCIA).equals(YES);
        //boolean blockBenefits = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BENEFICIOS).equals(YES);
        //boolean blockLetters = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CARTASCONFIG).equals(YES);
        //boolean blockHolidays = AppUtilities.getStringFromSharedPreferences(context, BLOCK_HOLIDAYS).equals(YES);
        //boolean blockSavings = AppUtilities.getStringFromSharedPreferences(context, BLOCK_SAVINGS).equals(YES);
        //boolean blockTravelExpenses = AppUtilities.getStringFromSharedPreferences(context, BLOCK_TRAVEL_EXPENSES).equals(YES);
        //boolean blockVisionaries = AppUtilities.getStringFromSharedPreferences(context, BLOCK_VISIONARIOS).equals(YES);
       //boolean blockNotices = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COMUNICADOS).equals(YES);
        //boolean blockVacancies = AppUtilities.getStringFromSharedPreferences(context, BLOCK_VACANCIES).equals(YES);
        boolean flagIcons = AppUtilities.getStringFromSharedPreferences(context, FLAG_ICONS).equals(YES);
        //boolean blockCalculator = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CALCULATOR).equals(YES);
        //boolean blockCelula = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CELULA).equals(YES);
        //boolean blockBadge = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BADGE).equals(YES);
        //boolean blockConvencion = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CONVENCION).equals(YES);
        //boolean blockBienestar = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BIENESTAR_INTEGRAL).equals(YES);


        ArrayList<HomeMenuItem> response = new ArrayList<>();
        if (isSlide) {
            response.add(new HomeMenuItem(context.getString(R.string.title_home), AppConstants.OPTION_HOME));
        }

        HomeMenuItem badgeItem = null;

        if (MenuUtilities.isFilial(context)) {
            Integer index = null;
            for (HomeMenuItem item : homeMenuItems) {
                index = sections.get(item.getTAG());
                if (index != null && findItem(mainSections, index))
                    response.add(item);
            }
        } else {
            boolean userAccess = !userAccess(numgColaborator, context);
            //boolean blockCompanyAccess = blockCompanyAccess();
            //boolean blockConvencionAccess = !blockConvencion();

            /*for (HomeMenuItem item : homeMenuItems) {
                if (item.getTAG().equals(OPTION_COLLABORATOR_AT_HOME) && blockStayHome && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_QR_CODE) && blockQr)
                    continue;
                if (item.getTAG().equals(OPTION_COVID_SURVEY) && blockCovidSurvey)
                    continue;
                if (item.getTAG().equals(OPTION_COCREA) && blockCoCrea && userAccess ) //|| (item.getTAG().equals(OPTION_COCREA) && !enableCoCrea))
                    continue;
                if (item.getTAG().equals(OPTION_WHEATHER) && blockWheather)
                    continue;
                if (item.getTAG().equals(OPTION_LINEA_DE_DENUNCIA) && blocklineaDenuncia && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_BENEFITS) && blockBenefits && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_LETTERS) && blockLetters && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_HOLIDAYS) && blockHolidays && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_SAVING_FUND) && blockSavings && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_EXPENSES) && blockTravelExpenses && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_VISIONARIES) && blockVisionaries && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_NOTICE) && blockNotices && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_VACANTES) && blockVacancies && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_CALCULATOR) && blockCalculator && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_CELULA) && blockCelula && userAccess)
                    continue;
                if (item.getTAG().equals(OPTION_BADGE) && blockBadge && userAccess || (item.getTAG().equals(OPTION_BADGE) && blockCompanyAccess))
                    continue;
                if (item.getTAG().equals(OPTION_CONVENCION) && blockConvencion && userAccess || (item.getTAG().equals(OPTION_CONVENCION) && blockConvencionAccess))
                    continue;
                if (item.getTAG().equals(OPTION_APP_BIENESTAR) && blockBienestar && userAccess )
                    continue;

                response.add(item);
            }*/
            for (HomeMenuItem item : homeMenuItems) {
                if (!isItemBlocked(context,item, userAccess)) {
                    response.add(item);
                }
            }
        }
        return response;
    }
    private static boolean isItemBlocked(Context context, HomeMenuItem item, boolean userAccess ) {
        String tag = item.getTAG();
        boolean blockQr = AppUtilities.getStringFromSharedPreferences(context, BLOCK_QR).equals(YES);
        boolean blockCovidSurvey = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COVID_SURVEY).equals(YES);
        boolean blockWheather = AppUtilities.getStringFromSharedPreferences(context, BLOCK_WHEATHER).equals(YES);
        boolean blockCompanyAccess = blockCompanyAccess();
        boolean blockConvencionAccess = !blockConvencion();
        boolean blockStayHome = AppUtilities.getStringFromSharedPreferences(context, BLOCK_STAYHOME).equals(YES);
        boolean blockCoCrea = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COCREA).equals(YES);
        boolean blocklineaDenuncia = AppUtilities.getStringFromSharedPreferences(context, BLOCK_LINEA_DE_DENUNCIA).equals(YES);
        boolean blockBenefits = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BENEFICIOS).equals(YES);
        boolean blockLetters = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CARTASCONFIG).equals(YES);
        boolean blockHolidays = AppUtilities.getStringFromSharedPreferences(context, BLOCK_HOLIDAYS).equals(YES);
        boolean blockSavings = AppUtilities.getStringFromSharedPreferences(context, BLOCK_SAVINGS).equals(YES);
        boolean blockTravelExpenses = AppUtilities.getStringFromSharedPreferences(context, BLOCK_TRAVEL_EXPENSES).equals(YES);
        boolean blockVisionaries = AppUtilities.getStringFromSharedPreferences(context, BLOCK_VISIONARIOS).equals(YES);
        boolean blockNotices = AppUtilities.getStringFromSharedPreferences(context, BLOCK_COMUNICADOS).equals(YES);
        boolean blockVacancies = AppUtilities.getStringFromSharedPreferences(context, BLOCK_VACANCIES).equals(YES);
        boolean blockCalculator = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CALCULATOR).equals(YES);
        boolean blockCelula = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CELULA).equals(YES);
        boolean blockBadge = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BADGE).equals(YES);
        boolean blockConvencion = AppUtilities.getStringFromSharedPreferences(context, BLOCK_CONVENCION).equals(YES);
        boolean blockBienestar = AppUtilities.getStringFromSharedPreferences(context, BLOCK_BIENESTAR_INTEGRAL).equals(YES);

        if (tag == null) {
            return false;
        }

        // Casos independientes de userAccess
        if (tag.equals(OPTION_QR_CODE) && blockQr) return true;
        if (tag.equals(OPTION_COVID_SURVEY) && blockCovidSurvey) return true;
        if (tag.equals(OPTION_WHEATHER) && blockWheather) return true;
        if (tag.equals(OPTION_BADGE) && blockCompanyAccess) return true;
        if (tag.equals(OPTION_CONVENCION) && blockConvencionAccess) return true;

        // Casos que requieren userAccess == true
        if (userAccess) {
            switch (tag) {
                case OPTION_COLLABORATOR_AT_HOME:
                    return blockStayHome;
                case OPTION_COCREA:
                    return blockCoCrea;
                case OPTION_LINEA_DE_DENUNCIA:
                    return blocklineaDenuncia;
                case OPTION_BENEFITS:
                    return blockBenefits;
                case OPTION_LETTERS:
                    return blockLetters;
                case OPTION_HOLIDAYS:
                    return blockHolidays;
                case OPTION_SAVING_FUND:
                    return blockSavings;
                case OPTION_EXPENSES:
                    return blockTravelExpenses;
                case OPTION_VISIONARIES:
                    return blockVisionaries;
                case OPTION_NOTICE:
                    return blockNotices;
                case OPTION_VACANTES:
                    return blockVacancies;
                case OPTION_CALCULATOR:
                    return blockCalculator;
                case OPTION_CELULA:
                    return blockCelula;
                case OPTION_BADGE:
                    return blockBadge;
                case OPTION_CONVENCION:
                    return blockConvencion;
                case OPTION_APP_BIENESTAR:
                    return blockBienestar;
                default:
                    return false;
            }
        }

        return false;
    }
    public static Drawable getIconByTag(String tag, Context context) {
        Drawable icon = null;
        switch (tag) {
            case AppConstants.OPTION_HOME:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_home);
                break;
            case OPTION_NOTICE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_notices);
                break;
            case AppConstants.OPTION_PAYROLL_VOUCHER:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_payroll);
                break;
            case OPTION_BENEFITS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_benefits);
                break;
            case OPTION_SAVING_FUND:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_saving_fund);
                break;
            case OPTION_VISIONARIES:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_visionaries);
                break;
            case OPTION_COLLABORATOR_AT_HOME:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_collaborator_at_home);
                break;
            case AppConstants.OPTION_POLL:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_poll);
                break;
            case AppConstants.OPTION_BONUS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_bonus);
                break;
            case AppConstants.OPTION_GAS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_gas);
                break;
            case AppConstants.OPTION_PTU:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_ptu);
                break;
            case AppConstants.OPTION_ALIMONY:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_alimony);
                break;
            case OPTION_LETTERS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_cartaslaborales);
                break;
            case AppConstants.OPTION_WORK_RECORD:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_constancia_laboral);
                break;
            case AppConstants.OPTION_VISA_PASSPORT:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_visa_pasaporte);
                break;
            case AppConstants.OPTION_BANK_CREDIT:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_credito_bancario);
                break;
            case AppConstants.OPTION_IMSS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_imss);
                break;
            case AppConstants.OPTION_INFONAVIT:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_infonavit);
                break;
            case AppConstants.OPTION_KINDERGARTEN:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_guarderia);
                break;

            case OPTION_EXPENSES:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_gastos_viaje);
                break;

            case OPTION_HOLIDAYS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_vacaciones);
                break;
            default:
                icon = getIconByTagExt(icon,tag,context);
        }
        return icon;
    }
    public static Drawable getIconByTagExt(Drawable icon,String tag, Context context) {
        switch (tag) {
            case OPTION_COLLAGE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_universidad_corporativa);
                break;
            /**Iconos para menu con iconos*/
            case AppConstants.OPTION_MENU_COLABORATOR:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_colaborator);
                break;
            case AppConstants.OPTION_MENU_GTE:
            case AppConstants.OPTION_MENU_SUBSTITUTE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_manager);
                break;
            case AppConstants.OPTION_HOLIDAY_REQUESTS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_vacations_request);
                break;
            case AppConstants.OPTION_CALENDAR_GRAL:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_calendar_gral);
                break;
            case AppConstants.OPTION_ADITIONAL_DAYS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_aditional_days);
                break;
            case AppConstants.OPTION_AUTHORIZE_REQUESTS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_authorize);
                break;
            case AppConstants.OPTION_CONTROLS_LIQ:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_active_controls);
                break;
            case AppConstants.OPTION_REMOVE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_withdraw);
                break;
            case AppConstants.OPTION_ADITIONAL_SAVED:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_aditional_savings);
                break;
            case AppConstants.OPTION_PAY:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_icn_pay);
                break;
            case OPTION_QR_CODE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_scanqr_web);
                break;
            case OPTION_COVID_SURVEY:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_covid);
                break;
            case OPTION_COCREA:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_cocrea);
                break;
            case OPTION_WHEATHER:
                icon = AppCompatResources.getDrawable(context, R.drawable.clima);
                break;
            case OPTION_MY_MOVEMENTS:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_movements);
                break;
            case OPTION_VACANTES:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_vacancies);
                break;
            case OPTION_LINEA_DE_DENUNCIA:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_linea_denuncia);
                break;
            case OPTION_CALCULATOR:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_calculadora);
                break;
            case OPTION_CELULA:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_celula);
                break;
            case OPTION_APP_BIENESTAR:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_bienestar);
                break;
            case OPTION_BADGE:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_badge);
                BadgeUtils.INSTANCE.startBadgePreload(getApplicationContext(), new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        //Log.i("prueba", "Precarga completada en el callback.");
                        return Unit.INSTANCE;
                    }
                });
                break;
            case OPTION_CONVENCION:
                icon = AppCompatResources.getDrawable(context, R.drawable.ic_badge);
                break;
        }
        return icon;
    }

    public static List<HomeMenuItem> getPayrollMenu(Context context, VoucherResponseV2.Response voucherResponse) {
        List<HomeMenuItem> menuItems = new ArrayList<>();
        List<HomeMenuItem> resultMenuItems = new ArrayList<>();
        for (VoucherResponseV2.OpcionNomina opcionNomina : voucherResponse.getOpciones_nomina()) {
            if (!opcionNomina.getSfechanomina().equals("0")) {
                switch (opcionNomina.itipocomprobante) {

                    case ICON_NOMINA:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.payroll), AppConstants.OPTION_PAYROLL_VOUCHER));
                        break;
                    case ICON_FONDOAHORRO:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.saving_fund), OPTION_SAVING_FUND));
                        break;
                    case ICON_GASOLINA:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.gas), AppConstants.OPTION_GAS));
                        break;

                    case ICON_PTU:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.ptu), AppConstants.OPTION_PTU));
                        break;
                    case ICON_PENSION:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.alimony), AppConstants.OPTION_ALIMONY));
                        break;

                    case ICON_AGUINALDO:
                        menuItems.add(new HomeMenuItem(context.getString(R.string.bonus), AppConstants.OPTION_BONUS));
                        break;
                }
            }
        }
        if (MenuUtilities.isFilial(context)) {
            List<SectionDb> subSections = getSubSection();
            for (HomeMenuItem item : menuItems) {
                if (findSubItem(subSections, getSectionsMap().get(AppConstants.OPTION_PAYROLL_VOUCHER), getSubSectionsMap().get(item.getTAG())))
                    resultMenuItems.add(item);
            }
            menuItems = resultMenuItems;
        }


        return menuItems;
    }

    public static List<HomeMenuItem> getEmploymentLettersMenu(Context context) {
        List<HomeMenuItem> menuItems;
        int[] idRes = {R.string.work_record, R.string.visa_passport, R.string.bank_credit, R.string.imss, R.string.infonavit, R.string.kindergarten};
        String[] options = {AppConstants.OPTION_WORK_RECORD, AppConstants.OPTION_VISA_PASSPORT, AppConstants.OPTION_BANK_CREDIT, AppConstants.OPTION_IMSS, AppConstants.OPTION_INFONAVIT, AppConstants.OPTION_KINDERGARTEN};
        menuItems = buildOptionSubSection(OPTION_LETTERS, options, idRes, context);

        return menuItems;
    }

    public static List<HomeMenuItem> getRolUserMenu(Context context) {
        List<HomeMenuItem> menuItems = new ArrayList<>();
        List<MainSection> sectionList = getMainSection();
        if (MenuUtilities.isFilial(context)) {
            if (findItem(sectionList, getSectionsMap().get(AppConstants.OPTION_EXPENSES_COL)))
                menuItems.add(new HomeMenuItem(context.getString(R.string.colaborator_vacation), AppConstants.OPTION_MENU_COLABORATOR));
            if (findItem(sectionList, getSectionsMap().get(AppConstants.OPTION_EXPENSES_GTE)))
                menuItems.add(new HomeMenuItem(context.getString(R.string.manager_vacation), AppConstants.OPTION_MENU_GTE));
        } else {
            menuItems.add(new HomeMenuItem(context.getString(R.string.manager_vacation), AppConstants.OPTION_MENU_GTE));
            menuItems.add(new HomeMenuItem(context.getString(R.string.colaborator_vacation), AppConstants.OPTION_MENU_COLABORATOR));
        }
        return menuItems;
    }

    public static List<HomeMenuItem> getRolUserMenuHoliday(Context context) {
        List<HomeMenuItem> menuItems = new ArrayList<>();
        List<MainSection> sectionList = getMainSection();
        if (MenuUtilities.isFilial(context)) {
            if (findItem(sectionList, getSectionsMap().get(OPTION_HOLIDAYS_COL)))
                menuItems.add(new HomeMenuItem(context.getString(R.string.colaborator_vacation), AppConstants.OPTION_MENU_COLABORATOR));
            if (findItem(sectionList, getSectionsMap().get(OPTION_HOLIDAYS_GTE))) {
                menuItems.add(new HomeMenuItem(getManagerOptionLabel(context), AppConstants.OPTION_MENU_GTE));
                addSubstituteOptionIfDualRole(context, menuItems);
            }
        } else {
            menuItems.add(new HomeMenuItem(getManagerOptionLabel(context), AppConstants.OPTION_MENU_GTE));
            addSubstituteOptionIfDualRole(context, menuItems);
            menuItems.add(new HomeMenuItem(context.getString(R.string.colaborator_vacation), AppConstants.OPTION_MENU_COLABORATOR));
        }
        return menuItems;
    }

    /**
     * Si el usuario solo es suplente (no es gerente), la opcion de administracion se muestra como "Suplencia"
     * para no presentarle un boton "Gerente". Sigue usando OPTION_MENU_GTE, que entra con el contexto de suplencia.
     */
    private static String getManagerOptionLabel(Context context) {
        return context.getString(HolidayRoleUtils.isSubstituteOnly(context)
                ? R.string.substitute_vacation
                : R.string.manager_vacation);
    }

    /** Gerente que ademas es suplente de otro gerente: se agrega la opcion "Suplencia" junto a "Gerente". */
    private static void addSubstituteOptionIfDualRole(Context context, List<HomeMenuItem> menuItems) {
        if (HolidayRoleUtils.hasDualRole(context)) {
            menuItems.add(new HomeMenuItem(context.getString(R.string.substitute_vacation), AppConstants.OPTION_MENU_SUBSTITUTE));
        }
    }

    public static List<HomeMenuItem> getExpensesManagerMenu(Context context) {
        List<HomeMenuItem> menuItems = new ArrayList<>();
        int[] idRes = {R.string.authorize_request_icon, R.string.active_controls};
        String[] opt = {AppConstants.OPTION_AUTHORIZE_REQUESTS, AppConstants.OPTION_CONTROLS_LIQ};
        menuItems = buildOptionSubSection(AppConstants.OPTION_EXPENSES_GTE, opt, idRes, context);

        return menuItems;
    }

    public static List<HomeMenuItem> getHolidaysManagerMenu(Context context) {
        List<HomeMenuItem> menuItems;
        int[] idRes = {R.string.btn_request_holidays, R.string.btn_calendar_holidays, R.string.btn_aditional_days, R.string.btn_add_substitutions};
        String[] options = {AppConstants.OPTION_HOLIDAY_REQUESTS, AppConstants.OPTION_CALENDAR_GRAL, AppConstants.OPTION_ADITIONAL_DAYS, AppConstants.OPTION_SUBSTITUTIONS};
        menuItems = buildOptionSubSection(OPTION_HOLIDAYS_GTE, options, idRes, context);

        return menuItems;
    }

    public static List<HomeMenuItem> getSavingFoundMenu(Context context) {
        List<HomeMenuItem> menuItems;
        int[] idRes = {R.string.remove, R.string.add, R.string.additional_saving_double_line, R.string.movements};
        String[] options = {AppConstants.OPTION_REMOVE, AppConstants.OPTION_PAY, AppConstants.OPTION_ADITIONAL_SAVED, OPTION_MY_MOVEMENTS};
        menuItems = buildOptionSubSection(OPTION_SAVING_FUND, options, idRes, context);
        return menuItems;
    }

    private static List<HomeMenuItem> buildOptionSubSection(String mainSection, String[] options, int[] idRes, Context context) {
        List<HomeMenuItem> menuItems = new ArrayList<>();
        List<SectionDb> subSections = getSubSection();

        if (MenuUtilities.isFilial(context)) {
            int idParent = getSectionsMap().get(mainSection);
            for (int i = 0; i < options.length; i++) {
                String opt = options[i];
                if (findSubItem(subSections, idParent, getSubSectionsMap().get(opt)))
                    menuItems.add(new HomeMenuItem(context.getString(idRes[i]), opt));
            }
        } else {
            for (int i = 0; i < options.length; i++) {
                menuItems.add(new HomeMenuItem(context.getString(idRes[i]), options[i]));
            }
        }
        return menuItems;
    }

    public static boolean findItem(List<MainSection> list, int id) {
        for (MainSection m : list) {
            if (m.getId() == id)
                return true;
        }
        return false;
    }

    public static boolean findSubItem(List<SectionDb> list, int idParent, int id) {
        for (SectionDb m : list) {
            if (m.getId() == id && m.getParentId() == idParent)
                return true;
        }
        return false;
    }

    public static boolean isFilial(Context context) {
        return AppUtilities.getBooleanFromSharedPreferences(context, AppConstants.SHARED_PREFERENCES_FILIAL);
    }

    public static boolean userAccess(String numEmp, Context context) {
        String userAccess = AppUtilities.getStringFromSharedPreferences(context, USER_ACCESS);
        //String numerosEnJson = userAccess.get("num").getAsString();
        String[] numerosArray = userAccess.split(",");

        boolean encontrado = false;
        for (String numero : numerosArray) {
            if (numero.equals(numEmp)) {
                encontrado = true;
                break;
            }
        }
        return encontrado;
    }

    private static boolean blockCompanyAccess(){
        String empresa = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), SHARED_PREFERENCES_NUM_EMPRESA);

        JsonObject generalConfiguration = AppUtilities.getJsonObjectFromSharedPreferences(
                getApplicationContext(),
                AppConfig.ENDPOINT_GENERAL_CONFIGURATION
        );
        String empresas = generalConfiguration.get("Empresas_Gafete").getAsString();
        Log.d("prueba", "empresas: " + empresas + " empresa: " + empresa);

        String[] listaEmpresas = empresas.split(",");
        List<String> lista = Arrays.asList(listaEmpresas);

        return !lista.contains(empresa);
    }

    private static boolean blockConvencion(){
        String convencion_id = AppUtilities.getStringFromSharedPreferences(getApplicationContext(), SHARED_PREFERENCES_ID_CONVENCION);
        if(convencion_id != null){
            return convencion_id.equals("1");
        }
        return false;
    }
}
