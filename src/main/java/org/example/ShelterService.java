package org.example;

import java.util.ArrayList;
import java.util.List;

public class ShelterService {

    private final List<Shelter> shelters = new ArrayList<>();

    public ShelterService() {

        shelters.add(new Shelter(
                "Укриття №1",
                "Шевченка 12",
                150,
                "Доступно"
        ));

        shelters.add(new Shelter(
                "Паркінг ТРЦ",
                "Лесі Українки 45",
                500,
                "Доступно"
        ));

        shelters.add(new Shelter(
                "Підвал адміністрації",
                "Соборна 3",
                80,
                "Заповнено"
        ));
    }

    public List<Shelter> getAll() {
        return shelters;
    }

    public void addShelter(String name, String address, int capacity) {

        shelters.add(new Shelter(
                name,
                address,
                capacity,
                "Доступно"
        ));
    }
}