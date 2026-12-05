/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.util.List;
/**
 *
 * @author giuse
 */

/**
 * @tparam usa il tipo T per aumentarne la flassibilità
 */
public interface ArchivioStorage<T> {

    public List<T> salva(List<T> dati);

    public List<T> carica();
}