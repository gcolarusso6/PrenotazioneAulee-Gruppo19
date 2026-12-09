/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package service;
import model.*;
/**
 *
 * @author nicol
 */
public class DocenteService {
    public boolean controllaMatch(String nome, String cognome, String email, Docente o){
        boolean matchCognome = cognome.isEmpty() || o.getCognome().contains(cognome);
        boolean matchNome = nome.isEmpty() || o.getNome().contains(nome);
        boolean matchEmail = email.isEmpty() || o.getEmail().contains(email);
        return matchCognome && matchNome && matchEmail;
    }

    public boolean controllaEmail(String text) {
        return text.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}");
    }
    
}
