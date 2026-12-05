/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.io.Serializable;

/**
 *
 * @author nicol
 */
public class Aula implements Serializable {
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
    public String toString(){
        String testo = Boolean.toString(attiva);
        return " Codice: " + codice + " Nome: " + nome + " Edificio: " + edificio + " Piano: " + piano + " Capienza: " + capienza + " Stato: " + testo + '\n';
    }
    
}
