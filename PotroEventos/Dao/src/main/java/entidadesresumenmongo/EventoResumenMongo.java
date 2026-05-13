/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidadesresumenmongo;

import java.time.LocalDateTime;
import org.bson.types.ObjectId;

/**
 *
 * @author maria
 */
public class EventoResumenMongo {

    private ObjectId id;
    private String nombre;
    private LocalDateTime fechaHora;

    public EventoResumenMongo() {
    }

    public EventoResumenMongo(ObjectId id, String nombre, LocalDateTime fechaHora) {
        this.id = id;
        this.nombre = nombre;
        this.fechaHora = fechaHora;
    }

    public EventoResumenMongo(String nombre, LocalDateTime fechaHora) {
        this.nombre = nombre;
        this.fechaHora = fechaHora;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getIdComoTexto() {
        if (id == null) {
            return null;
        }
        return id.toHexString();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

}
