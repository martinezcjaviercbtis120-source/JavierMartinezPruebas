package com.fca.calidad.unitcrud.servicio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class UsuarioServicioTest {

    private IDAOUsuario dao;
    private UsuarioServicio servicio;
    private HashMap<Integer, Usuario> db;

    @BeforeEach
    public void setUp() {
        dao = mock(IDAOUsuario.class);
        servicio = new UsuarioServicio(dao);
        db = new HashMap<>();
    }

    // 1. Crear un usuario - camino feliz (createUser)
    @Test
    public void createUserCaminoFelizTest() {
        when(dao.findUserByEmail(anyString())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                String emailBuscado = (String) invocation.getArguments()[0];
                for (Usuario u : db.values()) {
                    if (u.getEmail().equals(emailBuscado)) {
                        return u;
                    }
                }
                return null;
            }
        });

        when(dao.save(any(Usuario.class))).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                Usuario arg = (Usuario) invocation.getArguments()[0];
                int id = db.size() + 1;
                arg.setId(id);
                db.put(id, arg);
                return id;
            }
        });

        Usuario resultado = servicio.createUser("Juan Perez", "juan@correo.com", "password123");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(resultado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(resultado.getPassword()).isEqualTo("password123");
        assertThat(db).hasSize(1);
        assertThat(db.get(1)).isSameAs(resultado);

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao).save(any(Usuario.class));
    }

    // 2. Crear usuario - con correo que ya existe - no feliz (createUser)
    @Test
    public void createUserEmailYaRegistradoTest() {
        Usuario existente = new Usuario("Juan Perez", "juan@correo.com", "password123", 1);
        db.put(existente.getId(), existente);
        int tamanoInicial = db.size();

        when(dao.findUserByEmail(anyString())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                String emailBuscado = (String) invocation.getArguments()[0];
                for (Usuario u : db.values()) {
                    if (u.getEmail().equals(emailBuscado)) {
                        return u;
                    }
                }
                return null;
            }
        });

        when(dao.save(any(Usuario.class))).thenAnswer(new Answer<Integer>() {
            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                Usuario arg = (Usuario) invocation.getArguments()[0];
                int id = db.size() + 1;
                arg.setId(id);
                db.put(id, arg);
                return id;
            }
        });

        Usuario resultado = servicio.createUser("Otro Nombre", "juan@correo.com", "otraPass123");

        assertThat(db.size()).isEqualTo(tamanoInicial);
        assertThat(resultado).isSameAs(existente);
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");

        verify(dao).findUserByEmail("juan@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    // 3. Borrar - camino feliz (deleteUser)
    @Test
    public void deleteUserCaminoFelizTest() {
        Usuario u1 = new Usuario("Maria", "maria@correo.com", "password123", 1);
        Usuario u2 = new Usuario("Pedro", "pedro@correo.com", "password456", 2);
        db.put(u1.getId(), u1);
        db.put(u2.getId(), u2);
        int tamanoInicial = db.size();

        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        when(dao.deleteById(anyInt())).thenAnswer(new Answer<Boolean>() {
            @Override
            public Boolean answer(InvocationOnMock invocation) throws Throwable {
                int idEliminar = (Integer) invocation.getArguments()[0];
                return db.remove(idEliminar) != null;
            }
        });

        boolean eliminado = servicio.deleteUser(1);

        assertThat(eliminado).isTrue();
        assertThat(db.size()).isEqualTo(tamanoInicial - 1);
        assertThat(db).doesNotContainKey(1);
        assertThat(db).containsKey(2);

        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    // 4. Borrar - no feliz cuando no existe (deleteUser)
    @Test
    public void deleteUserNoExistenteTest() {
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        boolean eliminado = servicio.deleteUser(99);

        assertThat(eliminado).isFalse();
        assertThat(db).isEmpty();

        verify(dao).findById(99);
        verify(dao, never()).deleteById(anyInt());
    }

    // 5. Actualizar password - camino feliz (updateUser)
    @Test
    public void updateUserPasswordCaminoFelizTest() {
        Usuario original = new Usuario("Juan Perez", "juan@correo.com", "password123", 1);
        db.put(original.getId(), original);

        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        when(dao.update(any(Usuario.class))).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                Usuario arg = (Usuario) invocation.getArguments()[0];
                db.put(arg.getId(), arg);
                return db.get(arg.getId());
            }
        });

        Usuario cambios = new Usuario("Juan Perez", "juan@correo.com", "nuevaPass123", 1);
        Usuario actualizado = servicio.updateUser(cambios);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Juan Perez");
        assertThat(actualizado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPass123");
        assertThat(db.get(1).getPassword()).isEqualTo("nuevaPass123");

        verify(dao).findById(1);
        verify(dao).update(any(Usuario.class));
    }

    // 6. Actualizar password - no feliz cuando no existe (updateUser)
    @Test
    public void updateUserPasswordNoExistenteTest() {
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "nuevaPass123", 99);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");

        verify(dao).findById(99);
        verify(dao, never()).update(any(Usuario.class));
    }

    // 7. Buscar por email (findUserByEmail)
    @Test
    public void findUserByEmailTest() {
        Usuario u1 = new Usuario("Ana", "ana@correo.com", "password123", 1);
        db.put(u1.getId(), u1);

        when(dao.findUserByEmail(anyString())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                String emailBuscado = (String) invocation.getArguments()[0];
                for (Usuario u : db.values()) {
                    if (u.getEmail().equals(emailBuscado)) {
                        return u;
                    }
                }
                return null;
            }
        });

        Usuario resultado = servicio.findUserByEmail("ana@correo.com");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Ana");
        assertThat(resultado.getEmail()).isEqualTo("ana@correo.com");

        verify(dao).findUserByEmail("ana@correo.com");
    }

    // 8. Buscar por id (findUserById)
    @Test
    public void findUserByIdTest() {
        Usuario u1 = new Usuario("Carlos", "carlos@correo.com", "password123", 1);
        db.put(u1.getId(), u1);

        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        Usuario resultado = servicio.findUserById(1);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Carlos");
        assertThat(resultado.getEmail()).isEqualTo("carlos@correo.com");

        verify(dao).findById(1);
    }

    // 9. Buscar todos (findAllUsers)
    @Test
    public void findAllUsersTest() {
        Usuario u1 = new Usuario("Ana", "ana@correo.com", "password123", 1);
        Usuario u2 = new Usuario("Luis", "luis@correo.com", "password456", 2);
        db.put(u1.getId(), u1);
        db.put(u2.getId(), u2);

        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) throws Throwable {
                return new ArrayList<>(db.values());
            }
        });

        List<Usuario> resultado = servicio.findAllUsers();

        assertThat(resultado).hasSize(2);
        assertThat(resultado).containsExactlyInAnyOrder(u1, u2);

        verify(dao).findAll();
    }
}
