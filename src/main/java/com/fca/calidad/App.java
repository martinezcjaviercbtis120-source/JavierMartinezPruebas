package com.fca.calidad;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;
import com.fca.calidad.unitcrud.servicio.UsuarioServicio;

public class App {
    public static void main(String[] args) {
        IDAOUsuario dao = new DAOUsuarioMySQL();
        UsuarioServicio servicio = new UsuarioServicio(dao);

        Usuario nuevoUsuario = servicio.createUser("Juan Perez", "juan@correo.com", "password123");

        if (nuevoUsuario != null) {
            System.out.println("Usuario insertado correctamente:");
            System.out.println("ID: " + nuevoUsuario.getId());
            System.out.println("Nombre: " + nuevoUsuario.getNombre());
            System.out.println("Email: " + nuevoUsuario.getEmail());
        } else {
            System.out.println("No se pudo insertar el usuario. Verifica los datos ingresados.");
        }
    }
}
