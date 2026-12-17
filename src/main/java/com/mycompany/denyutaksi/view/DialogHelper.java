package com.mycompany.denyutaksi.view;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

import java.util.List;
import java.util.Optional;

public final class DialogHelper {

    private DialogHelper() {
    }

    public static void tampilkanInfo(String judul, String header, String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanPeringatan(String judul, String header, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanError(String judul, String header, String pesan) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static boolean konfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    public static Optional<String> pilihOpsi(String judul, String header, String label, List<String> opsi, String pilihanAwal) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pilihanAwal, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}