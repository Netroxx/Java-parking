package controller;

import model.CarSpace;
import model.Park;
import model.Reservation;
import view.ReservationsPanel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ReservationsController {
    private ReservationsPanel view;
    private Park park;
    private Runnable onDataChanged;

    public ReservationsController(ReservationsPanel view, Park park, Runnable onDataChanged) {
        this.view = view;
        this.park = park;
        this.onDataChanged = onDataChanged;

        view.addCreateListener(e -> createReservation());
        view.addCheckInListener(e -> checkInSelected());
        view.addCancelListener(e -> cancelSelected());

        refresh();
    }

    public void refresh() {
        view.refreshData(park);
    }

    private void createReservation() {
        String spotItem = view.getSelectedSpotItem();
        String clientIdStr = view.getClientIdText();
        String plate = view.getPlateText().toUpperCase();
        String dateTimeStr = view.getDateTimeText();
        String notes = view.getNotesText();

        if (spotItem.isEmpty() || clientIdStr.isEmpty() || plate.isEmpty() || dateTimeStr.isEmpty()) {
            view.showError("Preencha vaga, ID do cliente, placa e horário previsto.");
            return;
        }

        int clientId;
        try {
            clientId = Integer.parseInt(clientIdStr);
        } catch (NumberFormatException ex) {
            view.showError("ID do cliente deve ser numérico.");
            return;
        }

        LocalDateTime reservedFor;
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            reservedFor = LocalDateTime.parse(dateTimeStr, fmt);
        } catch (DateTimeParseException ex) {
            view.showError("Formato de data/hora inválido. Use dd/MM/yyyy HH:mm.");
            return;
        }

        String spotId = spotItem.split(" ")[0].trim();
        int[] coords = findSpotCoords(spotId);
        if (coords == null) {
            view.showError("Vaga não encontrada.");
            return;
        }

        Reservation res = park.createReservation(coords[0], coords[1], clientId, plate, reservedFor, notes);
        if (res == null) {
            view.showError("Não foi possível criar a reserva. Verifique se o cliente existe, se a placa pertence a ele e se a vaga está livre.");
            return;
        }

        view.clearForm();
        refresh();
        notifyChange();
        view.showSuccess("Reserva #" + res.getReservationId() + " confirmada para a vaga " + spotId + "!");
    }

    private void checkInSelected() {
        Integer id = view.getSelectedReservationId();
        if (id == null) {
            view.showError("Selecione uma reserva ativa na tabela.");
            return;
        }
        if (park.checkInReservation(id, LocalDateTime.now())) {
            refresh();
            notifyChange();
            view.showSuccess("Check-in realizado com sucesso! Vaga agora ocupada.");
        } else {
            view.showError("Não foi possível realizar o check-in. Verifique se a reserva está ativa e se o veículo não está já estacionado.");
        }
    }

    private void cancelSelected() {
        Integer id = view.getSelectedReservationId();
        if (id == null) {
            view.showError("Selecione uma reserva ativa na tabela.");
            return;
        }
        if (park.cancelReservation(id)) {
            refresh();
            notifyChange();
            view.showSuccess("Reserva #" + id + " cancelada e vaga liberada.");
        } else {
            view.showError("A reserva selecionada não está ativa.");
        }
    }

    private int[] findSpotCoords(String spotId) {
        CarSpace[][] spaces = park.getParkingSpaces();
        for (int i = 0; i < park.getRows(); i++) {
            for (int j = 0; j < park.getColumns(); j++) {
                if (spaces[i][j].getSpotId().equalsIgnoreCase(spotId)) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    private void notifyChange() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
