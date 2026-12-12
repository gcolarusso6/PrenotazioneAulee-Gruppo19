/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author nicol
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable{
    private static final long serialVersionUID = 1L;
    
    private String id;
    private Aula aula;
    private Docente docente;
    private TipoAttivitaEnum tipoAttivita;
    private String denominazione;
    private int capienzaMinima;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private boolean daRiallocare;
    
    public Prenotazione(String id, Aula aula, Docente docente, TipoAttivitaEnum tipoAttivita, String denominazione, int capienzaMinima, LocalDate data, LocalTime oraInizio, LocalTime oraFine, boolean daRiallocare){
        this.id=id;
        this.docente=docente;
        this.aula=aula;
        this.tipoAttivita=tipoAttivita;
        this.denominazione=denominazione;
        this.capienzaMinima=capienzaMinima;
        this.data=data;
        this.oraInizio=oraInizio;
        this.oraFine=oraFine;
        this.daRiallocare=daRiallocare;
    }

    public Aula getAula() {
        return aula;
    }

    public void setAula(Aula aula) {
        this.aula = aula;
    }

    public Docente getDocente() {
        return docente;
    }

    public void setDocente(Docente docente) {
        this.docente = docente;
    }
    
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public TipoAttivitaEnum getTipoAttivita() {
        return tipoAttivita;
    }

    public void setTipoAttivita(TipoAttivitaEnum tipoAttivita) {
        this.tipoAttivita = tipoAttivita;
    }

    public String getDenominazione() {
        return denominazione;
    }

    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    public int getCapienzaMinima() {
        return capienzaMinima;
    }

    public void setCapienzaMinima(int capienzaMinima) {
        this.capienzaMinima = capienzaMinima;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public boolean isDaRiallocare() {
        return daRiallocare;
    }

    public void setDaRiallocare(boolean daRiallocare) {
        this.daRiallocare = daRiallocare;
    }
    
    public boolean siSovrappone(Prenotazione altra) {
    if (altra == null)
        return false;
    if (!(this.aula.equals(altra.aula)))
        return false;
    if (!this.data.equals(altra.data))
        return false;
    return this.oraInizio.isBefore(altra.oraFine) && this.oraFine.isAfter(altra.oraInizio);
}
    

    //Verifica se una prenotazione si sovrappone a una fascia oraria nello stesso giorno.

    public boolean haStessaFasciaOraria(
            LocalDate altraData, LocalTime altroInizio, LocalTime altraFine) {

        if (this.data == null || altraData == null
                || this.oraInizio == null || this.oraFine == null
                || altroInizio == null || altraFine == null) {
            return false;
        }

        return this.data.equals(altraData)
                && this.oraInizio.isBefore(altraFine)
                && this.oraFine.isAfter(altroInizio);
    }

    @Override
    public int compareTo(Prenotazione altra){
        if (this.data.equals(altra.data))
            return this.oraInizio.compareTo(altra.oraInizio);
        else
            return this.data.compareTo(altra.data);
    }
    @Override
    public String toString(){
        return " ID: " + id + " Docente: " + docente.toString() + " Aula: " + aula.toString() + " Tipo Attività: " + tipoAttivita.toString() + " Denominazione: " + denominazione 
                + " Capienza Minima: " + capienzaMinima + " Data: " + data + " Ora Inizio: " + oraInizio + " Ora Fine: " + oraFine + '\n';
    }
    @Override
    public boolean equals(Object ob){
        if(ob==null)
            return false;
        if(this==ob)
            return true;
        if (!(ob instanceof Prenotazione))
            return false;
        Prenotazione o = (Prenotazione) ob;
        return this.id.equals(o.id);
    }
    
    public static boolean controllaMatch(Aula aulaScelta, Docente docenteScelto, TipoAttivitaEnum attivitaScelta, Prenotazione p){
        boolean matchAula = (aulaScelta == null) || p.getAula().equals(aulaScelta);
        boolean matchDocente = (docenteScelto == null) || p.getDocente().equals(docenteScelto);
        boolean matchAttivita = (attivitaScelta == null) || p.getTipoAttivita().equals(attivitaScelta);

        if (matchAula && matchDocente && matchAttivita)
            return true;
        else
            return false;
    }
    
    public static String controllaAttributi(LocalDate dataScelta,String capienza , LocalTime oraInizio, LocalTime oraFine,String id, Aula aulaScelta,Docente docenteScelto,TipoAttivitaEnum tipoScelto,String denominazione) throws NumberFormatException{
        if (dataScelta.isBefore(LocalDate.now()))
            return "Data Non Valida";
        if (!oraFine.isAfter(oraInizio))
            return "Orario Non Valido";
        int capo = Integer.parseInt(capienza);   // se problemi lancia eccezione catturata nel controller
        if (capo <= 0)
                return "Capienza deve essere > 0!";
        if (!aulaScelta.isAttiva())
            return "L'aula selezionata è disattiva!";
        if (!(aulaScelta.soddisfaCapienza(capo)))
            return "Capienza Aula insufficiente!";
        
        return "giusto";   // se return giusto è tutto corretto
    }
    
    public static String controllaSovrapposizioni(Prenotazione nuova, Prenotazione p){
            boolean stessoGiorno = p.getData().equals(nuova.getData());
            boolean orariSovrapposti = nuova.getOraInizio().isBefore(p.getOraFine()) && nuova.getOraFine().isAfter(p.getOraInizio());
            if (stessoGiorno && orariSovrapposti){
                if (p.getAula().equals(nuova.getAula())) {
                     return "Aula Già Occupata";
                }
                if (p.getDocente().equals(nuova.getDocente())){
                    return "Docente Impegnato!";
                }
            }
            return "giusto";
    }
   
    // --Funzioni da Testare in JUnit --

    /**
     * @brief Verifica se questa prenotazione appartiene al docente indicato nella data specificata.
     * @param docente Docente da confrontare.
     * @param giorno Data da confrontare.
     * @return true se docente e data coincidono, false altrimenti.
     */
    public boolean corrispondeADocenteEData(Docente docente, LocalDate giorno) {
        if (docente == null || giorno == null) {
            return false;
        }
        return docente.equals(this.getDocente()) && giorno.equals(this.getData());
    }

    /**
     * @brief Filtra una lista di prenotazioni restituendo solo quelle di un docente in una specifica data.
     * @param prenotazioni Lista completa delle prenotazioni.
     * @param docente Docente di interesse.
     * @param giorno Data di riferimento.
     * @return Lista filtrata delle prenotazioni (vuota se non presenti o se un parametro è null).
     */
    public static List<Prenotazione> filtraPerDocenteEGiorno(List<Prenotazione> prenotazioni, Docente docente, LocalDate giorno) {
        List<Prenotazione> risultato = new ArrayList<>();
        if (prenotazioni == null || docente == null || giorno == null) {
            return risultato;
        }
        for (Prenotazione p : prenotazioni) {
            if (p != null && p.corrispondeADocenteEData(docente, giorno)) {
                risultato.add(p);
            }
        }
        return risultato;
    }
    
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("H:mm");
    /**
     * @brief Converte una stringa (es. "9:00" o "09:00") in un oggetto LocalTime.
     * @param testo Stringa contenente l'orario.
     * @return LocalTime corrispondente, oppure null se il testo è vuoto o malformato.
     */
    public static LocalTime parseOrario(String testo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo.trim(), TIME_FMT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * @brief Verifica se la fascia oraria di questa prenotazione si sovrappone a quella indicata.
     * @param inizio Orario di inizio della fascia da controllare.
     * @param fine Orario di fine della fascia da controllare.
     * @return true se le due fasce orarie si sovrappongono, false altrimenti.
     */
    public boolean siSovrapponeA(LocalTime inizio, LocalTime fine) {
        if (inizio == null || fine == null || this.getOraInizio() == null || this.getOraFine() == null) {
            return false;
        }
        return inizio.isBefore(this.getOraFine()) && fine.isAfter(this.getOraInizio());
    }

    /**
     * @brief Controlla se un'aula è libera nella data e fascia oraria indicate.
     * @param prenotazioni Lista delle prenotazioni esistenti.
     * @param aula Aula da verificare.
     * @param data Data richiesta.
     * @param inizio Orario di inizio richiesto.
     * @param fine Orario di fine richiesto.
     * @return true se non esistono conflitti per quell'aula, false altrimenti.
     */
    public static boolean isAulaLibera(List<Prenotazione> prenotazioni, Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        if (aula == null || data == null || inizio == null || fine == null) {
            return false;
        }
        if (prenotazioni == null) {
            return true;
        }
        for (Prenotazione p : prenotazioni) {
            if (p == null || p.getAula() == null || p.getData() == null) {
                continue;
            }
            if (p.getAula().getCodice().equals(aula.getCodice()) && p.getData().equals(data)) {
                if (p.siSovrapponeA(inizio, fine)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Controlla se un docente è libero nella data e fascia oraria indicate.
     * @param prenotazioni Lista delle prenotazioni esistenti.
     * @param docente Docente da verificare.
     * @param data Data richiesta.
     * @param inizio Orario di inizio richiesto.
     * @param fine Orario di fine richiesto.
     * @return true se il docente non ha altri impegni sovrapposti, false altrimenti.
     */
    public static boolean isDocenteLibero(List<Prenotazione> prenotazioni, Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
        if (docente == null || docente.getEmail() == null || data == null || inizio == null || fine == null) {
            return false;
        }
        if (prenotazioni == null) {
            return true;
        }
        for (Prenotazione p : prenotazioni) {
            if (p == null || p.getDocente() == null || p.getDocente().getEmail() == null || p.getData() == null) {
                continue;
            }
            boolean stessoDocente = p.getDocente().getEmail().equalsIgnoreCase(docente.getEmail());
            if (stessoDocente && p.getData().equals(data)) {
                if (p.siSovrapponeA(inizio, fine)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Filtra le aule attive per capienza minima e, opzionalmente, per disponibilità oraria.
     * @param elencoAule Lista completa delle aule.
     * @param prenotazioni Lista delle prenotazioni esistenti.
     * @param capienzaMin Capienza minima richiesta.
     * @param data Data da controllare (usata solo se filtraPerOrario è true).
     * @param inizio Ora di inizio (usata solo se filtraPerOrario è true).
     * @param fine Ora di fine (usata solo se filtraPerOrario è true).
     * @param filtraPerOrario true per verificare anche la disponibilità nella fascia oraria.
     * @return Lista delle aule idonee e disponibili.
     */
    public static List<Aula> filtraAuleDisponibili(List<Aula> elencoAule, List<Prenotazione> prenotazioni,
            int capienzaMin, LocalDate data, LocalTime inizio, LocalTime fine, boolean filtraPerOrario) {
        List<Aula> risultato = new ArrayList<>();
        if (elencoAule == null) {
            return risultato;
        }
        for (Aula a : elencoAule) {
            if (a == null || !a.soddisfaRequisiti(capienzaMin)) {
                continue;
            }
            if (filtraPerOrario && !isAulaLibera(prenotazioni, a, data, inizio, fine)) {
                continue;
            }
            risultato.add(a);
        }
        return risultato;
    }
}
