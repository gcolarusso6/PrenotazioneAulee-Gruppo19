/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author nicol
 */
public enum TipoAttivitaEnum {
    LEZIONE("Lezione"),
    ESAME("Esame"),
    SEMINARIO("Seminario"),
    ESERCITAZIONE("Esercitazione"),
    LABORATORIO("Laboratorio"),
    RICEVIMENTO("Ricevimento Studenti"),
    SEDUTA_LAUREA("Seduta di Laurea"),
    CONVEGNO("Convegno"),
    ALTRO("Altro");             // ad ogni parametro ho associato una sua etichetta

    private final String etichetta;

    TipoAttivitaEnum(String etichetta) {
        this.etichetta = etichetta;
    }
    @Override
    public String toString() {
        return etichetta;
    }
}
