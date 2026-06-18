package com.school;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import java.awt.*;

public class LanguageManager {
    
    // Available languages
    public static final String ENGLISH = "english";
    public static final String KINYARWANDA = "kinyarwanda";
    public static final String FRENCH = "french";
    
    private static String currentLanguage = ENGLISH;
    private static Map<String, Map<String, String>> translations = new HashMap<>();
    private static List<LanguageChangeListener> listeners = new ArrayList<>();
    
    static {
        // ========== ENGLISH ==========
        Map<String, String> en = new HashMap<>();
        en.put("welcome", "Welcome Back, Admin");
        en.put("subtitle", "System Designed by Gad, LILy and Claire| to be presented to Mr.Gatera Ngabo Joseph");
        en.put("menu", "MENU");
        en.put("dashboard", "Dashboard");
        en.put("register_student", "Register Student");
        en.put("update_student", "Update Student");
        en.put("search_student", "Search Student");
        en.put("marks_entry", "Marks Entry");
        en.put("reports", "Reports");
        en.put("export_data", "Export Data");
        en.put("settings", "Settings");
        en.put("logout", "Logout");
        en.put("students", "Students");
        en.put("marks", "Marks");
        en.put("recent_activities", "Recent Activity Feed");
        en.put("refresh", "Refresh");
        en.put("all", "All");
        en.put("registrations", "Registrations");
        en.put("updates", "Updates");
        en.put("exports", "Exports");
        en.put("no_activities", "No activities yet.");
        en.put("like", "Like");
        en.put("comment", "Comment");
        en.put("share", "Share");
        en.put("save", "Save");
        en.put("clear", "Clear");
        en.put("close", "Close");
        en.put("cancel", "Cancel");
        en.put("confirm", "Confirm");
        en.put("delete", "Delete");
        en.put("edit", "Edit");
        en.put("search", "Search");
        en.put("add", "Add");
        en.put("update", "Update");
        en.put("export", "Export");
        en.put("print", "Print");
        en.put("email", "Email");
        en.put("photo", "Photo");
        en.put("upload", "Upload");
        en.put("take_photo", "Take Photo");
        en.put("capture", "CAPTURE PHOTO");
        en.put("student_id", "Student ID");
        en.put("first_name", "First Name");
        en.put("last_name", "Last Name");
        en.put("gender", "Gender");
        en.put("date_of_birth", "Date of Birth");
        en.put("class", "Class");
        en.put("address", "Address");
        en.put("phone", "Phone Number");
        en.put("parent_guardian", "Parent/Guardian");
        en.put("parent_phone", "Parent Phone");
        en.put("status", "Status");
        en.put("active", "Active");
        en.put("inactive", "Inactive");
        en.put("graduated", "Graduated");
        en.put("transferred", "Transferred");
        en.put("male", "Male");
        en.put("female", "Female");
        en.put("other", "Other");
        en.put("settings_title", "Settings");
        en.put("profile", "Profile");
        en.put("appearance", "Appearance");
        en.put("security", "Security");
        en.put("preferences", "Preferences");
        en.put("full_name", "Full Name");
        en.put("username", "Username");
        en.put("email_address", "Email Address");
        en.put("current_password", "Current Password");
        en.put("new_password", "New Password");
        en.put("confirm_password", "Confirm New Password");
        en.put("update_password", "Update Password");
        en.put("save_changes", "Save Changes");
        en.put("select_theme", "Select Theme");
        en.put("default_theme", "Default");
        en.put("dark_theme", "Dark");
        en.put("ines_theme", "INES Ruhengeri");
        en.put("language", "Language");
        en.put("notifications", "Notifications");
        en.put("email_notifications", "Email notifications");
        en.put("activity_notifications", "Activity feed notifications");
        en.put("save_preferences", "Save Preferences");
        en.put("language_changed", "Language changed!");
        en.put("restart_notice", "Some changes may require restart.");
        en.put("login", "LOG IN");
        en.put("signup", "SIGN UP");
        en.put("remember", "Remember me");
        en.put("no_account", "Don't have an account?");
        en.put("have_account", "Already have an account?");
        en.put("signup_link", "Sign up");
        en.put("login_link", "Log in");
        en.put("username_label", "USERNAME");
        en.put("password_label", "PASSWORD");
        en.put("fullname_label", "FULL NAME");
        en.put("email_label", "EMAIL (optional)");
        en.put("confirm_password_label", "CONFIRM PASSWORD");
        en.put("password_strength_too_short", "Too short (min 4 chars)");
        en.put("password_strength_weak", "Weak");
        en.put("password_strength_medium", "Medium");
        en.put("password_strength_strong", "Strong");
        en.put("password_strength_good", "Good");
        en.put("save_student", "Save Student");
        en.put("clear_form", "Clear Form");
        en.put("print_id_card", "Print ID Card");
        en.put("send_email", "Send Email");
        en.put("update_student_title", "Update Student Information");
        en.put("search_student_title", "Search Student");
        en.put("marks_entry_title", "Marks Entry");
        en.put("reports_title", "Reports");
        en.put("transfer_inbox_title", "Transfer Inbox");
        en.put("transfer_history_title", "Transfer History");
        en.put("incoming_transfer_title", "Incoming Transfer");
        
        // New keys for RegisterStudent
        en.put("required_fields", "* Required fields | Upload photo or use camera | Click buttons for actions");
        en.put("calculate", "Calculate");
        en.put("view", "View Marks");
        en.put("no_marks", "No marks found for student");
        en.put("total", "Total Marks");
        en.put("average", "Average");
        en.put("grade", "Grade");
        en.put("subject", "Subject");
        en.put("all_students", "All Students");
        en.put("students_by_class", "Students by Class");
        en.put("performance_report", "Performance Report");
        en.put("load_report", "Load Report");
        en.put("export_to_csv", "Export to CSV");
        en.put("enter_class", "Enter class:");
        en.put("no_students", "No students found in class:");
        en.put("subjects", "Subjects");
        en.put("total_marks", "Total Marks");
        en.put("load_report_first", "Load a report first");
        en.put("export_completed", "Report exported successfully!");
        en.put("id", "ID");
        en.put("student_name", "Student Name");
        en.put("previous_school", "Previous School");
        en.put("school_contact", "School Contact");
        en.put("school_email", "School Email");
        en.put("previous_student_id", "Previous Student ID");
        en.put("transfer_details", "TRANSFER REQUEST DETAILS");
        en.put("request_date", "Request Date");
        en.put("not_specified", "Not specified");
        en.put("approve_register", "Approve & Register");
        en.put("reject", "Reject");
        en.put("view_details", "View Details");
        en.put("approve_confirm", "Approve transfer for");
        en.put("approve_transfer", "Approve Transfer");
        en.put("transfer_approved", "Incoming transfer approved");
        en.put("transfer_approved_message", "Transfer approved and student registered!");
        en.put("reject_confirm", "Reject transfer for");
        en.put("reject_transfer", "Reject Transfer");
        en.put("transfer_rejected", "Transfer request rejected.");
        en.put("filter", "Filter:");
        en.put("all_transfers", "All Transfers");
        en.put("outgoing_transfers", "Outgoing Transfers");
        en.put("incoming_transfers", "Incoming Transfers");
        en.put("pending", "Pending");
        en.put("approved", "Approved");
        en.put("transfer_type", "Transfer Type");
        en.put("school_name", "School Name");
        en.put("completed", "Completed");
        en.put("outgoing", "Outgoing");
        en.put("incoming", "Incoming");
        en.put("no_data_export", "No data to export");
        en.put("student_information", "Student Information");
        en.put("new_student_id", "New Student ID (Auto):");
        en.put("previous_school_info", "Previous School Information");
        en.put("transfer_details_section", "Transfer Details");
        en.put("submit_transfer", "Submit Transfer Request");
        en.put("fill_required_fields", "Please fill all required fields (*)");
        en.put("id_conflict", "ID conflict. New ID generated:");
        en.put("transfer_request_submitted", "Incoming transfer request submitted for");
        en.put("from", "from");
        en.put("transfer_submitted", "Transfer request submitted!");
        en.put("student", "Student");
        en.put("status_pending", "Status: Pending Review");
        en.put("transfer_process_note", "The transfer will be processed by the administration.");
        en.put("request_submitted", "Request Submitted");
        en.put("capture", "CAPTURE PHOTO");
        en.put("upload_photo", "Upload Photo");
        en.put("take_photo", "Take Photo");
        
        translations.put(ENGLISH, en);
        
        // ========== KINYARWANDA ==========
        Map<String, String> rw = new HashMap<>();
        rw.put("welcome", "Murakaza Neza, Admin");
        rw.put("subtitle", "Kanda ku ibaruwa ubone amahitamo | Kanda ku mpande kugira ngo uhindure");
        rw.put("menu", "IBIRIMO");
        rw.put("dashboard", "Urubuga");
        rw.put("register_student", "Kwiyandikisha");
        rw.put("update_student", "Guhindura");
        rw.put("search_student", "Gushakisha");
        rw.put("marks_entry", "Amanota");
        rw.put("reports", "Raporo");
        rw.put("export_data", "Ohereza hanze");
        rw.put("settings", "Igenamiterere");
        rw.put("logout", "Sohoka");
        rw.put("students", "Abanyeshuri");
        rw.put("marks", "Amanota");
        rw.put("recent_activities", "Ibikorwa biheruka");
        rw.put("refresh", "Vugurura");
        rw.put("all", "Byose");
        rw.put("registrations", "Iyandikisha");
        rw.put("updates", "Hindura");
        rw.put("exports", "Ohereza");
        rw.put("no_activities", "Nta bikorwa byakozwe.");
        rw.put("like", "Nkunda");
        rw.put("comment", "Tanga igitekerezo");
        rw.put("share", "Sangiza");
        rw.put("save", "Bika");
        rw.put("clear", "Hanagura");
        rw.put("close", "Funga");
        rw.put("cancel", "Hagarika");
        rw.put("confirm", "Emeza");
        rw.put("delete", "Siba");
        rw.put("edit", "Hindura");
        rw.put("search", "Shakisha");
        rw.put("add", "Ongera");
        rw.put("update", "Vugurura");
        rw.put("export", "Ohereza");
        rw.put("print", "Capa");
        rw.put("email", "Imeri");
        rw.put("photo", "Ifoto");
        rw.put("upload", "Ongera ifoto");
        rw.put("take_photo", "Fata ifoto");
        rw.put("capture", "FATA IFOTO");
        rw.put("student_id", "Indangamuntu");
        rw.put("first_name", "Izina ryambere");
        rw.put("last_name", "Izina ryanyuma");
        rw.put("gender", "Igitsina");
        rw.put("date_of_birth", "Itariki yavutse");
        rw.put("class", "Icyiciro");
        rw.put("address", "Aho atuye");
        rw.put("phone", "Nimero ya telefone");
        rw.put("parent_guardian", "Umubyeyi");
        rw.put("parent_phone", "Telefone y'umubyeyi");
        rw.put("status", "Imiterere");
        rw.put("active", "Arakora");
        rw.put("inactive", "Ntigikora");
        rw.put("graduated", "Yarangije");
        rw.put("transferred", "Yimutswe");
        rw.put("male", "Gabo");
        rw.put("female", "Gore");
        rw.put("other", "Ibindi");
        rw.put("settings_title", "Igenamiterere");
        rw.put("profile", "Ibikoresho");
        rw.put("appearance", "Imiterere");
        rw.put("security", "Umutekano");
        rw.put("preferences", "Amahitamo");
        rw.put("full_name", "Izina ryuzuye");
        rw.put("username", "Izina ryakoresha");
        rw.put("email_address", "Imeri");
        rw.put("current_password", "Ijambobanga ubu");
        rw.put("new_password", "Ijambobanga rishya");
        rw.put("confirm_password", "Emeza ijambobanga");
        rw.put("update_password", "Hindura ijambobanga");
        rw.put("save_changes", "Bika impinduka");
        rw.put("select_theme", "Hitamo imiterere");
        rw.put("default_theme", "Mbisanzwe");
        rw.put("dark_theme", "Ijimye");
        rw.put("ines_theme", "INES Ruhengeri");
        rw.put("language", "Ururimi");
        rw.put("notifications", "Imenyesha");
        rw.put("email_notifications", "Imenyesha kuri imeri");
        rw.put("activity_notifications", "Imenyesha ry'ibikorwa");
        rw.put("save_preferences", "Bika amahitamo");
        rw.put("language_changed", "Ururimi rwahinduwe!");
        rw.put("restart_notice", "Impinduka zimwe zishobora gusaba gutangiza nanone.");
        rw.put("login", "Kwinjira");
        rw.put("signup", "Iyandikishe");
        rw.put("remember", "Nibukire");
        rw.put("no_account", "Nta konti ufite?");
        rw.put("have_account", "Ufite konti?");
        rw.put("signup_link", "Iyandikishe");
        rw.put("login_link", "Kwinjira");
        rw.put("username_label", "IZINA RYAKORESHA");
        rw.put("password_label", "IJAMBOBANGA");
        rw.put("fullname_label", "IZINA RYUZUYE");
        rw.put("email_label", "IMERI (bishoboka)");
        rw.put("confirm_password_label", "EMEZA IJAMBOBANGA");
        rw.put("password_strength_too_short", "Ni ngufi (burabura 4)");
        rw.put("password_strength_weak", "Gike");
        rw.put("password_strength_medium", "Hagati");
        rw.put("password_strength_strong", "Gikomeye");
        rw.put("password_strength_good", "Kirahagije");
        rw.put("save_student", "Bika Umunyeshuri");
        rw.put("clear_form", "Hanagura");
        rw.put("print_id_card", "Capa Ikarata");
        rw.put("send_email", "Kohereza Imeri");
        rw.put("update_student_title", "Guhindura Ibiranga Umunyeshuri");
        rw.put("search_student_title", "Gushakisha Umunyeshuri");
        rw.put("marks_entry_title", "Amanota");
        rw.put("reports_title", "Raporo");
        rw.put("transfer_inbox_title", "Ikimuka Kiri Mu Iteganya");
        rw.put("transfer_history_title", "Amateka Yo Kwimuka");
        rw.put("incoming_transfer_title", "Kwimukira Muri Iri Shuri");
        
        // New keys for KINYARWANDA
        rw.put("required_fields", "* Ibirimo byose | Ongera ifoto cyangwa ukoreshe kamera | Kanda kuri buto");
        rw.put("calculate", "Bara");
        rw.put("view", "Reba Amanota");
        rw.put("no_marks", "Nta manota yabonetse kuri uyu munyeshuri");
        rw.put("total", "Amanota yose");
        rw.put("average", "Ugereranya");
        rw.put("grade", "Icyiciro");
        rw.put("subject", "Isomo");
        rw.put("all_students", "Abanyeshuri bose");
        rw.put("students_by_class", "Abanyeshuri mu cyiciro");
        rw.put("performance_report", "Raporo y'imikorere");
        rw.put("load_report", "Raporo");
        rw.put("export_to_csv", "Ohereza muri CSV");
        rw.put("enter_class", "Andika icyiciro:");
        rw.put("no_students", "Nta munyeshuri wabonetse mu cyiciro:");
        rw.put("subjects", "Amasomo");
        rw.put("total_marks", "Amanota yose");
        rw.put("load_report_first", "Raporo mbere");
        rw.put("export_completed", "Raporo yoherejwe!");
        rw.put("id", "ID");
        rw.put("student_name", "Izina ry'umunyeshuri");
        rw.put("previous_school", "Ishuri ryabanje");
        rw.put("school_contact", "Aho washobora kubona ishuri");
        rw.put("school_email", "Imeri y'ishuri");
        rw.put("previous_student_id", "Indangamuntu yabanje");
        rw.put("transfer_details", "IBIJYANYE N'IKIMUKA");
        rw.put("request_date", "Itariki yasabwe");
        rw.put("not_specified", "Ntibivuzwe");
        rw.put("approve_register", "Emera & Wandikishe");
        rw.put("reject", "Hakana");
        rw.put("view_details", "Reba ibirimo");
        rw.put("approve_confirm", "Emera kwimuka kwa");
        rw.put("approve_transfer", "Emera Kwimuka");
        rw.put("transfer_approved", "Kwimuka kwemerewe");
        rw.put("transfer_approved_message", "Kwimuka kwemerewe kandi umunyeshuri yanditswe!");
        rw.put("reject_confirm", "Hakana kwimuka kwa");
        rw.put("reject_transfer", "Hakana Kwimuka");
        rw.put("transfer_rejected", "Icyifuzo cyo kwimuka cyakanijwe.");
        rw.put("filter", "Shyiramo:");
        rw.put("all_transfers", "Kwimuka kwose");
        rw.put("outgoing_transfers", "Abimutse hanze");
        rw.put("incoming_transfers", "Abazimukira muri");
        rw.put("pending", "Bitegereje");
        rw.put("approved", "Byemewe");
        rw.put("transfer_type", "Ubwoko bwo kwimuka");
        rw.put("school_name", "Izina ry'ishuri");
        rw.put("completed", "Byarangiye");
        rw.put("outgoing", "Bimutse hanze");
        rw.put("incoming", "Bimukiye muri");
        rw.put("no_data_export", "Nta makuru yo kohereza");
        rw.put("student_information", "Amakuru y'umunyeshuri");
        rw.put("new_student_id", "Indangamuntu nshya (Auto):");
        rw.put("previous_school_info", "Amakuru y'ishuri ryabanje");
        rw.put("transfer_details_section", "Amakuru yo kwimuka");
        rw.put("submit_transfer", "Tanga icyifuzo cyo kwimuka");
        rw.put("fill_required_fields", "Uzuzuze ibisabwa byose (*)");
        rw.put("id_conflict", "Indangamuntu ihari. Indangamuntu nshya yaremewe:");
        rw.put("transfer_request_submitted", "Icyifuzo cyo kwimuka cyatanzwe kuri");
        rw.put("from", "kuva");
        rw.put("transfer_submitted", "Icyifuzo cyo kwimuka cyatanzwe!");
        rw.put("student", "Umunyeshuri");
        rw.put("status_pending", "Imiterere: Iritegereje isuzuma");
        rw.put("transfer_process_note", "Kwimuka kuzasuzumwa n'ubuyobozi.");
        rw.put("request_submitted", "Icyifuzo Cyatanzwe");
        rw.put("upload_photo", "Ongera ifoto");
        
        translations.put(KINYARWANDA, rw);
        
        // ========== FRENCH ==========
        Map<String, String> fr = new HashMap<>();
        fr.put("welcome", "Bienvenue, Admin");
        fr.put("subtitle", "Survolez les cartes pour les options | Survolez les bords pour défiler");
        fr.put("menu", "MENU");
        fr.put("dashboard", "Tableau de bord");
        fr.put("register_student", "Inscrire étudiant");
        fr.put("update_student", "Modifier étudiant");
        fr.put("search_student", "Chercher étudiant");
        fr.put("marks_entry", "Notes");
        fr.put("reports", "Rapports");
        fr.put("export_data", "Exporter");
        fr.put("settings", "Paramètres");
        fr.put("logout", "Déconnexion");
        fr.put("students", "Étudiants");
        fr.put("marks", "Notes");
        fr.put("recent_activities", "Flux d'activités");
        fr.put("refresh", "Actualiser");
        fr.put("all", "Tous");
        fr.put("registrations", "Inscriptions");
        fr.put("updates", "Modifications");
        fr.put("exports", "Exports");
        fr.put("no_activities", "Aucune activité.");
        fr.put("like", "J'aime");
        fr.put("comment", "Commenter");
        fr.put("share", "Partager");
        fr.put("save", "Enregistrer");
        fr.put("clear", "Effacer");
        fr.put("close", "Fermer");
        fr.put("cancel", "Annuler");
        fr.put("confirm", "Confirmer");
        fr.put("delete", "Supprimer");
        fr.put("edit", "Modifier");
        fr.put("search", "Chercher");
        fr.put("add", "Ajouter");
        fr.put("update", "Mettre à jour");
        fr.put("export", "Exporter");
        fr.put("print", "Imprimer");
        fr.put("email", "Email");
        fr.put("photo", "Photo");
        fr.put("upload", "Télécharger");
        fr.put("take_photo", "Prendre photo");
        fr.put("capture", "PRENDRE PHOTO");
        fr.put("student_id", "ID étudiant");
        fr.put("first_name", "Prénom");
        fr.put("last_name", "Nom");
        fr.put("gender", "Genre");
        fr.put("date_of_birth", "Date de naissance");
        fr.put("class", "Classe");
        fr.put("address", "Adresse");
        fr.put("phone", "Téléphone");
        fr.put("parent_guardian", "Parent/Tuteur");
        fr.put("parent_phone", "Tél parent");
        fr.put("status", "Statut");
        fr.put("active", "Actif");
        fr.put("inactive", "Inactif");
        fr.put("graduated", "Diplômé");
        fr.put("transferred", "Transféré");
        fr.put("male", "Masculin");
        fr.put("female", "Féminin");
        fr.put("other", "Autre");
        fr.put("settings_title", "Paramètres");
        fr.put("profile", "Profil");
        fr.put("appearance", "Apparence");
        fr.put("security", "Sécurité");
        fr.put("preferences", "Préférences");
        fr.put("full_name", "Nom complet");
        fr.put("username", "Nom d'utilisateur");
        fr.put("email_address", "Adresse email");
        fr.put("current_password", "Mot de passe actuel");
        fr.put("new_password", "Nouveau mot de passe");
        fr.put("confirm_password", "Confirmer mot de passe");
        fr.put("update_password", "Modifier mot de passe");
        fr.put("save_changes", "Enregistrer");
        fr.put("select_theme", "Choisir thème");
        fr.put("default_theme", "Défaut");
        fr.put("dark_theme", "Sombre");
        fr.put("ines_theme", "INES Ruhengeri");
        fr.put("language", "Langue");
        fr.put("notifications", "Notifications");
        fr.put("email_notifications", "Notifications par email");
        fr.put("activity_notifications", "Notifications d'activité");
        fr.put("save_preferences", "Enregistrer préférences");
        fr.put("language_changed", "Langue changée!");
        fr.put("restart_notice", "Certains changements peuvent nécessiter un redémarrage.");
        fr.put("login", "CONNEXION");
        fr.put("signup", "S'INSCRIRE");
        fr.put("remember", "Se souvenir");
        fr.put("no_account", "Pas de compte?");
        fr.put("have_account", "Déjà un compte?");
        fr.put("signup_link", "S'inscrire");
        fr.put("login_link", "Se connecter");
        fr.put("username_label", "NOM D'UTILISATEUR");
        fr.put("password_label", "MOT DE PASSE");
        fr.put("fullname_label", "NOM COMPLET");
        fr.put("email_label", "EMAIL (optionnel)");
        fr.put("confirm_password_label", "CONFIRMER MOT DE PASSE");
        fr.put("password_strength_too_short", "Trop court (min 4)");
        fr.put("password_strength_weak", "Faible");
        fr.put("password_strength_medium", "Moyen");
        fr.put("password_strength_strong", "Fort");
        fr.put("password_strength_good", "Bon");
        fr.put("save_student", "Enregistrer");
        fr.put("clear_form", "Effacer");
        fr.put("print_id_card", "Imprimer Carte");
        fr.put("send_email", "Envoyer Email");
        fr.put("update_student_title", "Modifier Informations Étudiant");
        fr.put("search_student_title", "Chercher Étudiant");
        fr.put("marks_entry_title", "Saisie des Notes");
        fr.put("reports_title", "Rapports");
        fr.put("transfer_inbox_title", "Boîte de Réception Transferts");
        fr.put("transfer_history_title", "Historique des Transferts");
        fr.put("incoming_transfer_title", "Transfert Entrant");
        
        // New keys for FRENCH
        fr.put("required_fields", "* Champs obligatoires | Téléchargez photo ou utilisez caméra | Cliquez sur les boutons");
        fr.put("calculate", "Calculer");
        fr.put("view", "Voir notes");
        fr.put("no_marks", "Aucune note trouvée pour l'étudiant");
        fr.put("total", "Total");
        fr.put("average", "Moyenne");
        fr.put("grade", "Note");
        fr.put("subject", "Matière");
        fr.put("all_students", "Tous les étudiants");
        fr.put("students_by_class", "Étudiants par classe");
        fr.put("performance_report", "Rapport de performance");
        fr.put("load_report", "Charger rapport");
        fr.put("export_to_csv", "Exporter CSV");
        fr.put("enter_class", "Entrez la classe:");
        fr.put("no_students", "Aucun étudiant trouvé en classe:");
        fr.put("subjects", "Matières");
        fr.put("total_marks", "Total notes");
        fr.put("load_report_first", "Chargez d'abord un rapport");
        fr.put("export_completed", "Rapport exporté!");
        fr.put("id", "ID");
        fr.put("student_name", "Nom étudiant");
        fr.put("previous_school", "École précédente");
        fr.put("school_contact", "Contact école");
        fr.put("school_email", "Email école");
        fr.put("previous_student_id", "ID étudiant précédent");
        fr.put("transfer_details", "DÉTAILS TRANSFERT");
        fr.put("request_date", "Date demande");
        fr.put("not_specified", "Non spécifié");
        fr.put("approve_register", "Approuver & inscrire");
        fr.put("reject", "Rejeter");
        fr.put("view_details", "Voir détails");
        fr.put("approve_confirm", "Approuver le transfert de");
        fr.put("approve_transfer", "Approuver transfert");
        fr.put("transfer_approved", "Transfert entrant approuvé");
        fr.put("transfer_approved_message", "Transfert approuvé et étudiant inscrit!");
        fr.put("reject_confirm", "Rejeter le transfert de");
        fr.put("reject_transfer", "Rejeter transfert");
        fr.put("transfer_rejected", "Demande de transfert rejetée.");
        fr.put("filter", "Filtrer:");
        fr.put("all_transfers", "Tous les transferts");
        fr.put("outgoing_transfers", "Transferts sortants");
        fr.put("incoming_transfers", "Transferts entrants");
        fr.put("pending", "En attente");
        fr.put("approved", "Approuvé");
        fr.put("transfer_type", "Type transfert");
        fr.put("school_name", "Nom école");
        fr.put("completed", "Terminé");
        fr.put("outgoing", "Sortant");
        fr.put("incoming", "Entrant");
        fr.put("no_data_export", "Pas de données à exporter");
        fr.put("student_information", "Informations étudiant");
        fr.put("new_student_id", "Nouvel ID (Auto):");
        fr.put("previous_school_info", "Informations école précédente");
        fr.put("transfer_details_section", "Détails du transfert");
        fr.put("submit_transfer", "Soumettre la demande");
        fr.put("fill_required_fields", "Veuillez remplir tous les champs obligatoires (*)");
        fr.put("id_conflict", "Conflit ID. Nouvel ID généré:");
        fr.put("transfer_request_submitted", "Demande de transfert entrant soumise pour");
        fr.put("from", "de");
        fr.put("transfer_submitted", "Demande de transfert soumise!");
        fr.put("student", "Étudiant");
        fr.put("status_pending", "Statut: En attente de révision");
        fr.put("transfer_process_note", "Le transfert sera traité par l'administration.");
        fr.put("request_submitted", "Demande soumise");
        fr.put("upload_photo", "Télécharger photo");
        
        translations.put(FRENCH, fr);
    }
    
    public static String get(String key) {
        Map<String, String> lang = translations.get(currentLanguage);
        if (lang != null && lang.containsKey(key)) {
            return lang.get(key);
        }
        Map<String, String> en = translations.get(ENGLISH);
        return en != null && en.containsKey(key) ? en.get(key) : key;
    }
    
    public static void setLanguage(String language) {
        if (translations.containsKey(language)) {
            currentLanguage = language;
            saveLanguageToDatabase(language);
            
            // Notify all listeners
            for (LanguageChangeListener listener : listeners) {
                listener.onLanguageChanged();
            }
            
            // Also refresh all open windows as a fallback
            refreshAllWindows();
        }
    }
    
    public static String getCurrentLanguage() {
        return currentLanguage;
    }
    
    public static void addLanguageChangeListener(LanguageChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }
    
    public static void removeLanguageChangeListener(LanguageChangeListener listener) {
        listeners.remove(listener);
    }
    
    public static void refreshAllWindows() {
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
            window.repaint();
            if (window instanceof LanguageChangeListener) {
                ((LanguageChangeListener) window).onLanguageChanged();
            }
        }
    }
    
    private static void saveLanguageToDatabase(String language) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE setting_value = ?");
            ps.setString(1, "app_language");
            ps.setString(2, language);
            ps.setString(3, language);
            ps.executeUpdate();
            conn.close();
        } catch (Exception e) {
            createSettingsTable();
        }
    }
    
    public static void loadLanguageFromDatabase() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT setting_value FROM settings WHERE setting_key = 'app_language'");
            if (rs.next()) {
                String savedLanguage = rs.getString("setting_value");
                if (translations.containsKey(savedLanguage)) {
                    currentLanguage = savedLanguage;
                }
            }
            conn.close();
        } catch (Exception e) {
            // Table doesn't exist, use default
        }
    }
    
    private static void createSettingsTable() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS settings (id INT PRIMARY KEY AUTO_INCREMENT, setting_key VARCHAR(50) UNIQUE, setting_value VARCHAR(100))");
            conn.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    public interface LanguageChangeListener {
        void onLanguageChanged();
    }
}