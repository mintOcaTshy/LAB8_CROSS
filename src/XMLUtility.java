import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class XMLUtility {

    public static Document createDOM(List<Conferee> conferees) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();
        doc.setXmlStandalone(true);

        Element root = doc.createElement("RegisteredConferees");
        doc.appendChild(root);

        for (Conferee conferee : conferees) {
            Element confereeElem = doc.createElement("Conferee");

            Field[] fields = conferee.getClass().getDeclaredFields();
            for (Field field : fields) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;

                field.setAccessible(true);
                Element fieldElem = doc.createElement(field.getName());
                Object value = field.get(conferee);
                fieldElem.setTextContent(value != null ? value.toString() : "");
                confereeElem.appendChild(fieldElem);
            }
            root.appendChild(confereeElem);
        }
        return doc;
    }

    public static String documentToString(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "Windows-1251");

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));
        return writer.toString();
    }

    public static void saveToFile(List<Conferee> conferees, File file) throws Exception {
        Document doc = createDOM(conferees);
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer transformer = tf.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "Windows-1251");

        try (FileOutputStream fos = new FileOutputStream(file)) {
            transformer.transform(new DOMSource(doc), new StreamResult(fos));
        }
    }

    public static List<Conferee> loadFromFile(File file) throws Exception {
        List<Conferee> list = new ArrayList<>();
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);

        NodeList nodeList = doc.getElementsByTagName("Conferee");
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) node;
                Conferee c = new Conferee();
                c.setName(getTagValue("name", elem));
                c.setFamilyName(getTagValue("familyName", elem));
                c.setPlaceOfWork(getTagValue("placeOfWork", elem));
                c.setReportTitle(getTagValue("reportTitle", elem));
                c.setEmail(getTagValue("email", elem));
                list.add(c);
            }
        }
        return list;
    }

    private static String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag);
        if (nodeList != null && nodeList.getLength() > 0) {
            Node node = nodeList.item(0);
            return node.getTextContent();
        }
        return "";
    }
}