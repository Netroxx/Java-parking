package controller;

import model.Client;
import model.ClientElder;
import model.ClientMonthly;
import model.ClientPcd;
import model.ClientVip;
import model.Park;
import model.Vehicle;
import view.ClientsVehiclesPanel;

import java.util.List;
import java.util.stream.Collectors;

public class ClientsVehiclesController {
    private ClientsVehiclesPanel view;
    private Park park;
    private Runnable onDataChanged;

    public ClientsVehiclesController(ClientsVehiclesPanel view, Park park, Runnable onDataChanged) {
        this.view = view;
        this.park = park;
        this.onDataChanged = onDataChanged;

        view.addRegisterClientListener(e -> registerClient());
        view.addRegisterAnonymousListener(e -> registerAnonymous());
        view.addRegisterVehicleListener(e -> registerVehicle());
        view.addSearchListener(e -> refresh());
        view.addRemoveClientListener(e -> removeSelectedClient());
        view.addRemoveVehicleListener(e -> removeSelectedVehicle());

        view.getClientTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Integer selectedId = view.getSelectedClientId();
                if (selectedId != null) {
                    view.setVehicleClientId(selectedId);
                    Client c = park.findClientById(selectedId);
                    view.updateVehicleTable(c != null ? c.getVehicles() : null);
                }
            }
        });

        refresh();
    }

    public void refresh() {
        String query = view.getSearchQuery().toLowerCase();
        List<Client> all = park.getClients();
        if (!query.isEmpty()) {
            all = all.stream().filter(c ->
                    c.getName().toLowerCase().contains(query)
                            || String.valueOf(c.getId()).contains(query)
                            || c.getClientTypeLabel().toLowerCase().contains(query)
                            || c.getVehicles().stream().anyMatch(v -> v.getPlate().toLowerCase().contains(query))
            ).collect(Collectors.toList());
        }
        view.updateClientTable(all);

        Integer selectedId = view.getSelectedClientId();
        if (selectedId != null) {
            Client c = park.findClientById(selectedId);
            view.updateVehicleTable(c != null ? c.getVehicles() : null);
        } else {
            view.updateVehicleTable(null);
        }
    }

    private void registerClient() {
        String name = view.getClientName();
        String phone = view.getClientPhone();
        String email = view.getClientEmail();
        String type = view.getClientType();

        if (name.isEmpty()) {
            view.showError("Informe o nome do cliente.");
            return;
        }

        int newId = park.getNextClientId();
        Client client;
        switch (type) {
            case "VIP":
                client = new ClientVip(newId, name, phone, email);
                break;
            case "IDOSO":
                client = new ClientElder(newId, name, phone, email);
                break;
            case "PCD":
                client = new ClientPcd(newId, name, phone, email);
                break;
            case "MENSALISTA":
                client = new ClientMonthly(newId, name, phone, email, park.getPricingConfig().getMonthlyPlanPrice());
                break;
            default:
                client = new Client(newId, name, phone, email);
        }

        park.addClient(client);
        view.clearClientForm();
        view.setVehicleClientId(newId);
        refresh();
        notifyChange();
        view.showSuccess("Cliente cadastrado com sucesso!\nID: #" + newId + " | Perfil: " + client.getClientTypeLabel());
    }

    private void registerAnonymous() {
        int newId = park.getNextClientId();
        Client anon = new Client(newId, "Cliente Avulso #" + newId);
        park.addClient(anon);
        view.setVehicleClientId(newId);
        refresh();
        notifyChange();
        view.showSuccess("Cliente avulso criado com ID #" + newId);
    }

    private void registerVehicle() {
        String idStr = view.getVehicleClientId();
        String plate = view.getPlate().toUpperCase();
        String model = view.getModel();
        String color = view.getVehicleColor();
        Vehicle.Category category = view.getVehicleCategory();

        if (idStr.isEmpty() || plate.isEmpty() || model.isEmpty()) {
            view.showError("Preencha ID do cliente, Placa e Modelo do veículo.");
            return;
        }

        int clientId;
        try {
            clientId = Integer.parseInt(idStr);
        } catch (NumberFormatException ex) {
            view.showError("O ID do cliente deve ser numérico.");
            return;
        }

        Client client = park.findClientById(clientId);
        if (client == null) {
            view.showError("Cliente #" + clientId + " não encontrado.");
            return;
        }

        if (park.findClientByVehiclePlate(plate) != null) {
            view.showError("A placa " + plate + " já está cadastrada no sistema.");
            return;
        }

        Vehicle vehicle = new Vehicle(plate, model, color, category);
        client.addVehicle(vehicle);
        view.clearVehicleForm();
        refresh();
        view.updateVehicleTable(client.getVehicles());
        notifyChange();
        view.showSuccess("Veículo " + plate + " (" + model + ") vinculado a " + client.getName() + ".");
    }

    private void removeSelectedClient() {
        Integer clientId = view.getSelectedClientId();
        if (clientId == null) {
            view.showError("Selecione um cliente na tabela para remover.");
            return;
        }
        if (park.removeClientById(clientId)) {
            refresh();
            notifyChange();
            view.showSuccess("Cliente #" + clientId + " removido.");
        } else {
            view.showError("Não é possível remover um cliente com veículo atualmente estacionado.");
        }
    }

    private void removeSelectedVehicle() {
        Integer clientId = view.getSelectedClientId();
        String plate = view.getSelectedVehiclePlate();
        if (clientId == null || plate == null) {
            view.showError("Selecione um cliente e depois o veículo que deseja remover.");
            return;
        }
        if (park.findSpotByPlate(plate) != null) {
            view.showError("Este veículo está estacionado no momento. Libere a vaga antes de removê-lo.");
            return;
        }
        Client c = park.findClientById(clientId);
        if (c != null && c.removeVehicleByPlate(plate)) {
            refresh();
            view.updateVehicleTable(c.getVehicles());
            notifyChange();
            view.showSuccess("Veículo " + plate + " removido.");
        }
    }

    private void notifyChange() {
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
