/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.shape;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Shape patches of 1.20.6's own classes: what a 1.21 mod's mixin aims at that a mixin can't add (Mixin refuses a mixin's
 * non-private static method). Declared once (shape-patches.tsv); applied by the converter to the bottom classes it
 * checks mixins against, and at run time before any mixin applies (ShapePlugin). Kinds:
 * <ul>
 * <li>{@code add-static owner name desc template}: the class gets the template's static method (1.21's public static
 * EnchantmentHelper.getRandomItemWith of a DataComponentType), its references to the template made the class's own;
 * the template is an adapters class marked {@link AddedTo}.</li>
 * <li>{@code delegate-static owner name desc target}: the class's own static method calls the target class's static
 * method of the same name and descriptor in its place (1.20.6's WeatheringCopper.getNext asks NeoForge 21's
 * DataMapHooks, as 21's does).</li>
 * </ul>
 * Uses ASM alone (the converter loads it from the adapters' jar).
 */
public final class ShapePatches {
    public static final String RESOURCE = "/shape-patches.tsv";

    public record Patch(String kind, String owner, String name, String desc, String source) {
    }

    private static List<Patch> loaded;

    private ShapePatches() {
    }

    public static synchronized List<Patch> load() {
        if (loaded == null) {
            try (InputStream in = ShapePatches.class.getResourceAsStream(RESOURCE)) {
                loaded = in == null ? List.of() : parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
        return loaded;
    }

    public static List<Patch> parse(String text) {
        List<Patch> patches = new ArrayList<>();
        for (String line : text.split("\r?\n")) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] c = line.split("\t");
            if (c.length != 5 || !c[0].equals("add-static") && !c[0].equals("delegate-static")) {
                throw new IllegalArgumentException("bad shape patch: " + line);
            }
            patches.add(new Patch(c[0], c[1], c[2], c[3], c[4]));
        }
        return List.copyOf(patches);
    }

    /** Applies the patches for the class (internal name); returns what was done, or a reason one couldn't be. */
    public static List<String> apply(ClassNode node, List<Patch> patches) {
        List<String> report = new ArrayList<>();
        for (Patch p : patches) {
            if (p.owner.equals(node.name)) {
                report.add(p.kind.equals("delegate-static") ? delegateStatic(node, p) : addStatic(node, p));
            }
        }
        return report;
    }

    private static MethodNode template(Patch p) {
        try (InputStream in = ShapePatches.class.getResourceAsStream("/" + p.source + ".class")) {
            if (in == null) {
                return null;
            }
            ClassNode t = new ClassNode();
            new ClassReader(in.readAllBytes()).accept(t, 0);
            return t.methods.stream().filter(m -> m.name.equals(p.name) && m.desc.equals(p.desc) && (m.access & Opcodes.ACC_STATIC) != 0)
                    .findFirst().orElse(null);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String addStatic(ClassNode node, Patch p) {
        if (node.methods.stream().anyMatch(m -> m.name.equals(p.name) && m.desc.equals(p.desc))) {
            return p.owner + " declares " + p.name + p.desc + " already";
        }
        MethodNode m = template(p);
        if (m == null) {
            return "no static " + p.name + p.desc + " in " + p.source;
        }
        // the template's own references (its other static helpers, none expected) are the class's (an interface's
        // static methods are called as an interface's)
        boolean itf = (node.access & Opcodes.ACC_INTERFACE) != 0;
        for (AbstractInsnNode insn : m.instructions) {
            if (insn instanceof MethodInsnNode call && call.owner.equals(p.source)) {
                call.owner = p.owner;
                call.itf = itf;
            } else if (insn instanceof FieldInsnNode field && field.owner.equals(p.source)) {
                field.owner = p.owner;
            } else if (insn instanceof InvokeDynamicInsnNode indy) {
                for (Object a : indy.bsmArgs) {
                    if (a instanceof Handle h && h.getOwner().equals(p.source)) {
                        return "the template " + p.source + "." + p.name + " has a lambda of its own (not copied)";
                    }
                }
            }
        }
        m.invisibleAnnotations = null;
        m.visibleAnnotations = null;
        node.methods.add(m);
        return null;
    }

    private static String delegateStatic(ClassNode node, Patch p) {
        MethodNode m = node.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc) && (x.access & Opcodes.ACC_STATIC) != 0)
                .findFirst().orElse(null);
        if (m == null) {
            return p.owner + " has no static " + p.name + p.desc;
        }
        for (AbstractInsnNode insn : m.instructions) {
            if (insn instanceof MethodInsnNode call && call.owner.equals(p.source) && call.name.equals(p.name)) {
                // done already (another pre-apply of the same class)
                return null;
            }
        }
        m.instructions.clear();
        m.tryCatchBlocks.clear();
        if (m.localVariables != null) {
            m.localVariables.clear();
        }
        int slot = 0, size = 0;
        for (org.objectweb.asm.Type arg : org.objectweb.asm.Type.getArgumentTypes(p.desc)) {
            m.instructions.add(new org.objectweb.asm.tree.VarInsnNode(arg.getOpcode(Opcodes.ILOAD), slot));
            slot += arg.getSize();
            size += arg.getSize();
        }
        m.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, p.source, p.name, p.desc, false));
        org.objectweb.asm.Type result = org.objectweb.asm.Type.getReturnType(p.desc);
        m.instructions.add(new org.objectweb.asm.tree.InsnNode(result.getOpcode(Opcodes.IRETURN)));
        m.maxStack = Math.max(size, result.getSize());
        m.maxLocals = Math.max(m.maxLocals, slot);
        return null;
    }

    /**
     * The converter's check, on the bottom classes: the class exists and hasn't the method yet; the template has it,
     * static. Null when it holds, else why not.
     */
    public static String verify(Patch p, Function<String, ClassNode> bottom) {
        ClassNode owner = bottom.apply(p.owner);
        if (owner == null) {
            return "no " + p.owner + " in the bottom game";
        }
        boolean has = owner.methods.stream().anyMatch(m -> m.name.equals(p.name) && m.desc.equals(p.desc));
        if (p.kind.equals("delegate-static")) {
            return !has ? p.owner + " has no " + p.name + p.desc + " to delegate"
                    : template(p) == null ? "no static " + p.name + p.desc + " in the target " + p.source : null;
        }
        if (has) {
            return p.owner + " has " + p.name + p.desc + " already";
        }
        return template(p) == null ? "no static " + p.name + p.desc + " in the template " + p.source : null;
    }
}
