package com.deardaughtercafe;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FxmlValidationTest {

    private static final String[] FXML_FILES = {
            "/com/deardaughtercafe/fxml/Login.fxml",
            "/com/deardaughtercafe/fxml/MainLayout.fxml",
            "/com/deardaughtercafe/fxml/Dashboard.fxml",
            "/com/deardaughtercafe/fxml/POS.fxml",
            "/com/deardaughtercafe/fxml/ProductManagement.fxml",
            "/com/deardaughtercafe/fxml/Inventory.fxml",
            "/com/deardaughtercafe/fxml/StockIn.fxml",
            "/com/deardaughtercafe/fxml/TransactionHistory.fxml",
            "/com/deardaughtercafe/fxml/SalesReport.fxml",
            "/com/deardaughtercafe/fxml/InventoryReport.fxml",
            "/com/deardaughtercafe/fxml/UserManagement.fxml",
            "/com/deardaughtercafe/fxml/ReceiptDialog.fxml"
    };

    @Test
    public void testAllFxmlFilesExistAndParse() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();

        for (String path : FXML_FILES) {
            try (InputStream in = getClass().getResourceAsStream(path)) {
                assertNotNull(in, "FXML file missing from resources: " + path);
                Document doc = builder.parse(in);
                assertNotNull(doc, "Failed to parse FXML DOM: " + path);

                Element root = doc.getDocumentElement();
                String controllerClass = root.getAttributeNS("http://javafx.com/fxml", "controller");
                if (controllerClass.isEmpty()) {
                    controllerClass = root.getAttribute("fx:controller");
                }

                assertNotNull(controllerClass, "Missing fx:controller in " + path);
                assertTrue(!controllerClass.isBlank(), "Empty fx:controller in " + path);

                // Check that controller class exists
                Class<?> clazz = Class.forName(controllerClass);
                assertNotNull(clazz, "Controller class could not be loaded: " + controllerClass);

                // Collect all fx:id and onAction in this FXML and verify they exist on controller
                List<String> fxIds = new ArrayList<>();
                List<String> actionHandlers = new ArrayList<>();
                findFxIdsAndActions(root, fxIds, actionHandlers);

                for (String fxId : fxIds) {
                    boolean foundField = hasFieldInHierarchy(clazz, fxId);
                    assertTrue(foundField, "Field @" + fxId + " declared in " + path + " not found in " + clazz.getName());
                }

                for (String action : actionHandlers) {
                    boolean foundMethod = hasMethodInHierarchy(clazz, action);
                    assertTrue(foundMethod, "Method @" + action + " declared in " + path + " not found in " + clazz.getName());
                }
            }
        }
    }

    private void findFxIdsAndActions(Node node, List<String> fxIds, List<String> actions) {
        if (node.getNodeType() == Node.ELEMENT_NODE) {
            Element el = (Element) node;

            String fxId = el.getAttributeNS("http://javafx.com/fxml", "id");
            if (fxId.isEmpty()) {
                fxId = el.getAttribute("fx:id");
            }
            if (!fxId.isEmpty() && !fxIds.contains(fxId)) {
                fxIds.add(fxId);
            }

            // check onAction
            String onAction = el.getAttribute("onAction");
            if (!onAction.isEmpty() && onAction.startsWith("#")) {
                String methodName = onAction.substring(1);
                if (!actions.contains(methodName)) {
                    actions.add(methodName);
                }
            }
        }

        NodeList children = node.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            findFxIdsAndActions(children.item(i), fxIds, actions);
        }
    }

    private boolean hasFieldInHierarchy(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                Field f = current.getDeclaredField(fieldName);
                if (f != null) return true;
            } catch (NoSuchFieldException ignored) {
            }
            current = current.getSuperclass();
        }
        return false;
    }

    private boolean hasMethodInHierarchy(Class<?> clazz, String methodName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Method m : current.getDeclaredMethods()) {
                if (m.getName().equals(methodName)) {
                    return true;
                }
            }
            current = current.getSuperclass();
        }
        return false;
    }
}
