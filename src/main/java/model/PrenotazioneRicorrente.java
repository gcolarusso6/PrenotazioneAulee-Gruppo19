/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;


import java.time.LocalDate;
import java.time.LocalTime;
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
}
