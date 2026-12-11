/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author aless
 */
public class PrenotazioneRicorrente extends Prenotazione{
    private String idSerie;
    private LocalDate dataFine;
    
    public PrenotazioneRicorrente(String id, Aula aula, Docente docente, TipoAttivitaEnum tipoAttivita, String denominazione,
        int capienzaMinima, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean daRiallocare, String idSerie, LocalDate dataFine) {
        
        super(id, aula, docente, tipoAttivita, denominazione, capienzaMinima, data, oraInizio, oraFine, daRiallocare);
        
        this.idSerie = idSerie;
        this.dataFine = dataFine;
    }
    
    public String getIdSerie(){
        return idSerie;
    }
    
    public void setIdSerie(String idSerie){
        this.idSerie = idSerie;
    }
    
    public LocalDate getDataFine(){
        return dataFine;
    }
    
    public void setDataFine(LocalDate dataFine){
        this.dataFine = dataFine;
    }
    
    // --Funzioni da Testare in JUnit --

    /**
     * @brief Genera l'elenco delle date settimanali comprese tra dataInizio e dataFine (estremi inclusi).
     * @param dataInizio Prima data della ricorrenza.
     * @param dataFine Data limite finale della ricorrenza.
     * @return Lista delle date con passo settimanale (vuota se i parametri sono null o dataFine precede dataInizio).
     */
    public static List<LocalDate> generaDateSettimanali(LocalDate dataInizio, LocalDate dataFine) {
        List<LocalDate> date = new ArrayList<>();
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) {
            return date;
        }
        LocalDate corrente = dataInizio;
        while (!corrente.isAfter(dataFine)) {
            date.add(corrente);
            corrente = corrente.plusWeeks(1);
        }
        return date;
    }
    
    public static boolean controllaIdSerie(String idSel, Prenotazione c){
    if (c instanceof PrenotazioneRicorrente) {
        PrenotazioneRicorrente curr = (PrenotazioneRicorrente) c;
        return idSel != null && idSel.equals(curr.getIdSerie());
    }
    return false;
    }
}
