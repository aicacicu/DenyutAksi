package com.mycompany.denyutaksi.controller;

import com.mycompany.denyutaksi.view.DialogHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.function.Consumer;

public class LoginController {

    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "aksi123";

    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSukses;

    public void setOnLoginSukses(Consumer<String> onLoginSukses) {
        this.onLoginSukses = onLoginSukses;
    }

    @FXML
    private void handleLogin() {
        String user = this.txtUser.getText().trim();
        String pass = this.txtPass.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            this.lblInfoLogin.setText("Username dan kata sandi wajib diisi.");
            DialogHelper.tampilkanPeringatan("Validasi Login", "Kolom Kosong", "Isi username dan kata sandi terlebih dahulu.");
            return;
        }
        if (DEFAULT_USERNAME.equals(user) && DEFAULT_PASSWORD.equals(pass)) {
            this.lblInfoLogin.setText("");
            this.txtPass.clear();
            if (this.onLoginSukses != null) {
                this.onLoginSukses.accept(user);
            }
        } else {
            this.lblInfoLogin.setText("Username atau kata sandi salah.");
            DialogHelper.tampilkanError("Login Gagal", "Kredensial Salah", "Gunakan username 'admin' dan kata sandi 'aksi123'.");
        }
    }

    @FXML
    private void handleReset() {
        this.txtUser.clear();
        this.txtPass.clear();
        this.lblInfoLogin.setText("");
        this.txtUser.requestFocus();
    }
}