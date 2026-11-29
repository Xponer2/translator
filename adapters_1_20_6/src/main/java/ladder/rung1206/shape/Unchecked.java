/*
 * Translator: mods of newer Minecraft versions on older ones, versions mixed
 * Copyright (c) 2026 Xponer2 (https://github.com/Xponer2/translator)
 * Licensed under the MIT License (see LICENSE).
 */
package ladder.rung1206.shape;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * An adapter method that hands back an object as it is under a newer interface's name that is another interface below
 * (a mod's own FML 4 config spec, typed FML 3's IConfigSpec): the adapters' build removes the cast javac puts before its
 * return (the verifier takes any object for an interface type; the mod's own casts and comparisons then hold).
 */
@Retention(RetentionPolicy.CLASS)
@Target(ElementType.METHOD)
public @interface Unchecked {
}
