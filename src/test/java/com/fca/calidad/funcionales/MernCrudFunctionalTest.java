package com.fca.calidad.funcionales;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.assertj.core.api.Assertions.assertThat;

public class MernCrudFunctionalTest {

    private static final String BASE_URL = "https://mern-crud-mpfr.onrender.com/";

    private WebDriver driver;
    private WebDriverWait wait;
    private List<String> emailsCreados;

    @BeforeEach
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1440,900");
        } else {
            options.addArguments("--start-maximized");
        }

        driver = new ChromeDriver(options);
        // Render puede tardar al iniciar en frío, por lo que se usa una espera explícita amplia
        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        emailsCreados = new ArrayList<>();

        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add New']")));
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            try {
                for (String email : emailsCreados) {
                    eliminarUsuarioPorEmailSiExiste(email);
                }
            } finally {
                driver.quit();
            }
        }
    }

    @Test
    public void crearUsuarioCaminoFelizTest() {
        String nombre = "Juan Perez";
        String email = "user_" + System.currentTimeMillis() + "@test.com";
        String edad = "25";
        String genero = "Male";

        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario(nombre, email, edad, genero);

        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        String titulo = mensajeExito.findElement(By.cssSelector(".header")).getText();
        String descripcion = mensajeExito.findElement(By.tagName("p")).getText();

        assertThat(titulo).isEqualTo("Nice one!");
        assertThat(descripcion).isEqualTo("Successfully added!");
        emailsCreados.add(email);

        cerrarModalActivo();

        WebElement filaUsuario = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]")));
        List<WebElement> columnas = filaUsuario.findElements(By.tagName("td"));

        assertThat(columnas.get(0).getText()).isEqualTo(nombre);
        assertThat(columnas.get(1).getText()).isEqualTo(email);
        assertThat(columnas.get(2).getText()).isEqualTo(edad);
        assertThat(columnas.get(3).getText()).isEqualTo("m");
    }

    @Test
    public void crearUsuarioCorreoRepetidoTest() {
        String emailRepetido = "dup_" + System.currentTimeMillis() + "@test.com";

        // 1. Crear el usuario original
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario("Usuario Original", emailRepetido, "28", "Male");

        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        assertThat(mensajeExito.findElement(By.tagName("p")).getText()).isEqualTo("Successfully added!");
        emailsCreados.add(emailRepetido);

        cerrarModalActivo();

        List<WebElement> filasAntes = driver.findElements(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailRepetido + "']]"));
        assertThat(filasAntes).hasSize(1);

        // 2. Intentar crear un segundo usuario con el mismo correo electrónico
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario("Usuario Duplicado", emailRepetido, "30", "Female");

        WebElement mensajeAdvertencia = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.yellow.warning.message")));
        String titulo = mensajeAdvertencia.findElement(By.cssSelector(".header")).getText();
        String descripcion = mensajeAdvertencia.findElement(By.tagName("p")).getText();

        assertThat(titulo).isEqualTo("Woah!");
        assertThat(descripcion).isEqualTo("That email is already taken.");

        cerrarModalActivo();

        // 3. Verificar que no se duplicó el registro en la tabla
        List<WebElement> filasDespues = driver.findElements(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailRepetido + "']]"));
        assertThat(filasDespues).hasSize(1);
    }

    @Test
    public void actualizarUsuarioCaminoFelizTest() {
        String email = "edit_" + System.currentTimeMillis() + "@test.com";
        String nombreOriginal = "Carlos Original";
        String edadOriginal = "22";
        String nombreActualizado = "Carlos Actualizado";
        String edadActualizada = "35";

        // 1. Crear un usuario base
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario(nombreOriginal, email, edadOriginal, "Male");

        WebElement mensajeCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        assertThat(mensajeCreacion.findElement(By.tagName("p")).getText()).isEqualTo("Successfully added!");
        emailsCreados.add(email);

        cerrarModalActivo();

        // 2. Abrir modal de edición desde el botón Edit y modificar nombre y edad
        WebElement modalEdicion = abrirModalEditarUsuario(email);
        reemplazarTextoCampo(modalEdicion.findElement(By.name("name")), nombreActualizado);
        reemplazarTextoCampo(modalEdicion.findElement(By.name("age")), edadActualizada);
        modalEdicion.findElement(By.cssSelector("form button.ui.blue")).click();

        // 3. Validar el mensaje de actualización exitosa
        WebElement mensajeExito = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        String titulo = mensajeExito.findElement(By.cssSelector(".header")).getText();
        String descripcion = mensajeExito.findElement(By.tagName("p")).getText();

        assertThat(titulo).isEqualTo("Nice one!");
        assertThat(descripcion).isEqualTo("Successfully updated!");

        cerrarModalActivo();

        // 4. Comprobar los nuevos datos reflejados en la tabla
        WebElement filaActualizada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]")));
        List<WebElement> columnas = filaActualizada.findElements(By.tagName("td"));

        assertThat(columnas.get(0).getText()).isEqualTo(nombreActualizado);
        assertThat(columnas.get(1).getText()).isEqualTo(email);
        assertThat(columnas.get(2).getText()).isEqualTo(edadActualizada);
        assertThat(columnas.get(3).getText()).isEqualTo("m");
    }

    @Test
    public void actualizarUsuarioCorreoInvalidoTest() {
        String emailOriginal = "valid_" + System.currentTimeMillis() + "@test.com";
        String emailInvalido = "pruebausuario@invalido";

        // 1. Crear un usuario existente con correo válido
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario("Usuario Valido", emailOriginal, "26", "Female");

        WebElement mensajeCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        assertThat(mensajeCreacion.findElement(By.tagName("p")).getText()).isEqualTo("Successfully added!");
        emailsCreados.add(emailOriginal);

        cerrarModalActivo();

        // 2. Editar el usuario ingresando un correo con formato inválido
        WebElement modalEdicion = abrirModalEditarUsuario(emailOriginal);
        reemplazarTextoCampo(modalEdicion.findElement(By.name("email")), emailInvalido);
        modalEdicion.findElement(By.cssSelector("form button.ui.blue")).click();

        // 3. Validar la alerta de advertencia
        WebElement mensajeAdvertencia = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.yellow.warning.message")));
        String titulo = mensajeAdvertencia.findElement(By.cssSelector(".header")).getText();
        String descripcion = mensajeAdvertencia.findElement(By.tagName("p")).getText();

        assertThat(titulo).isEqualTo("Woah!");
        assertThat(descripcion).isEqualTo("Email must be valid.");

        cerrarModalActivo();

        // 4. Verificar que el correo original en la tabla no cambió
        WebElement filaOriginal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + emailOriginal + "']]")));
        List<WebElement> columnas = filaOriginal.findElements(By.tagName("td"));

        assertThat(columnas.get(1).getText()).isEqualTo(emailOriginal);
        assertThat(driver.findElements(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailInvalido + "']]"))).isEmpty();
    }

    @Test
    public void eliminarUsuarioTest() {
        String nombre = "Usuario Eliminar";
        String email = "del_" + System.currentTimeMillis() + "@test.com";
        String edad = "29";

        // 1. Crear un usuario con correo válido
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario(nombre, email, edad, "Male");

        WebElement mensajeCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        assertThat(mensajeCreacion.findElement(By.tagName("p")).getText()).isEqualTo("Successfully added!");
        emailsCreados.add(email);

        cerrarModalActivo();

        // 2. Localizar al usuario en la tabla y hacer clic en el botón Delete (columna Actions)
        WebElement filaUsuario = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]")));
        filaUsuario.findElement(By.xpath(".//button[normalize-space()='Delete']")).click();

        // 3. Confirmar la eliminación en el modal haciendo clic en el botón rojo Yes
        WebElement modalConfirmacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.modal.active")));
        assertThat(modalConfirmacion.findElement(By.cssSelector(".header")).getText()).isEqualTo("Delete User");
        assertThat(modalConfirmacion.findElement(By.cssSelector(".content")).getText()).contains(nombre);

        WebElement botonConfirmarRojo = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(".ui.modal.active .actions button.ui.red")));
        assertThat(botonConfirmarRojo.getText()).isEqualTo("Yes");
        botonConfirmarRojo.click();

        // 4. Esperar a que desaparezca el usuario de la tabla y validar que fue eliminado
        wait.until(ExpectedConditions.invisibilityOf(filaUsuario));

        List<WebElement> filasRestantes = driver.findElements(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]"));
        assertThat(filasRestantes).isEmpty();
    }

    @Test
    public void buscarUsuarioEnTablaTest() {
        String nombre = "Ana Busqueda";
        String email = "search_" + System.currentTimeMillis() + "@test.com";
        String edad = "24";

        // 1. Crear un usuario con correo válido
        abrirModalAgregarUsuario();
        llenarYEnviarFormularioUsuario(nombre, email, edad, "Female");

        WebElement mensajeCreacion = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui.modal.active .ui.green.success.message")));
        assertThat(mensajeCreacion.findElement(By.tagName("p")).getText()).isEqualTo("Successfully added!");
        emailsCreados.add(email);

        cerrarModalActivo();

        // 2. Localizar al usuario en la tabla por su correo electrónico
        WebElement filaEncontrada = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]")));

        // 3. Validar que nombre, email y edad coincidan con los datos registrados
        List<WebElement> columnas = filaEncontrada.findElements(By.tagName("td"));

        assertThat(columnas.get(0).getText()).isEqualTo(nombre);
        assertThat(columnas.get(1).getText()).isEqualTo(email);
        assertThat(columnas.get(2).getText()).isEqualTo(edad);
        assertThat(columnas.get(3).getText()).isEqualTo("f");
    }

    // =========================================================================
    // Métodos auxiliares
    // =========================================================================

    private void abrirModalAgregarUsuario() {
        WebElement botonAgregar = wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//button[normalize-space()='Add New']")));
        botonAgregar.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.modal.active")));
    }

    private WebElement abrirModalEditarUsuario(String emailUsuario) {
        WebElement fila = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//table//tbody//tr[td[normalize-space()='" + emailUsuario + "']]")));
        fila.findElement(By.xpath(".//button[normalize-space()='Edit']")).click();

        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.modal.active")));
        // Esperar a que los datos del usuario carguen en el formulario antes de editar
        wait.until(ExpectedConditions.attributeToBe(
                By.cssSelector(".ui.modal.active input[name='email']"), "value", emailUsuario));
        return modal;
    }

    private void reemplazarTextoCampo(WebElement campo, String nuevoValor) {
        campo.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        campo.sendKeys(nuevoValor);
    }

    private void llenarYEnviarFormularioUsuario(String nombre, String email, String edad, String genero) {
        WebElement modal = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".ui.modal.active")));

        modal.findElement(By.name("name")).sendKeys(nombre);
        modal.findElement(By.name("email")).sendKeys(email);
        modal.findElement(By.name("age")).sendKeys(edad);

        WebElement dropdownGenero = modal.findElement(By.cssSelector("div.ui.selection.dropdown"));
        dropdownGenero.click();

        WebElement opcionGenero = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'ui') and contains(@class,'modal') and contains(@class,'active')]"
                                + "//div[@role='option']//span[normalize-space()='" + genero + "']")));
        opcionGenero.click();

        modal.findElement(By.cssSelector("form button.ui.green")).click();
    }

    private void cerrarModalActivo() {
        List<WebElement> modales = driver.findElements(By.cssSelector(".ui.modal.active"));
        if (!modales.isEmpty()) {
            WebElement modal = modales.get(0);
            modal.findElement(By.cssSelector("i.close.icon")).click();
            wait.until(ExpectedConditions.invisibilityOf(modal));
        }
    }

    private void eliminarUsuarioPorEmailSiExiste(String email) {
        cerrarModalActivo();
        List<WebElement> filas = driver.findElements(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + email + "']]"));
        if (!filas.isEmpty()) {
            WebElement fila = filas.get(0);
            fila.findElement(By.xpath(".//button[normalize-space()='Delete']")).click();
            WebElement botonConfirmar = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".ui.modal.active .actions button.ui.red")));
            botonConfirmar.click();
            wait.until(ExpectedConditions.invisibilityOf(fila));
        }
    }
}
