/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import model.ArchivioStorage;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author giuse
 */

/**
 * @note Il vincolo `T extends Serializable` non è obbligatorio, ma forza un controllo
 * a tempo di compilazione evitando eccezioni a runtime su Classi non serializzabili.
 */
public class FileBinarioStorage<T extends Serializable> implements ArchivioStorage<T> {

    private String nomeFile;

    public FileBinarioStorage(String nomeFile) {
        this.nomeFile = nomeFile;
    }

    /**
     * @brief Serializza e salva la lista di dati su file binario.
     * @param dati Lista di elementi da salvare.
     * @return La lista salvata, oppure null in caso di errore di I/O.
     */
    @Override
    public List<T> salva(List<T> dati) {
        if (dati == null)
            return null;
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(nomeFile))) {
            oos.writeObject(new ArrayList<>(dati)); //converto automaticamente ObservableList
            return dati;
        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio del file: " + e.getMessage());
            return null;
        }
    }

    /**
    * @brief Deserializza e carica la lista di dati dal file binario.
    * @return La lista caricata, oppure una lista vuota se il file non esiste o si verifica un errore.
    */
    @Override
    public List<T> carica() {
        File file = new File(nomeFile);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<T> dati = (List<T>) ois.readObject();
            //se il file è vuoto, returna un nuovo arrayList anzicché "dati"
            if (dati == null) {
                return new ArrayList<>();
            }
            dati.removeIf(java.util.Objects::isNull);
            return dati;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Errore durante il caricamento del file: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
