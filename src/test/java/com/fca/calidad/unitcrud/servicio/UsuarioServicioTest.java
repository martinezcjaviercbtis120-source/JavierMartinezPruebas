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

    // =========================================================================
    // createUser
    // =========================================================================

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

    @Test
    public void createUserNombreInvalidoTest() {
        assertThat(servicio.createUser(null, "juan@correo.com", "password123")).isNull();
        assertThat(servicio.createUser("", "juan@correo.com", "password123")).isNull();
        assertThat(servicio.createUser("   ", "juan@correo.com", "password123")).isNull();

        assertThat(db).isEmpty();
        verify(dao, never()).findUserByEmail(anyString());
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    public void createUserEmailInvalidoTest() {
        assertThat(servicio.createUser("Juan Perez", null, "password123")).isNull();
        assertThat(servicio.createUser("Juan Perez", "juancorreo.com", "password123")).isNull();

        assertThat(db).isEmpty();
        verify(dao, never()).findUserByEmail(anyString());
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    public void createUserPasswordInvalidaTest() {
        assertThat(servicio.createUser("Juan Perez", "juan@correo.com", null)).isNull();
        assertThat(servicio.createUser("Juan Perez", "juan@correo.com", "1234567")).isNull();
        assertThat(servicio.createUser("Juan Perez", "juan@correo.com", "12345678901234567")).isNull();

        assertThat(db).isEmpty();
        verify(dao, never()).findUserByEmail(anyString());
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    public void createUserPasswordEnLimitesValidosTest() {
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

        Usuario usuarioMin = servicio.createUser("Ana", "ana@correo.com", "12345678");
        Usuario usuarioMax = servicio.createUser("Luis", "luis@correo.com", "1234567890123456");

        assertThat(usuarioMin).isNotNull();
        assertThat(usuarioMin.getId()).isEqualTo(1);
        assertThat(usuarioMax).isNotNull();
        assertThat(usuarioMax.getId()).isEqualTo(2);
        assertThat(db).hasSize(2);
    }

    // =========================================================================
    // findAllUsers
    // =========================================================================

    @Test
    public void findAllUsersConDatosTest() {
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

    @Test
    public void findAllUsersBaseDeDatosVaciaTest() {
        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) throws Throwable {
                return new ArrayList<>(db.values());
            }
        });

        List<Usuario> resultado = servicio.findAllUsers();

        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
        verify(dao).findAll();
    }

    @Test
    public void findAllUsersCuandoDaoRetornaNullTest() {
        when(dao.findAll()).thenAnswer(new Answer<List<Usuario>>() {
            @Override
            public List<Usuario> answer(InvocationOnMock invocation) throws Throwable {
                return null;
            }
        });

        List<Usuario> resultado = servicio.findAllUsers();

        assertThat(resultado).isNotNull();
        assertThat(resultado).isEmpty();
        verify(dao).findAll();
    }

    // =========================================================================
    // findUserByEmail
    // =========================================================================

    @Test
    public void findUserByEmailExistenteTest() {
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
    }

    @Test
    public void findUserByEmailNoExistenteTest() {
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

        Usuario resultado = servicio.findUserByEmail("noexiste@correo.com");

        assertThat(resultado).isNull();
    }

    // =========================================================================
    // findUserById
    // =========================================================================

    @Test
    public void findUserByIdExistenteTest() {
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
    }

    @Test
    public void findUserByIdNoExistenteTest() {
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        Usuario resultado = servicio.findUserById(99);

        assertThat(resultado).isNull();
    }

    // =========================================================================
    // updateUser
    // =========================================================================

    @Test
    public void updateUserCaminoFelizTest() {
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

        Usuario cambios = new Usuario("Juan Actualizado", "otro@correo.com", "nuevaPass123", 1);
        Usuario actualizado = servicio.updateUser(cambios);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Juan Actualizado");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPass123");
        assertThat(actualizado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(db.get(1).getNombre()).isEqualTo("Juan Actualizado");
        assertThat(db.get(1).getPassword()).isEqualTo("nuevaPass123");

        verify(dao).findById(1);
        verify(dao).update(any(Usuario.class));
    }

    @Test
    public void updateUserNoExistenteLanzaExcepcionTest() {
        when(dao.findById(anyInt())).thenAnswer(new Answer<Usuario>() {
            @Override
            public Usuario answer(InvocationOnMock invocation) throws Throwable {
                int idBuscado = (Integer) invocation.getArguments()[0];
                return db.get(idBuscado);
            }
        });

        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "password123", 99);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");

        verify(dao).findById(99);
        verify(dao, never()).update(any(Usuario.class));
    }

    @Test
    public void updateUserNombreVacioONullMantieneNombreAnteriorTest() {
        Usuario original = new Usuario("Nombre Original", "user@correo.com", "password123", 1);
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

        Usuario actualizadoEspacios = servicio.updateUser(new Usuario("   ", "user@correo.com", "nuevaPass456", 1));
        assertThat(actualizadoEspacios.getNombre()).isEqualTo("Nombre Original");
        assertThat(actualizadoEspacios.getPassword()).isEqualTo("nuevaPass456");

        Usuario actualizadoNull = servicio.updateUser(new Usuario(null, "user@correo.com", "otraPass7890", 1));
        assertThat(actualizadoNull.getNombre()).isEqualTo("Nombre Original");
        assertThat(actualizadoNull.getPassword()).isEqualTo("otraPass7890");
    }

    @Test
    public void updateUserPasswordInvalidaMantienePasswordAnteriorTest() {
        Usuario original = new Usuario("Nombre Original", "user@correo.com", "password123", 1);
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

        Usuario actualizadaCorta = servicio.updateUser(new Usuario("Nuevo Nombre 1", "user@correo.com", "1234567", 1));
        assertThat(actualizadaCorta.getNombre()).isEqualTo("Nuevo Nombre 1");
        assertThat(actualizadaCorta.getPassword()).isEqualTo("password123");

        Usuario actualizadaLarga = servicio.updateUser(
                new Usuario("Nuevo Nombre 2", "user@correo.com", "12345678901234567", 1));
        assertThat(actualizadaLarga.getNombre()).isEqualTo("Nuevo Nombre 2");
        assertThat(actualizadaLarga.getPassword()).isEqualTo("password123");

        Usuario actualizadaNull = servicio.updateUser(new Usuario("Nuevo Nombre 3", "user@correo.com", null, 1));
        assertThat(actualizadaNull.getNombre()).isEqualTo("Nuevo Nombre 3");
        assertThat(actualizadaNull.getPassword()).isEqualTo("password123");
    }

    // =========================================================================
    // deleteUser
    // =========================================================================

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
}
