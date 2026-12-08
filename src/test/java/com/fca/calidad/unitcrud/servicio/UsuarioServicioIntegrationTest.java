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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    // =========================================================================
    // createUser
    // =========================================================================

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

        assertThat(actualTable.getRowCount()).isEqualTo(3);
        Assertion.assertEqualsIgnoreCols(expectedTable, actualTable, new String[] { "id" });
    }

    @Test
    public void createUserEmailDuplicadoIntegrationTest() throws Exception {
        int tamanoInicial = obtenerTablaActualUsuario().getRowCount();

        Usuario resultado = servicio.createUser("Otro Nombre", "juan@correo.com", "otraPass123");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Juan Perez");
        assertThat(resultado.getEmail()).isEqualTo("juan@correo.com");

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");

        assertThat(actualTable.getRowCount()).isEqualTo(tamanoInicial);
        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void createUserDatosInvalidosIntegrationTest() throws Exception {
        assertThat(servicio.createUser("", "nuevo@correo.com", "password123")).isNull();
        assertThat(servicio.createUser("Nuevo", "correo_invalido", "password123")).isNull();
        assertThat(servicio.createUser("Nuevo", "nuevo@correo.com", "123")).isNull();

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // =========================================================================
    // findAllUsers / findUserByEmail / findUserById
    // =========================================================================

    @Test
    public void findAllUsersIntegrationTest() {
        List<Usuario> usuarios = servicio.findAllUsers();

        assertThat(usuarios).hasSize(2);
        assertThat(usuarios)
                .extracting(Usuario::getEmail)
                .containsExactlyInAnyOrder("juan@correo.com", "maria@correo.com");
    }

    @Test
    public void findUserByEmailIntegrationTest() {
        Usuario encontrado = servicio.findUserByEmail("maria@correo.com");
        Usuario noEncontrado = servicio.findUserByEmail("noexiste@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(2);
        assertThat(encontrado.getNombre()).isEqualTo("Maria Lopez");
        assertThat(noEncontrado).isNull();
    }

    @Test
    public void findUserByIdIntegrationTest() {
        Usuario encontrado = servicio.findUserById(1);
        Usuario noEncontrado = servicio.findUserById(999);

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getNombre()).isEqualTo("Juan Perez");
        assertThat(encontrado.getEmail()).isEqualTo("juan@correo.com");
        assertThat(noEncontrado).isNull();
    }

    // =========================================================================
    // updateUser
    // =========================================================================

    @Test
    public void updateUserIntegrationTest() throws Exception {
        Usuario cambios = new Usuario("Juan Actualizado", "otro@correo.com", "nuevaPass123", 1);

        Usuario actualizado = servicio.updateUser(cambios);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Juan Actualizado");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaPass123");
        assertThat(actualizado.getEmail()).isEqualTo("juan@correo.com");

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/updateUserExpected.xml").getTable("Usuario");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    @Test
    public void updateUserNoExistenteIntegrationTest() throws Exception {
        Usuario inexistente = new Usuario("Fantasma", "fantasma@correo.com", "password123", 999);

        assertThatThrownBy(() -> servicio.updateUser(inexistente))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // =========================================================================
    // deleteUser
    // =========================================================================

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

    @Test
    public void deleteUserNoExistenteIntegrationTest() throws Exception {
        int tamanoInicial = obtenerTablaActualUsuario().getRowCount();

        boolean eliminado = servicio.deleteUser(999);

        assertThat(eliminado).isFalse();

        ITable actualTable = obtenerTablaActualUsuario();
        ITable expectedTable = loadDataSet("datasets/initDB.xml").getTable("Usuario");

        assertThat(actualTable.getRowCount()).isEqualTo(tamanoInicial);
        Assertion.assertEquals(expectedTable, actualTable);
    }
}
