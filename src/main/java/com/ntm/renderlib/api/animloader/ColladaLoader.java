package com.ntm.renderlib.api.animloader;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.apache.commons.lang3.ArrayUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ColladaLoader {

    // 1.20.4 存网格数据的数据结构
    public static class MeshData {
        public float[] positions;
        public float[] normals;
        public float[] texCoords;
        public int[] indices;
    }

    public static AnimatedModel load(ResourceLocation file, boolean flipV) {
        try {
            Optional<Resource> optionalResource = net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(file);
            if (optionalResource.isEmpty()) return null;

            try (InputStream stream = optionalResource.get().open()) {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream);
                return parse(doc.getDocumentElement(), flipV);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("FAILED TO LOAD MODEL: " + file);
            return null;
        }
    }

    private static AnimatedModel parse(Element root, boolean flipV) {
        Element scene = getFirstElement((Element) root.getElementsByTagName("library_visual_scenes").item(0));

        AnimatedModel structure = new AnimatedModel() {
            @Override
            public void render(net.minecraft.client.renderer.MultiBufferSource buffer, com.mojang.blaze3d.vertex.PoseStack poseStack, int light, int overlay) {
                for (AnimatedModel m : this.children) m.render(buffer, poseStack, light, overlay);
            }
        };

        for (Element node : getChildElements(scene)) {
            if (node.getElementsByTagName("instance_geometry").getLength() > 0) {
                structure.children.add(parseStructure(node));
            }
        }

        Map<String, MeshData> geometry = parseGeometry((Element) root.getElementsByTagName("library_geometries").item(0), flipV);
        addGeometry(structure, geometry);
        setAnimationController(structure, new AnimationController());
        return structure;
    }

    private static void setAnimationController(AnimatedModel model, AnimationController control) {
        model.controller = control;
        for (AnimatedModel m : model.children) setAnimationController(m, control);
    }

    private static Element getFirstElement(Node root) {
        NodeList nodes = root.getChildNodes();
        for (int i = 0; i < nodes.getLength(); ++i) {
            if (nodes.item(i).getNodeType() == 1) return (Element) nodes.item(i);
        }
        return null;
    }

    private static List<Element> getElementsByName(Element e, String name) {
        List<Element> elements = new ArrayList<>();
        NodeList n = e.getChildNodes();
        for (int i = 0; i < n.getLength(); ++i) {
            if (n.item(i).getNodeType() == 1 && n.item(i).getNodeName().equals(name)) {
                elements.add((Element) n.item(i));
            }
        }
        return elements;
    }

    private static List<Element> getChildElements(Element e) {
        List<Element> elements = new ArrayList<>();
        if (e == null) return elements;
        NodeList n = e.getChildNodes();
        for (int i = 0; i < n.getLength(); ++i) {
            if (n.item(i).getNodeType() == 1) elements.add((Element) n.item(i));
        }
        return elements;
    }

    private static AnimatedModel parseStructure(Element root) {
        AnimatedModel model = new AnimatedModel();
        model.name = root.getAttribute("name");
        NodeList children = root.getChildNodes();
        for (int i = 0; i < children.getLength(); ++i) {
            if (children.item(i).getNodeType() != 1) continue;
            Element ele = (Element) children.item(i);
            if ("transform".equals(ele.getAttribute("sid"))) {
                model.transform = flipMatrix(parseFloatArray(ele.getTextContent()));
                model.hasTransform = true;
                continue;
            }
            if ("instance_geometry".equals(ele.getTagName())) {
                model.geo_name = ele.getAttribute("url").substring(1);
                continue;
            }
            if (ele.getElementsByTagName("instance_geometry").getLength() > 0) {
                AnimatedModel childModel = parseStructure(ele);
                childModel.parent = model;
                model.children.add(childModel);
            }
        }
        return model;
    }

    private static Map<String, MeshData> parseGeometry(Element root, boolean flipV) {
        Map<String, MeshData> allGeometry = new HashMap<>();
        for (Element e : getElementsByName(root, "geometry")) {
            String name = e.getAttribute("id");
            Element mesh = getElementsByName(e, "mesh").get(0);

            float[] tempPos = new float[0];
            float[] tempNormals = new float[0];
            float[] tempTexCoords = new float[0];
            int[] tempIndices = new int[0];

            for (Element section : getChildElements(mesh)) {
                String id = section.getAttribute("id");
                if (id.endsWith("mesh-positions")) {
                    tempPos = parseFloatArray(section.getElementsByTagName("float_array").item(0).getTextContent());
                } else if (id.endsWith("mesh-normals")) {
                    tempNormals = parseFloatArray(section.getElementsByTagName("float_array").item(0).getTextContent());
                } else if (id.endsWith("mesh-map-0")) {
                    tempTexCoords = parseFloatArray(section.getElementsByTagName("float_array").item(0).getTextContent());
                } else if (section.getNodeName().equals("triangles") || section.getNodeName().equals("polylist")) {
                    tempIndices = parseIntArray(section.getElementsByTagName("p").item(0).getTextContent());
                }
            }

            // 【核心大招】：解包几何体，彻底消灭拉丝！
            // 我们重新生成一组完全独立的顶点，不再共享任何索引
            MeshData finalData = new MeshData();
            List<Float> outPos = new ArrayList<>();
            List<Float> outNormals = new ArrayList<>();
            List<Float> outUVs = new ArrayList<>();
            List<Integer> outIndices = new ArrayList<>();
            int vertexCount = 0;

            // 假设数据是 顶点/法线/UV 交错的格式（每 3 个数字代表一个顶点的属性）
            for (int i = 0; i < tempIndices.length; i += 3) {
                int vIdx = tempIndices[i] * 3;
                int nIdx = tempIndices[i + 1] * 3;
                int tIdx = tempIndices[i + 2] * 2;

                // 提取顶点
                outPos.add(tempPos[vIdx]);
                outPos.add(tempPos[vIdx + 1]);
                outPos.add(tempPos[vIdx + 2]);

                // 提取法线
                if (nIdx + 2 < tempNormals.length) {
                    outNormals.add(tempNormals[nIdx]);
                    outNormals.add(tempNormals[nIdx + 1]);
                    outNormals.add(tempNormals[nIdx + 2]);
                } else {
                    outNormals.add(0f); outNormals.add(1f); outNormals.add(0f);
                }

                // 提取 UV
                if (tIdx + 1 < tempTexCoords.length) {
                    outUVs.add(tempTexCoords[tIdx]);
                    outUVs.add(flipV ? 1.0f - tempTexCoords[tIdx + 1] : tempTexCoords[tIdx + 1]);
                } else {
                    outUVs.add(0f); outUVs.add(0f);
                }

                // 新的独立索引
                outIndices.add(vertexCount++);
            }

            // 转回 float 数组
            finalData.positions = new float[outPos.size()];
            for (int i = 0; i < outPos.size(); i++) finalData.positions[i] = outPos.get(i);

            finalData.normals = new float[outNormals.size()];
            for (int i = 0; i < outNormals.size(); i++) finalData.normals[i] = outNormals.get(i);

            finalData.texCoords = new float[outUVs.size()];
            for (int i = 0; i < outUVs.size(); i++) finalData.texCoords[i] = outUVs.get(i);

            finalData.indices = new int[outIndices.size()];
            for (int i = 0; i < outIndices.size(); i++) finalData.indices[i] = outIndices.get(i);

            allGeometry.put(name, finalData);
        }
        return allGeometry;
    }

    private static void addGeometry(AnimatedModel m, Map<String, MeshData> geometry) {
        if (!"".equals(m.geo_name) && geometry.containsKey(m.geo_name)) {
            m.meshData = geometry.get(m.geo_name);
        } else {
            m.hasGeometry = false;
        }
        for (AnimatedModel child : m.children) addGeometry(child, geometry);
    }

    private static float[] parseFloatArray(String s) {
        if (s == null || s.isEmpty()) return new float[0];
        String[] numbers = s.trim().split("\\s+");
        float[] arr = new float[numbers.length];
        for (int i = 0; i < numbers.length; ++i) arr[i] = Float.parseFloat(numbers[i]);
        return arr;
    }

    private static int[] parseIntArray(String s) {
        if (s == null || s.isEmpty()) return new int[0];
        String[] numbers = s.trim().split("\\s+");
        int[] arr = new int[numbers.length];
        for (int i = 0; i < numbers.length; ++i) arr[i] = Integer.parseInt(numbers[i]);
        return arr;
    }

    private static float[] flipMatrix(float[] f) {
        return new float[]{f[0], f[4], f[8], f[12], f[1], f[5], f[9], f[13], f[2], f[6], f[10], f[14], f[3], f[7], f[11], f[15]};
    }

    // ================= 动画解析部分（保持原样） =================
    public static Animation loadAnim(ResourceLocation file, int length) {
        try {
            Optional<Resource> optionalResource = net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(file);
            if (optionalResource.isEmpty()) return null;
            try (InputStream stream = optionalResource.get().open()) {
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stream);
                return parseAnim(doc.getDocumentElement(), length);
            }
        } catch (Exception e) {
            return null;
        }
    }

    private static Animation parseAnim(Element root, int length) {
        NodeList animNodes = root.getElementsByTagName("library_animations");
        if (animNodes.getLength() == 0) return null;
        Element anim_section = (Element) animNodes.item(0);

        Animation anim = new Animation();
        anim.length = length;
        for (Element e : getChildElements(anim_section)) {
            if (!"animation".equals(e.getNodeName())) continue;
            String name = e.getAttribute("name");
            Transform[] t = null;
            for (Element e2 : getChildElements(e)) {
                if (e2.getAttribute("id").endsWith("transform")) {
                    t = parseTransforms(e2);
                } else if (e2.getAttribute("id").endsWith("hide_viewport")) {
                    setViewportHiddenKeyframes(t, e2);
                }
            }
            if (t != null) {
                anim.objectTransforms.put(name, t);
                anim.numKeyFrames = t.length;
            }
        }
        return anim;
    }

    private static Transform[] parseTransforms(Element root) {
        String output = getOutputLocation(root);
        for (Element e : getChildElements(root)) {
            if (e.getAttribute("id").equals(output)) {
                return parseTransformsFromText(e.getElementsByTagName("float_array").item(0).getTextContent());
            }
        }
        return new Transform[0];
    }

    private static void setViewportHiddenKeyframes(Transform[] t, Element root) {
        String output = getOutputLocation(root);
        for (Element e : getChildElements(root)) {
            if (e.getAttribute("id").equals(output)) {
                int[] hiddenFrames = parseIntArray(e.getElementsByTagName("float_array").item(0).getTextContent());
                for (int i = 0; i < hiddenFrames.length; ++i) if (t.length > i) t[i].hidden = hiddenFrames[i] > 0;
            }
        }
    }

    private static String getOutputLocation(Element root) {
        Element sampler = (Element) root.getElementsByTagName("sampler").item(0);
        if (sampler == null) return null;
        for (Element e : getChildElements(sampler)) {
            if ("OUTPUT".equals(e.getAttribute("semantic"))) return e.getAttribute("source").substring(1);
        }
        return null;
    }

    private static Transform[] parseTransformsFromText(String data) {
        float[] floats = parseFloatArray(data);
        Transform[] transforms = new Transform[floats.length / 16];
        for (int i = 0; i < transforms.length; ++i) {
            float[] rawTransform = new float[16];
            System.arraycopy(floats, i * 16, rawTransform, 0, 16);
            transforms[i] = new Transform(rawTransform);
        }
        return transforms;
    }
}