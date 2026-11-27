package com.eap.management.process;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/** pom.xml から VS Code / Maven のプロジェクト名候補を読む。 */
public final class PomProjectName {
    private PomProjectName() {
    }

    public static Optional<String> read(Path projectDir) {
        if (projectDir == null) {
            return Optional.empty();
        }
        Path pom = projectDir.resolve("pom.xml");
        if (!Files.isRegularFile(pom)) {
            return Optional.empty();
        }
        try (InputStream in = Files.newInputStream(pom)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(false);
            factory.setExpandEntityReferences(false);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document document = factory.newDocumentBuilder().parse(in);
            Element root = document.getDocumentElement();
            if (root == null) {
                return Optional.empty();
            }
            String artifactId = directChildText(root, "artifactId");
            if (artifactId != null && !artifactId.isBlank()) {
                return Optional.of(artifactId.trim());
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    static String directChildText(Element parent, String tag) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && tag.equals(node.getNodeName())) {
                String text = node.getTextContent();
                return text == null ? "" : text.trim();
            }
        }
        return null;
    }
}
