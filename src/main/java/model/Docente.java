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
public class Docente implements Comparable<Docente>, Serializable {
    private String nome;
    private String cognome;
    private String email;
    
    public Docente(String nome, String cognome, String email){
        this.nome=nome;
        this.cognome=cognome;
        this.email=email;
    }
    public String getNome(){
        return nome;
    }
    public String getCognome(){
        return cognome;
    }
    public String getEmail(){
        return email;
    }
    public void setNome(String nome){
        this.nome=nome;
    }
    public void setCognome(String cognome){
        this.cognome=cognome;
    }
    public void setEmail(String email){
        this.email=email;
    }
    
    public static boolean controllaEmail(String mail){
        if (mail == null) return false;
        return mail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$");
    }
    public static boolean controllaMatch(String nome, String cognome, String email, Docente o){
        boolean matchNome = nome.isEmpty() || o.getNome().contains(nome);
        boolean matchCognome = cognome.isEmpty() || o.getCognome().contains(cognome);
        boolean matchEmail = email.isEmpty() || o.getEmail().contains(email);
        
        return (matchNome && matchCognome && matchEmail);
    }
    
    @Override
    public boolean equals(Object ob){
        if(ob==null)
            return false;
        if (this==ob)
            return true;
        if (!(this.getClass().getName().equals(ob.getClass().getName())))
            return false;
        Docente o = (Docente) ob;
        return this.email.equals(o.email);
    }
    @Override
    public int compareTo(Docente altro){
        if (this.cognome.equals(altro.cognome))
            return this.nome.compareTo(altro.nome);
        else
            return this.cognome.compareTo(altro.cognome);
    }
    
    @Override
    public String toString() {
        return cognome + " " + nome + "\n" + email;
    }   
}
