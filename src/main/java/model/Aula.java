/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author nicol
 */
public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String codice;
    private String nome;
    private String edificio;
    private String piano;
    private int capienza;
    boolean attiva;
    
    public Aula(String codice, String nome, String edificio, String piano, int capienza, boolean attiva){
        this.codice=codice;
        this.nome=nome;
        this.edificio=edificio;
        this.piano=piano;
        this.capienza=capienza;
        this.attiva=attiva;
    }
    public String getCodice(){
        return codice;
    }
    public String getNome(){
        return nome;
    }
    public String getEdificio(){
        return edificio;
    }
    public String getPiano(){
        return piano;
    }
    public int getCapienza(){
        return capienza;
    }
    public boolean isAttiva(){
        return attiva;
    }
    public boolean soddisfaCapienza(int capMin){
        return capienza>=capMin;
    }
    public void setCodice(String codice){
        this.codice=codice;
    }
    public void setNome(String nome){
        this.nome=nome;
    }
    public void setEdificio(String edificio){
        this.edificio=edificio;
    }
    public void setPiano(String piano){
        this.piano=piano;
    }
    public void setAttiva(boolean attiva){
        this.attiva=attiva;
    }
    @Override
    public boolean equals(Object ob){
        if(ob==null)
            return false;
        if (this==ob)
            return true;
        if (!(this.getClass().getName().equals(ob.getClass().getName())))
            return false;
        Aula o = (Aula) ob;
        return this.codice.equals(o.codice);
    }
    
    @Override
    public String toString() {
        return nome + "\n" + "codice: " + codice + "\n(" + capienza + " posti)\n";
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(codice);
    }
    
    // --Funzioni da testare in JUnit--
    
    public static int verificaCapienza(String capienza) throws NumberFormatException {
        int cap = Integer.parseInt(capienza);

        if (cap <= 0)
            return -1;

        return cap;
    }
    public static int verificaCapienzaMinima(String capienza) throws NumberFormatException {
        int cap = Integer.parseInt(capienza);

        if (cap < 0)
            return -1;

        return cap;
    }
    public static boolean match(String codice, String nome, String piano, String edificio, String capienza, Aula altra){
        boolean matchCodice = codice.isEmpty() || altra.getCodice().contains(codice);
        boolean matchNome = nome.isEmpty() || altra.getNome().contains(nome);
        boolean matchCapienza = capienza.isEmpty() || altra.getCapienza() >= Integer.parseInt(capienza);
        boolean matchPiano = piano.isEmpty() || altra.getPiano().contains(piano);
        boolean matchEdificio = edificio.isEmpty() || altra.getEdificio().contains(edificio);
        if (matchCodice && matchNome && matchCapienza && matchEdificio && matchPiano) { 
            return true;
        }
        else
            return false;
    }

    /**
     * @brief Verifica se l'aula è attiva e soddisfa la capienza minima richiesta.
     * @param capienzaMin Capienza minima richiesta.
     * @return true se l'aula è attiva e ha capienza sufficiente, false altrimenti.
     */
    public boolean soddisfaRequisiti(int capienzaMin) {
        return this.isAttiva() && this.soddisfaCapienza(capienzaMin);
    }

    /**
     * @brief Restituisce la lista delle sole aule attive.
     * @param elencoAule Lista completa delle aule.
     * @return Lista contenente solo le aule attive (vuota se elencoAule è null).
     */
    public static List<Aula> filtraAttive(List<Aula> elencoAule) {
        List<Aula> attive = new ArrayList<>();
        if (elencoAule == null) {
            return attive;
        }
        for (Aula a : elencoAule) {
            if (a != null && a.isAttiva()) {
                attive.add(a);
            }
        }
        return attive;
    }
}
