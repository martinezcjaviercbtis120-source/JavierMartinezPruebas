package com.fca.calidad.unitcrud.servicio;

import java.io.InputStream;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fca.calidad.unitcrud.dao.DAOUsuarioMySQL;
import com.fca.calidad.unitcrud.dao.IDAOUsuario;
import com.fca.calidad.unitcrud.modelo.Usuario;

import static org.assertj.core.api.Assertions.assertThat;

public class UsuarioServicioIntegrationTest extends DBTestCase {

    private IDAOUsuario dao;
    private UsuarioServicio servicio;

    public UsuarioServicioIntegrationTest() {
        super();
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3307/calidadSoftware2026");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, "root");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, "123456");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA, "calidadSoftware2026");
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
        config.setProperty(DatabaseConfig.FEATURE_CASE_SENSITIVE_TABLE_NAMES, true);
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        return loadDataSet("datasets/initDB.xml");
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.NONE;
    }

    private IDataSet loadDataSet(String resourcePath) throws Exception {
        InputStream stream = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalArgumentException("No se encontró el archivo de dataset: " + resourcePath);
        }
        return new FlatXmlDataSetBuilder().build(stream);
    }

    private ITable obtenerTablaActualUsuario() throws Exception {
        IDatabaseConnection connection = getConnection();
        try {
            return connection.createQueryTable(
                    "Usuario",
                    "SELECT id, nombre, email, password FROM Usuario ORDER BY id");
        } finally {
            connection.close();
        }
    }

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new DAOUsuarioMySQL();
        servicio = new UsuarioServicio(dao);
    }

    @AfterEach
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
    }

    // 1. Crear un usuario (createUser)
    @Test
    public void createUserIntegrationTest() throws Exception {
        Usuario creado = servicio.createUser("Carlos Ruiz", "carlos@correo.com", "claveSegura1");

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isGreaterThan(0);
        assertThat(creado.getNombre()).isEqualTo("Carlos Ruiz");
        assertThat(creado.getEmail()).isEqualTo("carlos@correo.com");
        assertThat(creado.getPassword()).isEqualTo("claveSegura1");

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/createUserExpected.xml").getTable("Usuario");

        assertThat(actualTable.getRowCount()).isEqualTo(expectedTable.getRowCount());
        Assertion.assertEqualsIgnoreCols(expectedTable, actualTable, new String[] { "id" });
    }

    // 2. Borrar usuario (deleteUser)
    @Test
    public void deleteUserIntegrationTest() throws Exception {
        int tamanoInicial = obtenerTablaActualUsuario().getRowCount();

        boolean eliminado = servicio.deleteUser(1);

        assertThat(eliminado).isTrue();

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/deleteUserExpected.xml").getTable("Usuario");

        assertThat(actualTable.getRowCount()).isEqualTo(tamanoInicial - 1);
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 3. Actualizar password (updateUser)
    @Test
    public void updateUserPasswordIntegrationTest() throws Exception {
        Usuario cambios = new Usuario("Juan Actualizado", "juan@correo.com", "nuevaPass123", 1);

        Usuario actualizado = servicio.updateUser(cambios);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Juan Actualizado");
        assertThat(actualizado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPass123");

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/updateUserExpected.xml").getTable("Usuario");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 4. Buscar por email (findUserByEmail)
    @Test
    public void findUserByEmailIntegrationTest() throws Exception {
        Usuario encontrado = servicio.findUserByEmail("maria@correo.com");

        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");
        ITable actualTable = obtenerTablaActualUsuario();

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(Integer.parseInt(expectedTable.getValue(1, "id").toString()));
        assertThat(encontrado.getNombre()).isEqualTo(expectedTable.getValue(1, "nombre").toString());
        assertThat(encontrado.getEmail()).isEqualTo(expectedTable.getValue(1, "email").toString());
        assertThat(encontrado.getPassword()).isEqualTo(expectedTable.getValue(1, "password").toString());

        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 5. Buscar todos (findAllUsers)
    @Test
    public void findAllUsersIntegrationTest() throws Exception {
        List<Usuario> usuarios = servicio.findAllUsers();

        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");
        ITable actualTable = obtenerTablaActualUsuario();

        assertThat(usuarios).hasSize(expectedTable.getRowCount());
        assertThat(usuarios)
                .extracting(Usuario::getEmail)
                .containsExactlyInAnyOrder(
                        expectedTable.getValue(0, "email").toString(),
                        expectedTable.getValue(1, "email").toString());

        Assertion.assertEquals(expectedTable, actualTable);
    }
}
