/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.fml;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Set;

import net.neoforged.fml.util.ObfuscationReflectionHelper;

/**
 * FML 4's members a mod reaches by reflection (the converter's Y rows) on FML 3. The converter sends a mod's lookups of
 * them here (ObfuscationReflectionHelper's, the Class getters, Class.forName of a class's name) and, in each class that
 * looks one up, the reflective uses of what those lookups gave (Method.invoke, Field.get and set). A member FML 4 has and FML 3 hasn't is answered
 * by Fml4Members: a method by the static method {@code <class>$<member>} (the receiver first for an instance member), a
 * field by the marker field of that name (its value by the method of that name, given the receiver); a class by its
 * stand-in (LoadedConfig4, the class FML 4's LoadedConfig names). Anything else is looked up and used as it is.
 */
public final class ReflectionShims {
    /** FML 4's members FML 3 hasn't (class name, member name) */
    private static final Set<String> MEMBERS = Set.of(
            "net.neoforged.fml.config.ConfigTracker.loadConfig",
            "net.neoforged.fml.config.ModConfig.setConfig",
            "net.neoforged.fml.config.ModConfig.lock");

    /** FML 4's parameters of those methods (class names; none of the three is public there: getMethod finds none) */
    private static final java.util.Map<String, java.util.List<String>> PARAMETERS = java.util.Map.of(
            "net.neoforged.fml.config.ConfigTracker.loadConfig",
            java.util.List.of("net.neoforged.fml.config.ModConfig", "java.nio.file.Path", "java.util.function.Function"),
            "net.neoforged.fml.config.ModConfig.setConfig",
            java.util.List.of("net.neoforged.fml.config.LoadedConfig", "java.util.function.Function"));

    /** whether the parameter types asked for are FML 4's of the method (LoadedConfig4: FML 4's LoadedConfig) */
    private static boolean sameParameters(Class<?> owner, String name, Class<?>[] parameters) {
        java.util.List<String> expected = PARAMETERS.get(owner.getName() + "." + name);
        Class<?>[] given = parameters == null ? new Class<?>[0] : parameters;
        if (expected == null || expected.size() != given.length) {
            return false;
        }
        for (int i = 0; i < given.length; i++) {
            String n = given[i] == LoadedConfig4.class ? "net.neoforged.fml.config.LoadedConfig" : given[i].getName();
            if (!n.equals(expected.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** the stand-in of an FML 4 method asked with its parameters (null: FML 4 has no such method either) */
    private static Method shimMethod(Class<?> owner, String name, Class<?>[] parameters) {
        return sameParameters(owner, name, parameters) ? shimMethod(owner, name) : null;
    }

    private ReflectionShims() {
    }

    private static boolean shimmed(Class<?> owner, String name) {
        return owner != null && MEMBERS.contains(owner.getName() + "." + name);
    }

    private static String shimName(Class<?> owner, String name) {
        return owner.getSimpleName() + "$" + name;
    }

    /** the stand-in of an FML 4 method: the static method of its name (FML 4's parameters, the receiver first for an instance one) */
    private static Method shimMethod(Class<?> owner, String name) {
        for (Method m : Fml4Members.class.getDeclaredMethods()) {
            if (m.getName().equals(shimName(owner, name)) && Modifier.isStatic(m.getModifiers())) {
                return m;
            }
        }
        throw new IllegalStateException("no stand-in of " + owner.getName() + "." + name);
    }

    private static Field shimField(Class<?> owner, String name) {
        try {
            return Fml4Members.class.getDeclaredField(shimName(owner, name));
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("no stand-in of " + owner.getName() + "." + name, e);
        }
    }

    // the lookups (ObfuscationReflectionHelper's are static; a Class getter's receiver comes first)

    public static Method findMethod(Class<?> owner, String name, Class<?>... parameters) {
        if (shimmed(owner, name)) {
            Method m = shimMethod(owner, name, parameters);
            if (m == null) {
                throw new ObfuscationReflectionHelper.UnableToFindMethodException(new NoSuchMethodException(owner.getName() + "." + name));
            }
            return m;
        }
        return ObfuscationReflectionHelper.findMethod(owner, name, parameters);
    }

    public static Field findField(Class<?> owner, String name) {
        return shimmed(owner, name) ? shimField(owner, name) : ObfuscationReflectionHelper.findField(owner, name);
    }

    @SuppressWarnings("unchecked")
    public static <T, E> T getPrivateValue(Class<? super E> owner, E instance, String name) {
        if (shimmed(owner, name)) {
            return (T) Fml4Members.value(shimField(owner, name), instance);
        }
        return ObfuscationReflectionHelper.getPrivateValue(owner, instance, name);
    }

    public static <T, E> void setPrivateValue(Class<? super T> owner, T instance, E value, String name) {
        if (shimmed(owner, name)) {
            throw new UnsupportedOperationException("FML 4's " + owner.getName() + "." + name + " is not settable below");
        }
        ObfuscationReflectionHelper.setPrivateValue(owner, instance, value, name);
    }

    public static Method getDeclaredMethod(Class<?> owner, String name, Class<?>... parameters) throws NoSuchMethodException {
        if (shimmed(owner, name)) {
            Method m = shimMethod(owner, name, parameters);
            if (m == null) {
                throw new NoSuchMethodException(owner.getName() + "." + name);
            }
            return m;
        }
        return owner.getDeclaredMethod(name, parameters);
    }

    /** (FML 4's members of these names aren't public: getMethod finds none, as there) */
    public static Method getMethod(Class<?> owner, String name, Class<?>... parameters) throws NoSuchMethodException {
        if (shimmed(owner, name)) {
            throw new NoSuchMethodException(owner.getName() + "." + name);
        }
        return owner.getMethod(name, parameters);
    }

    public static Field getDeclaredField(Class<?> owner, String name) throws NoSuchFieldException {
        return shimmed(owner, name) ? shimField(owner, name) : owner.getDeclaredField(name);
    }

    /** (FML 4's lock isn't public: getField finds none, as there) */
    public static Field getField(Class<?> owner, String name) throws NoSuchFieldException {
        if (shimmed(owner, name)) {
            throw new NoSuchFieldException(owner.getName() + "." + name);
        }
        return owner.getField(name);
    }

    /** Class.forName(name) in the mod's class: an FML 4 class FML 3 hasn't is its stand-in, any other the class itself */
    public static Class<?> forName(String name) throws ClassNotFoundException {
        // (a stand-in is touched only when its name is asked for: it may implement a carried interface)
        if (name.equals("net.neoforged.fml.config.LoadedConfig")) {
            return LoadedConfig4.class;
        }
        return Class.forName(name, true, caller());
    }

    /** the mod class that called forName (Class.forName takes its caller's loader) */
    private static ClassLoader caller() {
        Class<?> caller = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames.map(StackWalker.StackFrame::getDeclaringClass).filter(c -> c != ReflectionShims.class).findFirst())
                .orElse(ReflectionShims.class);
        return caller.getClassLoader();
    }

    // the uses

    /** method.invoke(receiver, arguments): a stand-in is called with the receiver first when it takes it (an instance member's) */
    public static Object invoke(Method method, Object receiver, Object... arguments) throws IllegalAccessException, InvocationTargetException {
        if (method.getDeclaringClass() != Fml4Members.class) {
            return method.invoke(receiver, arguments);
        }
        Object[] given = arguments == null ? new Object[0] : arguments;
        if (method.getParameterCount() == given.length) {
            return method.invoke(null, given);
        }
        Object[] withReceiver = new Object[given.length + 1];
        withReceiver[0] = receiver;
        System.arraycopy(given, 0, withReceiver, 1, given.length);
        return method.invoke(null, withReceiver);
    }

    /** field.get(receiver): a stand-in's value is its method's for the receiver */
    public static Object get(Field field, Object receiver) throws IllegalAccessException {
        if (field.getDeclaringClass() != Fml4Members.class) {
            return field.get(receiver);
        }
        return Fml4Members.value(field, receiver);
    }

    public static void set(Field field, Object receiver, Object value) throws IllegalAccessException {
        if (field.getDeclaringClass() != Fml4Members.class) {
            field.set(receiver, value);
            return;
        }
        throw new IllegalAccessException("FML 4's " + field.getName() + " is not settable below");
    }
}
