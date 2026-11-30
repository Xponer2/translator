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
 * <li>{@code replace-call owner name desc calls}: in the class's method, the first call "old" of {@code old|new|new..}
 * (each "owner.name(desc)", the new ones with their opcode first: "INVOKESTATIC owner.name(desc)"; or a stack step:
 * POP, DUP, ALOAD n) becomes the new calls
 * (1.21's view rotation of a quaternion, Matrix4f.rotation, where 1.20.6 rotates the matrix by angles: iris's point).</li>
 * <li>{@code delegate-static owner name desc target}: the class's own static method calls the target class's static
 * method of the same name and descriptor in its place (1.20.6's WeatheringCopper.getNext asks NeoForge 21's
 * DataMapHooks, as 21's does).</li>
 * <li>{@code inline-call owner name desc template}: in the class's method, each static call of a name and descriptor
 * the template class has a static method of (a virtual call's receiver its first parameter) becomes that method's
 * body, inlined (1.21's Player.attack calls
 * EnchantmentHelper.doPostAttackEffects where 1.20.6's calls doPostHurtEffects and doPostDamageEffects: a mod's
 * injection point at that call is in the method itself). The template's frames are dropped (Mixin computes them).</li>
 * <li>{@code add-field owner name desc -}: the class gets a public static field of that name and type, never set (a
 * 1.21 mod's FIELD point names it: 1.21's VertexFormatElement.POSITION; the converted mods read 1.21's constants
 * through the adapters, never this field).</li>
 * <li>{@code read-field owner name desc field}: the class's method reads the static field ("owner.name:desc") and drops
 * the value first thing (a 1.21 mod's FIELD point there: iris's at VertexFormatElement.POSITION in BufferBuilder's
 * begin, 1.21's constructor; the field one an add-field patch gives).</li>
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
            if (c.length != 5 || !c[0].equals("add-static") && !c[0].equals("delegate-static") && !c[0].equals("inline-call")
                    && !c[0].equals("replace-call") && !c[0].equals("add-field") && !c[0].equals("read-field")
                    && !c[0].equals("replace-body")) {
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
                report.add(p.kind.equals("delegate-static") ? delegateStatic(node, p) : p.kind.equals("inline-call") ? inlineCalls(node, p)
                        : p.kind.equals("replace-call") ? replaceCall(node, p) : p.kind.equals("add-field") ? addField(node, p)
                        : p.kind.equals("read-field") ? readField(node, p) : p.kind.equals("replace-body") ? replaceBody(node, p)
                        : addStatic(node, p));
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

    /** a call as "owner.name(desc)" */
    private static String[] call(String text) {
        int dot = text.lastIndexOf('.', text.indexOf('('));
        return new String[] {text.substring(0, dot), text.substring(dot + 1, text.indexOf('(')), text.substring(text.indexOf('('))};
    }

    private static String addField(ClassNode node, Patch p) {
        if (node.fields.stream().anyMatch(f -> f.name.equals(p.name))) {
            return p.owner + " has a field " + p.name + " already";
        }
        // ("instance": a field of each object, a mod's accessor's; else a static one)
        int access = p.source.equals("instance") ? Opcodes.ACC_PUBLIC : Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC;
        node.fields.add(new org.objectweb.asm.tree.FieldNode(access, p.name, p.desc, null, null));
        return null;
    }

    /** a field as "owner.name:desc" */
    private static String[] field(String text) {
        int colon = text.indexOf(':');
        int dot = text.lastIndexOf('.', colon);
        if (colon < 0 || dot < 0) {
            return null;
        }
        return new String[] {text.substring(0, dot), text.substring(dot + 1, colon), text.substring(colon + 1)};
    }

    private static String readField(ClassNode node, Patch p) {
        String[] f = field(p.source);
        if (f == null) {
            return "bad field " + p.source;
        }
        MethodNode m = node.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().orElse(null);
        if (m == null) {
            return p.owner + " has no " + p.name + p.desc + " to edit";
        }
        org.objectweb.asm.tree.InsnList read = new org.objectweb.asm.tree.InsnList();
        read.add(new FieldInsnNode(Opcodes.GETSTATIC, f[0], f[1], f[2]));
        read.add(new org.objectweb.asm.tree.InsnNode(f[2].equals("J") || f[2].equals("D") ? Opcodes.POP2 : Opcodes.POP));
        m.instructions.insert(read);
        m.maxStack = Math.max(m.maxStack, 2);
        return null;
    }

    private static String replaceCall(ClassNode node, Patch p) {
        MethodNode m = node.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().orElse(null);
        if (m == null) {
            return p.owner + " has no " + p.name + p.desc;
        }
        String[] parts = p.source.split("\\|");
        String[] old = call(parts[0]);
        MethodInsnNode found = null;
        for (AbstractInsnNode insn : m.instructions) {
            if (insn instanceof MethodInsnNode c && c.owner.equals(old[0]) && c.name.equals(old[1]) && c.desc.equals(old[2])) {
                found = c;
                break;
            }
        }
        if (found == null) {
            // done already (another pre-apply of the same class: its last call is there), or the method has no such call
            String last = parts[parts.length - 1];
            String[] lastCall = last.indexOf('(') < 0 ? null : call(last.substring(last.indexOf(' ') + 1));
            for (AbstractInsnNode insn : m.instructions) {
                if (lastCall != null && insn instanceof MethodInsnNode c && c.owner.equals(lastCall[0]) && c.name.equals(lastCall[1])
                        && c.desc.equals(lastCall[2])) {
                    return null;
                }
            }
            return p.owner + "." + p.name + " has no call " + parts[0];
        }
        org.objectweb.asm.tree.InsnList calls = new org.objectweb.asm.tree.InsnList();
        for (int i = 1; i < parts.length; i++) {
            // (a stack step: POP, DUP, ALOAD n)
            if (parts[i].equals("POP")) {
                calls.add(new org.objectweb.asm.tree.InsnNode(Opcodes.POP));
                continue;
            }
            if (parts[i].equals("DUP")) {
                calls.add(new org.objectweb.asm.tree.InsnNode(Opcodes.DUP));
                continue;
            }
            if (parts[i].startsWith("ALOAD ")) {
                calls.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, Integer.parseInt(parts[i].substring(6))));
                continue;
            }
            String op = parts[i].substring(0, parts[i].indexOf(' '));
            String[] c = call(parts[i].substring(parts[i].indexOf(' ') + 1));
            int opcode = switch (op) {
                case "INVOKESTATIC" -> Opcodes.INVOKESTATIC;
                case "INVOKEVIRTUAL" -> Opcodes.INVOKEVIRTUAL;
                case "INVOKEINTERFACE" -> Opcodes.INVOKEINTERFACE;
                default -> throw new IllegalArgumentException("bad call " + parts[i]);
            };
            calls.add(new MethodInsnNode(opcode, c[0], c[1], c[2], opcode == Opcodes.INVOKEINTERFACE));
        }
        m.instructions.insert(found, calls);
        m.instructions.remove(found);
        m.maxStack += 6;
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

    /** the template class's static methods (an inline-call patch's bodies), or null when it isn't there */
    private static List<MethodNode> bodies(Patch p) {
        try (InputStream in = ShapePatches.class.getResourceAsStream("/" + p.source + ".class")) {
            if (in == null) {
                return null;
            }
            ClassNode t = new ClassNode();
            new ClassReader(in.readAllBytes()).accept(t, 0);
            List<MethodNode> out = new ArrayList<>();
            for (MethodNode m : t.methods) {
                if ((m.access & Opcodes.ACC_STATIC) != 0 && (m.access & Opcodes.ACC_SYNTHETIC) == 0 && !m.name.startsWith("<")) {
                    out.add(m);
                }
            }
            return out;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<MethodInsnNode> callsOf(MethodNode m, MethodNode body) {
        List<MethodInsnNode> calls = new ArrayList<>();
        for (AbstractInsnNode insn : m.instructions) {
            // (a static call of the body's descriptor, or a virtual one whose receiver is the body's first parameter)
            if (insn instanceof MethodInsnNode call && call.name.equals(body.name) && !call.owner.startsWith("ladder/")
                    && (call.getOpcode() == Opcodes.INVOKESTATIC ? call.desc.equals(body.desc)
                            : call.getOpcode() != Opcodes.INVOKESPECIAL && ("(L" + call.owner + ";" + call.desc.substring(1)).equals(body.desc))) {
                calls.add(call);
            }
        }
        return calls;
    }

    /** the template of a replace-body patch: the static method of the name taking the object first (an instance method's) */
    private static MethodNode bodyTemplate(ClassNode owner, Patch p, MethodNode m) {
        String desc = (m.access & Opcodes.ACC_STATIC) != 0 ? m.desc : "(L" + owner.name + ";" + m.desc.substring(1);
        Patch t = new Patch(p.kind, p.owner, p.name, desc, p.source);
        return template(t);
    }

    /**
     * A method whose code becomes the template's (a static method of the name, the object its first parameter: the
     * slots line up), with its locals' table: a mod's injector finds 1.21's locals in it (their types and order), as
     * in 1.21's method.
     */
    private static String replaceBody(ClassNode node, Patch p) {
        MethodNode m = node.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().orElse(null);
        if (m == null) {
            return p.owner + " has no " + p.name + p.desc;
        }
        MethodNode body = bodyTemplate(node, p, m);
        if (body == null) {
            return "no template " + p.name + " of " + p.source;
        }
        java.util.Map<org.objectweb.asm.tree.LabelNode, org.objectweb.asm.tree.LabelNode> labels = new java.util.HashMap<>();
        for (AbstractInsnNode insn : body.instructions) {
            if (insn instanceof org.objectweb.asm.tree.LabelNode label) {
                labels.put(label, new org.objectweb.asm.tree.LabelNode());
            }
        }
        org.objectweb.asm.tree.InsnList code = new org.objectweb.asm.tree.InsnList();
        for (AbstractInsnNode insn : body.instructions) {
            if (!(insn instanceof org.objectweb.asm.tree.FrameNode)) {
                code.add(insn.clone(labels));
            }
        }
        m.instructions = code;
        m.tryCatchBlocks = new ArrayList<>();
        for (org.objectweb.asm.tree.TryCatchBlockNode t : body.tryCatchBlocks) {
            m.tryCatchBlocks.add(new org.objectweb.asm.tree.TryCatchBlockNode(labels.get(t.start), labels.get(t.end), labels.get(t.handler), t.type));
        }
        m.localVariables = new ArrayList<>();
        if (body.localVariables != null) {
            for (org.objectweb.asm.tree.LocalVariableNode v : body.localVariables) {
                boolean self = v.index == 0 && (m.access & Opcodes.ACC_STATIC) == 0;
                m.localVariables.add(new org.objectweb.asm.tree.LocalVariableNode(self ? "this" : v.name, self ? "L" + node.name + ";" : v.desc,
                        self ? null : v.signature, labels.get(v.start), labels.get(v.end), v.index));
            }
        }
        m.maxLocals = body.maxLocals;
        m.maxStack = body.maxStack;
        return null;
    }

    private static String inlineCalls(ClassNode node, Patch p) {
        MethodNode m = node.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().orElse(null);
        if (m == null) {
            return p.owner + " has no " + p.name + p.desc;
        }
        List<MethodNode> bodies = bodies(p);
        if (bodies == null) {
            return "no template " + p.source;
        }
        for (MethodNode body : bodies) {
            // (none left: done already, by another pre-apply of the same class)
            for (MethodInsnNode call : callsOf(m, body)) {
                int base = m.maxLocals;
                org.objectweb.asm.tree.InsnList code = new org.objectweb.asm.tree.InsnList();
                org.objectweb.asm.Type[] args = org.objectweb.asm.Type.getArgumentTypes(body.desc);
                int[] slots = new int[args.length];
                int slot = 0;
                for (int a = 0; a < args.length; a++) {
                    slots[a] = slot;
                    slot += args[a].getSize();
                }
                // the call's arguments, from the stack into the body's parameters (new locals of the method)
                for (int a = args.length - 1; a >= 0; a--) {
                    code.add(new org.objectweb.asm.tree.VarInsnNode(args[a].getOpcode(Opcodes.ISTORE), base + slots[a]));
                }
                java.util.Map<org.objectweb.asm.tree.LabelNode, org.objectweb.asm.tree.LabelNode> labels = new java.util.HashMap<>();
                for (AbstractInsnNode insn : body.instructions) {
                    if (insn instanceof org.objectweb.asm.tree.LabelNode label) {
                        labels.put(label, new org.objectweb.asm.tree.LabelNode());
                    }
                }
                org.objectweb.asm.tree.LabelNode end = new org.objectweb.asm.tree.LabelNode();
                for (AbstractInsnNode insn : body.instructions) {
                    if (insn instanceof org.objectweb.asm.tree.FrameNode || insn instanceof org.objectweb.asm.tree.LineNumberNode) {
                        continue;
                    }
                    int op = insn.getOpcode();
                    if (op >= Opcodes.IRETURN && op <= Opcodes.RETURN) {
                        // a return: its value (if any) stays on the stack where the call's result was
                        code.add(new org.objectweb.asm.tree.JumpInsnNode(Opcodes.GOTO, end));
                        continue;
                    }
                    AbstractInsnNode copy = insn.clone(labels);
                    if (copy instanceof org.objectweb.asm.tree.VarInsnNode v) {
                        v.var += base;
                    } else if (copy instanceof org.objectweb.asm.tree.IincInsnNode i) {
                        i.var += base;
                    }
                    code.add(copy);
                }
                code.add(end);
                for (org.objectweb.asm.tree.TryCatchBlockNode t : body.tryCatchBlocks) {
                    m.tryCatchBlocks.add(new org.objectweb.asm.tree.TryCatchBlockNode(labels.get(t.start), labels.get(t.end), labels.get(t.handler), t.type));
                }
                if (body.localVariables != null) {
                    // the body's locals in the method's table (their declared types: a mod's injector takes one, as in
                    // 1.21's method; without them Mixin would guess their types from the code)
                    if (m.localVariables == null) {
                        m.localVariables = new ArrayList<>();
                    }
                    for (org.objectweb.asm.tree.LocalVariableNode v : body.localVariables) {
                        org.objectweb.asm.tree.LabelNode start = labels.get(v.start), stop = labels.get(v.end);
                        if (start != null && stop != null) {
                            m.localVariables.add(new org.objectweb.asm.tree.LocalVariableNode(v.name, v.desc, v.signature, start, stop, base + v.index));
                        }
                    }
                }
                m.instructions.insert(call, code);
                m.instructions.remove(call);
                m.maxLocals = base + Math.max(body.maxLocals, slot);
                m.maxStack += body.maxStack;
            }
        }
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
        if (p.kind.equals("replace-call")) {
            return !has ? p.owner + " has no " + p.name + p.desc + " to edit" : null;
        }
        if (p.kind.equals("read-field")) {
            return !has ? p.owner + " has no " + p.name + p.desc + " to edit" : field(p.source) == null ? "bad field " + p.source : null;
        }
        if (p.kind.equals("add-field")) {
            return owner.fields.stream().anyMatch(f -> f.name.equals(p.name)) ? p.owner + " has a field " + p.name + " already" : null;
        }
        if (p.kind.equals("inline-call")) {
            if (!has) {
                return p.owner + " has no " + p.name + p.desc + " to inline into";
            }
            List<MethodNode> bodies = bodies(p);
            if (bodies == null || bodies.isEmpty()) {
                return "no static bodies in the template " + p.source;
            }
            MethodNode m = owner.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().get();
            for (MethodNode body : bodies) {
                // (a marker call another patch makes, "ladder$<name>": not in the unpatched class)
                if (callsOf(m, body).isEmpty() && !body.name.startsWith("ladder$")) {
                    return p.owner + "." + p.name + " calls no static " + body.name + body.desc + " (the template " + p.source + ")";
                }
            }
            return null;
        }
        if (p.kind.equals("replace-body")) {
            if (!has) {
                return p.owner + " has no " + p.name + p.desc + " to replace";
            }
            MethodNode m = owner.methods.stream().filter(x -> x.name.equals(p.name) && x.desc.equals(p.desc)).findFirst().get();
            return bodyTemplate(owner, p, m) == null ? "no template " + p.name + " of " + p.source : null;
        }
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
